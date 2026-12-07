package com.example.campussecondhand.controller;

import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.ProductRepository;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.util.JwtUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/governance")
public class GovernanceController {
    private final JdbcTemplate db;
    private final UserRepository users;
    private final ProductRepository products;
    private final JwtUtil jwt;

    public GovernanceController(JdbcTemplate db, UserRepository users, ProductRepository products, JwtUtil jwt) {
        this.db = db;
        this.users = users;
        this.products = products;
        this.jwt = jwt;
    }

    @GetMapping("/verified/{id}")
    public ApiResponse<?> verified(@PathVariable Long id) {
        Integer count = db.queryForObject(
                "SELECT COUNT(*) FROM campus_verifications WHERE user_id = ? AND status = 1", Integer.class, id);
        return ApiResponse.success("获取成功", count != null && count > 0);
    }

    @GetMapping("/verification")
    public ApiResponse<?> verification(@RequestHeader(value = "Authorization", required = false) String auth) {
        var actor = activeUser(auth);
        if (actor.isEmpty()) return ApiResponse.error(401, "请先登录");
        var rows = db.queryForList("SELECT status FROM campus_verifications WHERE user_id = ?", Integer.class, actor.get().getId());
        return ApiResponse.success("获取成功", rows.isEmpty() ? -1 : rows.get(0));
    }

    @PostMapping("/verification")
    @Transactional
    public ApiResponse<?> apply(@RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody Map<String, String> request) {
        var actor = activeUser(auth);
        if (actor.isEmpty()) return ApiResponse.error(401, "请先登录");
        String evidence = clean(request, "evidence");
        if (evidence.length() > 160 || !evidence.matches("([0-9]{6,20}|[^\\s@]+@[^\\s@]+\\.[^\\s@]+)")) {
            return ApiResponse.error(400, "请填写学号或校内邮箱");
        }
        Long userId = actor.get().getId();
        int resubmitted = db.update("""
                UPDATE campus_verifications SET evidence = ?, status = 0, updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ? AND status = 2
                """, evidence, userId);
        if (resubmitted == 0) {
            try {
                db.update("INSERT INTO campus_verifications (user_id, evidence) VALUES (?, ?)", userId, evidence);
            } catch (DuplicateKeyException conflict) {
                return ApiResponse.error(409, "已有待审核或已通过的认证");
            }
        }
        return ApiResponse.success("申请已提交", null);
    }

    @PostMapping("/reports/{productId}")
    public ApiResponse<?> report(@RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long productId, @RequestBody Map<String, String> request) {
        var actor = activeUser(auth);
        if (actor.isEmpty()) return ApiResponse.error(401, "请先登录");
        String reason = clean(request, "reason");
        if (reason.length() < 3 || reason.length() > 500) return ApiResponse.error(400, "举报原因须为 3 至 500 字");
        var product = products.selectById(productId);
        if (product == null) return ApiResponse.error(404, "商品不存在");
        if (actor.get().getId().equals(product.getUserId())) return ApiResponse.error(400, "不能举报自己的商品");
        try {
            db.update("INSERT INTO product_reports (reporter_id, product_id, reason) VALUES (?, ?, ?)",
                    actor.get().getId(), productId, reason);
        } catch (DuplicateKeyException conflict) {
            return ApiResponse.error(409, "你已举报过该商品");
        }
        return ApiResponse.success("举报已提交", null);
    }

    @GetMapping("/announcements")
    public ApiResponse<?> announcements() {
        return ApiResponse.success("获取成功", db.queryForList(
                "SELECT id, title, body FROM announcements WHERE active = TRUE ORDER BY id DESC LIMIT 10"));
    }

