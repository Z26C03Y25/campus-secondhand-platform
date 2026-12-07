<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ChatDotRound, Collection, Goods, Grid, List, Menu, SetUp, User } from '@element-plus/icons-vue'
import { readSession } from '../../api/session'

const route = useRoute()
const expanded = ref(false)
const account = computed(() => readSession().user?.username || '管理员')
const links = [
  { to: '/admin', label: '运营概览', icon: Grid },
  { to: '/admin/users', label: '用户管理', icon: User },
  { to: '/admin/products', label: '商品管理', icon: Goods },
  { to: '/admin/orders', label: '订单管理', icon: List },
  { to: '/admin/categories', label: '分类管理', icon: Collection },
  { to: '/admin/messages', label: '消息管理', icon: ChatDotRound },
  { to: '/admin/governance', label: '认证、举报与公告', icon: SetUp },
]
const governanceLinks = [
  { section: 'verifications', label: '校园认证申请' },
  { section: 'reports', label: '商品举报与自动审核' },
  { section: 'announcements', label: '公告管理' },
]
const currentGovernance = computed(() => governanceLinks.find(link => link.section === route.query.section) ?? governanceLinks[0])
const current = computed(() => route.path === '/admin/governance'
  ? currentGovernance.value.label
  : links.find(link => link.to === route.path)?.label || '运营概览')
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar" :class="{ expanded }">
      <router-link to="/admin" class="admin-brand" @click="expanded = false">
        <span class="brand-icon" aria-hidden="true"><Goods /></span>
        <span>校园集市后台</span>
      </router-link>
      <nav id="admin-navigation" aria-label="后台导航">
        <template v-for="link in links" :key="link.to">
          <router-link :to="link.to" :class="{ current: route.path === link.to && link.to !== '/admin/governance' }"
            @click="expanded = false">
            <component :is="link.icon" aria-hidden="true" />
            {{ link.label }}
          </router-link>
          <div v-if="link.to === '/admin/governance' && route.path === link.to" class="subnavigation">
            <router-link v-for="child in governanceLinks" :key="child.section"
              :to="{ path: link.to, query: { section: child.section } }"
              :class="{ current: currentGovernance.section === child.section }"
              :aria-current="currentGovernance.section === child.section ? 'page' : undefined"
              @click="expanded = false">{{ child.label }}</router-link>
          </div>
        </template>
      </nav>
    </aside>
    <div class="admin-workspace">
      <header class="admin-toolbar">
        <div class="toolbar-heading">
          <button class="toggle" type="button" aria-label="切换后台菜单" aria-controls="admin-navigation"
            :aria-expanded="expanded" @click="expanded = !expanded"><Menu /></button>
          <span>{{ current }}</span>
        </div>
        <div class="toolbar-account"><span>{{ account }}</span><router-link to="/">返回集市</router-link></div>
      </header>
      <div class="admin-workspace-content"><slot /></div>
    </div>
  </div>
</template>

<style scoped>
.admin-shell { display: grid; grid-template-columns: 225px minmax(0, 1fr); min-height: 100dvh; background: #f3f2fa; color: #26223a; font-family: var(--market-font); }
.admin-sidebar { position: sticky; top: 0; height: 100dvh; overflow-y: auto; background: #24213e; color: #eee9fb; }
.admin-brand { min-height: 68px; display: flex; align-items: center; gap: 11px; padding: 0 15px; font-weight: 750; color: #fff9ff; text-decoration: none; }
.brand-icon { display: grid; place-items: center; width: 33px; height: 33px; border-radius: 10px; color: #362447; background: #ffc8d9; }
.admin-sidebar nav { display: grid; gap: 4px; padding: 8px 10px; }
.admin-sidebar nav a { display: flex; gap: 10px; align-items: center; min-height: 44px; padding: 0 10px; border-radius: 7px; color: inherit; text-decoration: none; font-size: 14px; }
.admin-sidebar nav a:hover, .admin-sidebar nav a.current { background: #3c3459; color: #fff4fb; }
.admin-sidebar nav a.current { box-shadow: inset 3px 0 #ffb5cd; font-weight: 700; }
.subnavigation { display: grid; gap: 2px; padding-left: 13px; border-left: 1px solid #574b72; margin-left: 17px; }
.subnavigation a { font-size: 13px; }
.admin-shell svg { width: 18px; height: 18px; flex-shrink: 0; }
.admin-toolbar, .toolbar-heading, .toolbar-account { display: flex; align-items: center; gap: 12px; }
.admin-toolbar { justify-content: space-between; min-height: 62px; padding: 0 clamp(12px, 3vw, 30px); border-bottom: 1px solid #e3deef; background: #fff; }
.toolbar-heading { font-weight: 700; }
.toolbar-account { font-size: 13px; min-width: 0; }
.toolbar-account span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 110px; }
.toolbar-account a { color: #493b77; white-space: nowrap; }
.toggle { display: none; border: 0; border-radius: 7px; width: 40px; height: 40px; background: #eee9f6; color: #302447; cursor: pointer; }
.admin-workspace-content { min-width: 0; padding: clamp(10px, 2.3vw, 28px); }
.admin-workspace-content :deep(.admin-header) { color: #28233b; background: #fff; border: 1px solid #dedbeb; border-radius: 12px; padding: 15px 18px; text-align: left; margin-bottom: 16px; }
.admin-workspace-content :deep(.admin-header h1) { color: #28233b; font-size: clamp(22px, 3vw, 30px); margin: 0; }
.admin-workspace-content :deep(.back-link) { color: #554282; }
.admin-workspace-content :deep([class$="-table-container"]) { overflow-x: auto; border: 1px solid #dedbeb; border-radius: 12px; }
.admin-workspace-content :deep(table) { color: #29233c; }
.admin-workspace-content :deep(table th) { color: #352b50; background: #ede9f6; white-space: nowrap; }
.admin-workspace-content :deep(.governance) { min-height: auto; padding: 0; background: transparent; }
.admin-workspace-content :deep(.governance .back-link) { color: #ffc8d9; }
.admin-shell :is(a, button):focus-visible { outline: 2px solid #9a70cf; outline-offset: 2px; }
@media (max-width: 760px) {
  .admin-shell { grid-template-columns: minmax(0, 1fr); }
  .admin-sidebar { display: none; height: auto; position: static; }
  .admin-sidebar.expanded { display: block; }
  .toggle { display: grid; place-items: center; }
}
</style>
