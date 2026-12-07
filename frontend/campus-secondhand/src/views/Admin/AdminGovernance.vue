<template>
  <main class="governance">
    <header class="page-heading">
      <div>
        <router-link class="back-link" to="/admin">← 返回管理后台</router-link>
        <h1>{{ sectionTitle }}</h1>
      </div>
      <button type="button" :disabled="busy" @click="load">{{ busy ? '处理中…' : '刷新列表' }}</button>
    </header>
    <p v-if="error" class="feedback" role="alert">{{ error }}</p>

    <form class="queue-search" role="search" @submit.prevent="applySearch">
      <input v-model="keyword" :aria-label="'搜索' + sectionTitle" maxlength="100" placeholder="输入关键词" />
      <button type="submit" :disabled="busy">搜索</button>
      <button v-if="search" type="button" :disabled="busy" @click="clearSearch">清除搜索</button>
    </form>

    <div class="workspace-grid" :aria-busy="busy">
    <section v-if="section === 'verifications'" class="panel">
      <h2>待审核申请 <span v-if="loaded" class="count">{{ total }}</span></h2>
      <p v-if="loaded && !items.length" class="empty">暂无匹配的待审核申请</p>
      <article v-for="row in items" :key="row.user_id">
        <h3>{{ row.username }}</h3>
        <p>{{ row.evidence }}</p>
        <div class="actions">
          <button class="primary" :disabled="busy" @click="run('verification/' + row.user_id, { approve: true })">通过</button>
          <button :disabled="busy" @click="run('verification/' + row.user_id, { approve: false })">退回</button>
        </div>
      </article>
    </section>
    <section v-else-if="section === 'reports'" class="panel">
      <h2>待处理举报与复核 <span v-if="loaded" class="count">{{ total }}</span></h2>
      <p v-if="loaded && !items.length" class="empty">暂无匹配的待处理事项</p>
      <article v-for="row in items" :key="row.id">
        <h3><router-link v-if="row.title" :to="`/products/${row.product_id}`">{{ row.title }}</router-link><span v-else>商品已移除</span></h3>
        <span class="reason-type">{{ row.automatic ? '敏感词提示' : '用户举报' }}</span>
        <p>{{ row.reason }}</p>
        <div class="actions">
          <button :disabled="busy" @click="run('reports/' + row.id, { remove: false })">通过复核</button>
          <button class="danger" :disabled="busy" @click="run('reports/' + row.id, { remove: true })">确认违规并下架</button>
        </div>
      </article>
    </section>
    <section v-else class="panel announcements">
      <h2>发布公告</h2>
      <form @submit.prevent="publish">
        <label>标题 <input v-model.trim="title" maxlength="100" required /></label>
        <label>正文 <textarea v-model.trim="body" maxlength="1000" rows="3" required></textarea></label>
        <button class="primary" type="submit" :disabled="busy">发布公告</button>
      </form>
      <div class="published">
        <h3>已发布公告 <span v-if="loaded" class="count">{{ total }}</span></h3>
        <p v-if="loaded && !items.length" class="empty">暂无匹配的已发布公告</p>
        <article v-for="notice in items" :key="notice.id">
          <h3>{{ notice.title }}</h3>
          <p>{{ notice.body }}</p>
          <button class="danger" :disabled="busy" @click="run('announcements/' + notice.id, undefined, 'DELETE')">撤下公告</button>
        </article>
      </div>
    </section>
    </div>
    <nav v-if="loaded && total > 0" class="queue-pagination" aria-label="分页">
      <button type="button" :disabled="busy || page <= 1" @click="changePage(page - 1)">上一页</button>
      <span>第 {{ page }} / {{ totalPages }} 页，共 {{ total }} 条</span>
      <button type="button" :disabled="busy || page >= totalPages" @click="changePage(page + 1)">下一页</button>
    </nav>
  </main>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { governance } from '../../api/governance'

const route = useRoute()
const sections = { verifications: '校园认证申请', reports: '商品举报与自动审核', announcements: '公告管理' }
const section = computed(() => Object.hasOwn(sections, route.query.section) ? route.query.section : 'verifications')
const sectionTitle = computed(() => sections[section.value])
const items = ref([])
const total = ref(0)
const size = ref(20)
const page = ref(1)
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
const keyword = ref('')
const search = ref('')
const busy = ref(false)
const loaded = ref(false)
const error = ref('')
const title = ref('')
const body = ref('')
let request = 0

