<template>
  <div class="admin-dashboard">
    <div class="admin-header">
      <h1>运营概览</h1>
      <p>欢迎回来，{{ user?.username }}</p>
    </div>

    <div class="admin-stats">
      <div class="stat-card">
        <h3>用户总数</h3>
        <p class="stat-number">{{ userCount }}</p>
      </div>
      <div class="stat-card">
        <h3>商品总数</h3>
        <p class="stat-number">{{ productCount }}</p>
      </div>
      <div class="stat-card">
        <h3>订单总数</h3>
        <p class="stat-number">{{ orderCount }}</p>
      </div>
      <div class="stat-card">
        <h3>消息总数</h3>
        <p class="stat-number">{{ messageCount }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const user = ref(JSON.parse(localStorage.getItem('user') || sessionStorage.getItem('user') || '{}'))
const userCount = ref(0)
const productCount = ref(0)
const orderCount = ref(0)
const messageCount = ref(0)

const fetchStats = async () => {
  try {
    const token = localStorage.getItem('token') || sessionStorage.getItem('token')

    // 获取统计数据
    const statsResponse = await axios.get('/api/admin/stats', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    })

    if (statsResponse.data && statsResponse.data.data) {
      userCount.value = statsResponse.data.data.userCount || 0
      productCount.value = statsResponse.data.data.productCount || 0
      orderCount.value = statsResponse.data.data.orderCount || 0
      messageCount.value = statsResponse.data.data.messageCount || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.admin-header p { color: #625a76; margin: 6px 0 0; }
.admin-stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 160px), 1fr)); gap: 14px; }
.stat-card { padding: 18px; border: 1px solid #dedbeb; border-top: 3px solid #9c84bc; border-radius: 12px; background: #fff; }
.stat-card h3 { margin: 0; font-size: 14px; color: #554d69; }
.stat-card:nth-child(2) { border-top-color: #cb90a9; }
.stat-card:nth-child(3) { border-top-color: #928ab9; }
.stat-card:nth-child(4) { border-top-color: #ab91cf; }
.stat-number { margin: 8px 0 0; color: #282243; font-size: clamp(25px, 4vw, 36px); font-weight: 750; font-variant-numeric: tabular-nums; }
</style>