    @GetMapping("/admin")
    public ApiResponse<?> queue(@RequestHeader(value = "Authorization", required = false) String auth) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        return ApiResponse.success("获取成功", Map.of(
                "verifications", db.queryForList("""
                        SELECT v.user_id AS userId, u.username, v.evidence
                        FROM campus_verifications v JOIN users u ON u.id = v.user_id
                        WHERE v.status = 0 AND u.deleted = 0 ORDER BY v.updated_at LIMIT 50
                        """),
                "reports", db.queryForList("""
                        SELECT r.id, r.product_id AS productId, p.title, r.reason, r.automatic
                        FROM product_reports r LEFT JOIN products p ON p.id = r.product_id AND p.deleted = 0
                        WHERE r.status = 0 ORDER BY r.id LIMIT 50
                        """),
                "announcements", db.queryForList("""
                        SELECT id, title, body, active FROM announcements WHERE active = TRUE ORDER BY id DESC LIMIT 50
                        """)));
    }

    private record QueueQuery(String columns, String from, String searchFilter, String order) {}

    @GetMapping("/admin/queues/{section}")
    public ApiResponse<?> queuePage(@RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable String section, @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "") String search) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        if (page < 1 || search.length() > 100) return ApiResponse.error(400, "页码或搜索词无效");
        QueueQuery query = switch (section) {
            case "verifications" -> new QueueQuery(
                    "v.user_id, u.username, v.evidence",
                    "FROM campus_verifications v JOIN users u ON u.id = v.user_id WHERE v.status = 0 AND u.deleted = 0",
                    " AND (u.username LIKE ? ESCAPE '!' OR v.evidence LIKE ? ESCAPE '!')",
                    "v.updated_at, v.user_id");
            case "reports" -> new QueueQuery(
                    "r.id, r.product_id, p.title, r.reason, r.automatic",
                    "FROM product_reports r LEFT JOIN products p ON p.id = r.product_id AND p.deleted = 0 WHERE r.status = 0",
                    " AND (p.title LIKE ? ESCAPE '!' OR r.reason LIKE ? ESCAPE '!')", "r.id");
            case "announcements" -> new QueueQuery(
                    "id, title, body", "FROM announcements WHERE active = TRUE",
                    " AND (title LIKE ? ESCAPE '!' OR body LIKE ? ESCAPE '!')", "id DESC");
            default -> null;
        };
        if (query == null) return ApiResponse.error(404, "管理栏目不存在");
        var params = new java.util.ArrayList<Object>();
        String where = query.from();
        if (!search.isBlank()) {
            where += query.searchFilter();
            String pattern = "%" + search.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            params.add(pattern);
            params.add(pattern);
        }
        int size = 20;
        Long total = db.queryForObject("SELECT COUNT(*) " + where, Long.class, params.toArray());
        params.add(size);
        params.add((long) (page - 1) * size);
        var items = db.queryForList("SELECT " + query.columns() + " " + where +
                " ORDER BY " + query.order() + " LIMIT ? OFFSET ?", params.toArray());
        return ApiResponse.success("获取成功", Map.of("items", items, "total", total, "pageSize", size));
    }

    @PostMapping("/admin/verification/{id}")
    public ApiResponse<?> reviewVerification(@RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        Boolean approve = request.get("approve");
        if (approve == null) return ApiResponse.error(400, "请选择审核结果");
        return updated(db.update("""
                UPDATE campus_verifications SET status = ?, updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ? AND status = 0
                """, approve ? 1 : 2, id));
    }

    @PostMapping("/admin/reports/{id}")
    @Transactional
    public ApiResponse<?> reviewReport(@RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        Boolean remove = request.get("remove");
        if (remove == null) return ApiResponse.error(400, "请选择处理结果");
        var rows = db.queryForList("SELECT product_id FROM product_reports WHERE id = ?", Long.class, id);
        if (rows.isEmpty()) return ApiResponse.error(404, "举报不存在");
        Long productId = rows.get(0);
        products.lockById(productId);
        if (db.update("UPDATE product_reports SET status = ? WHERE id = ? AND status = 0", remove ? 1 : 2, id) == 0) {
            return updated(0);
        }
        if (remove) {
            db.update("UPDATE products SET status = 2 WHERE id = ? AND deleted = 0", productId);
        } else {
            db.update("""
                    UPDATE products SET status = CASE WHEN stock > 0 THEN 0 ELSE 3 END
                    WHERE id = ? AND deleted = 0 AND status = 4 AND NOT EXISTS (
                        SELECT 1 FROM product_reports WHERE product_id = ? AND automatic = TRUE AND status = 0
                    )
                    """, productId, productId);
        }
        return updated(1);
    }

    @PostMapping("/admin/announcements")
    public ApiResponse<?> publish(@RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody Map<String, String> request) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        String title = clean(request, "title");
        String body = clean(request, "body");
        if (title.isBlank() || title.length() > 100 || body.isBlank() || body.length() > 1000) {
            return ApiResponse.error(400, "请填写标题和正文");
        }
        return updated(db.update("INSERT INTO announcements (title, body) VALUES (?, ?)", title, body));
    }

    @DeleteMapping("/admin/announcements/{id}")
    public ApiResponse<?> withdraw(@RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Long id) {
        if (!isAdmin(auth)) return ApiResponse.error(403, "权限不足");
        return updated(db.update("UPDATE announcements SET active = FALSE WHERE id = ? AND active = TRUE", id));
    }

    private ApiResponse<?> updated(int count) {
        return count > 0 ? ApiResponse.success("操作成功", null) : ApiResponse.error(409, "记录已处理或不存在");
    }

    private Optional<User> activeUser(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) return Optional.empty();
        String username = jwt.getUsernameFromToken(auth.substring(7));
        return username == null ? Optional.empty() : users.findByUsername(username)
                .filter(user -> Integer.valueOf(1).equals(user.getStatus()));
    }

    private boolean isAdmin(String auth) {
        return activeUser(auth).filter(user -> Integer.valueOf(1).equals(user.getRole())).isPresent();
    }

    private String clean(Map<String, String> input, String field) {
        String value = input.get(field);
        return value == null ? "" : value.strip();
    }
}