async function run(path, values, method) {
  if (path && busy.value) return false
  const version = ++request
  busy.value = true
  error.value = ''
  try {
    if (path) await governance('admin/' + path, values, method)
    if (version !== request) return false
    const endpoint = () => `admin/queues/${section.value}?${new URLSearchParams({ page: page.value, search: search.value })}`
    let result = await governance(endpoint())
    if (version !== request) return false
    const last = Math.max(1, Math.ceil(result.total / result.pageSize))
    if (page.value > last) {
      page.value = last
      result = await governance(endpoint())
      if (version !== request) return false
    }
    items.value = result.items
    total.value = result.total
    size.value = result.pageSize
    loaded.value = true
    return true
  } catch (failure) {
    if (version === request) error.value = failure.message
    return false
  } finally {
    if (version === request) busy.value = false
  }
}

function load() {
  return run()
}

function changePage(next) {
  page.value = next
  load()
}

function applySearch() {
  search.value = keyword.value.trim()
  changePage(1)
}

function clearSearch() {
  keyword.value = ''
  applySearch()
}

async function publish() {
  if (await run('announcements', { title: title.value, body: body.value })) {
    title.value = ''
    body.value = ''
  }
}

watch(section, () => {
  items.value = []
  total.value = 0
  loaded.value = false
  keyword.value = ''
  search.value = ''
  changePage(1)
}, { immediate: true })
</script>

<style scoped>
.governance {
  min-height: 100vh;
  box-sizing: border-box;
  padding: clamp(16px, 4vw, 54px) max(16px, calc((100% - 1120px) / 2));
  background: #f3f2fa;
  color: #22213b;
  font: 15px/1.6 var(--market-font, system-ui);
}
.page-heading {
  display: flex;
  align-items: end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 22px;
  padding: clamp(18px, 3vw, 30px);
  border-radius: 18px;
  background: #282644;
  color: #fff8fc;
}
.back-link { color: #ffc8d9; font-weight: 650; }
h1 { margin: 8px 0 0; font-size: clamp(24px, 4vw, 38px); line-height: 1.22; }
h2, h3, p { margin: 0; }
h2 { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; font-size: 19px; }
h3 { font-size: 16px; color: #25203d; overflow-wrap: anywhere; }
article a { color: #423276; text-underline-offset: 3px; }
article p { color: #4d4862; overflow-wrap: anywhere; white-space: pre-wrap; }
.workspace-grid { display: grid; grid-template-columns: minmax(0, 1fr); gap: 16px; align-items: start; }
.queue-search, .queue-pagination { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
.queue-search { margin: 0 0 14px; }
.queue-search input { flex: 1 1 210px; }
.queue-pagination { justify-content: flex-end; margin-top: 14px; }
.panel { min-width: 0; display: grid; gap: 14px; background: white; border: 1px solid #dedbeb; border-radius: 15px; padding: clamp(14px, 2.5vw, 24px); }
.announcements { grid-column: 1 / -1; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); align-items: start; }
.announcements h2 { grid-column: 1 / -1; }
.count, .reason-type { background: #ece6f7; color: #4b376e; border-radius: 20px; font-size: 13px; padding: 2px 9px; width: fit-content; }
.empty { border: 1px dashed #d5cee4; color: #59536d; background: #f8f6fc; border-radius: 10px; padding: 16px; }
article, form, .published { display: grid; gap: 10px; min-width: 0; }
article { border: 1px solid #e3dfed; border-radius: 10px; padding: 12px; }
.actions { display: flex; flex-wrap: wrap; gap: 8px; }
button {
  min-height: 42px;
  width: fit-content;
  padding: 6px 13px;
  border: 1px solid #bdb4d1;
  border-radius: 8px;
  background: #f5f1fa;
  color: #2f2648;
  font: inherit;
  font-weight: 650;
  cursor: pointer;
}
button:hover:not(:disabled) { filter: brightness(.94); }
button:disabled { cursor: wait; opacity: .68; }
button.primary { background: #3b3065; border-color: #3b3065; color: white; }
button.danger, .feedback { color: #822744; background: #fff0f3; border-color: #e6b8c9; }
.feedback { padding: 10px 14px; border-radius: 8px; margin-bottom: 14px; }
label { display: grid; gap: 5px; font-weight: 650; }
input, textarea { box-sizing: border-box; min-width: 0; width: 100%; padding: 9px 11px; background: #fff; color: #22213b; border: 1px solid #a8a0bd; border-radius: 8px; font: inherit; font-weight: 400; }
textarea { resize: vertical; }
.governance :is(button, input, textarea, a):focus-visible { outline: 2px solid #8062ad; outline-offset: 3px; }
@media (max-width: 730px) {
  .workspace-grid, .announcements { grid-template-columns: minmax(0, 1fr); }
}
</style>
