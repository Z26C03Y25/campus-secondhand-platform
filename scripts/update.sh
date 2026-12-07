#!/usr/bin/env bash
set -euo pipefail
export LC_ALL=C
export GIT_TERMINAL_PROMPT=0
cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.."
export GIT_SSH_COMMAND="${GIT_SSH_COMMAND:-$(git config --get core.sshCommand || printf '%s' 'ssh')} -o BatchMode=yes"

main() {
  state_dir=$(git rev-parse --absolute-git-dir)
  exec 9>"$state_dir/campus-update.lock"
  flock -n 9 || { echo "Another update is running." >&2; exit 1; }
  umask 077
  failed_migration="$state_dir/campus-migration-in-progress"
  if [[ -e $failed_migration ]]; then
    echo "Previous migration did not finish. Inspect $failed_migration before retrying." >&2
    exit 1
  fi

  [[ $(git branch --show-current) == main && -z $(git status --porcelain) ]] ||
    { echo "Use a clean main checkout for deployment." >&2; exit 1; }
  git fetch origin main
  git merge-base --is-ancestor HEAD FETCH_HEAD ||
    { echo "Local commits diverge from origin/main." >&2; exit 1; }
  git merge --ff-only FETCH_HEAD
  revision=$(git rev-parse HEAD)
  docker compose config --quiet
  docker compose up -d --wait --wait-timeout 180 db

  mysql_db() {
    docker compose exec -T db sh -c '
      export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"
      exec mysql -u root --batch --skip-column-names "$MYSQL_DATABASE" "$@"
    ' sh "$@"
  }

  mysql_db -e 'CREATE TABLE IF NOT EXISTS campus_schema_history (
    version CHAR(4) PRIMARY KEY,
    checksum CHAR(64) NOT NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
  )'

  shopt -s nullglob
  files=(afterend/campussecondhand/src/main/resources/db/mysql/V[0-9][0-9][0-9]__*.sql)
  (( ${#files[@]} > 0 )) || { echo "No migration scripts found." >&2; exit 1; }
  pending=()
  previous_version=
  for file in "${files[@]}"; do
    filename=${file##*/}
    version=${filename%%__*}
    [[ $version != "$previous_version" ]] ||
      { echo "Duplicate migration version: $version" >&2; exit 1; }
    previous_version=$version
    checksum=$(sha256sum < "$file")
    checksum=${checksum%% *}
    recorded=$(mysql_db -e "SELECT checksum FROM campus_schema_history WHERE version = '$version'")
    if [[ -z $recorded ]]; then
      pending+=("$file")
    elif [[ $checksum != "$recorded" ]]; then
      echo "Applied migration was edited: $file" >&2
      exit 1
    fi
  done

  deployed=$(cat "$state_dir/campus-deployed" 2>/dev/null || true)
  if [[ $deployed == "$revision" && ${#pending[@]} -eq 0 ]]; then
    echo "Already deployed: $revision"
    exit 0
  fi

  # Build while the existing version is still serving requests.
  docker compose build api web
  if (( ${#pending[@]} > 0 )); then
    backup_dir=${CAMPUS_BACKUP_DIR:-"$state_dir/campus-backups"}
    mkdir -p -- "$backup_dir"
    backup=$(mktemp "$backup_dir/$(date -u +%Y%m%dT%H%M%SZ)-XXXXXX.sql")
    docker compose stop web api
    if ! docker compose exec -T db sh -c '
      export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"
      exec mysqldump -u root --single-transaction --no-tablespaces +      --set-gtid-purged=OFF "$MYSQL_DATABASE"
    ' > "$backup"; then
      echo "Database backup failed; web and api are stopped. Check $backup." >&2
      exit 1
    fi
    echo "Database backup: $backup"
    for file in "${pending[@]}"; do
      filename=${file##*/}
      version=${filename%%__*}
      checksum=$(sha256sum < "$file")
      checksum=${checksum%% *}
      echo "Applying $filename"
      printf '%s\n%s\n' "$file" "$backup" > "$failed_migration"
      if ! mysql_db < "$file"; then
        echo "Migration failed; web and api are stopped. Inspect the database before retrying. Backup: $backup" >&2
        exit 1
      fi
      mysql_db -e "INSERT INTO campus_schema_history (version, checksum) VALUES ('$version', '$checksum')"
      rm -- "$failed_migration"
    done
  fi

  docker compose up -d --no-build --force-recreate --no-deps api web
  port=$(docker compose port web 80)
  response=$(curl -fsS --retry 20 --retry-delay 2 --retry-all-errors --max-time 5 \
    "http://$port/api/products/browse?size=1")
  if ! grep -Eq '"code"[[:space:]]*:[[:space:]]*200([,}[:space:]])' <<< "$response"; then
    echo "Post-deployment API check failed. Check docker compose logs." >&2
    exit 1
  fi
  printf '%s\n' "$revision" > "$state_dir/campus-deployed"
  echo "Deployed: $revision"
}

main "$@"
