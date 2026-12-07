<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { House, Goods, CirclePlus, ChatDotRound, User } from '@element-plus/icons-vue'
import AdminLayout from './views/Admin/AdminLayout.vue'
import './styles/marketplace.css'

const route = useRoute()
const showMobileNav = computed(() => route.meta.requiresAuth && !route.meta.requiresAdmin)
const mobileLinks = [
  { to: '/', label: '首页', icon: House, routes: ['Home'] },
  { to: '/browse', label: '逛集市', icon: Goods, routes: ['Browse', 'Products', 'ProductDetail'] },
  { to: '/post', label: '发布', icon: CirclePlus, routes: ['PostProduct', 'Drafts'] },
  { to: '/messages', label: '消息', icon: ChatDotRound, routes: ['Messages'] },
  { to: '/profile', label: '我的', icon: User, routes: ['Profile'] },
]
</script>

<template>
  <div :class="{ 'with-mobile-nav': showMobileNav }">
    <AdminLayout v-if="route.meta.requiresAdmin"><router-view /></AdminLayout>
    <router-view v-else />
    <nav v-if="showMobileNav" class="mobile-market-nav" aria-label="手机端主导航">
      <router-link v-for="link in mobileLinks" :key="link.to" :to="link.to"
        :class="{ current: link.routes.includes(route.name) }"
        :aria-current="link.routes.includes(route.name) ? 'page' : undefined">
        <component :is="link.icon" aria-hidden="true" />
        <span>{{ link.label }}</span>
      </router-link>
    </nav>
  </div>
</template>

<style>
html, body, #app {
	height: 100%;
	margin: 0;
}
</style>
