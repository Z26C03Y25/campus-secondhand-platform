<template>
  <div class="home-page">
    <div class="animated-bg">
      <div class="gradient-sphere sphere-1"></div>
      <div class="gradient-sphere sphere-2"></div>
      <div class="gradient-sphere sphere-3"></div>
      <div class="gradient-sphere sphere-4"></div>
    </div>

    <div class="floating-decorations">
      <div class="float-item item-1">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M20.24 12.24a6 6 0 0 0-8.49-8.49L5 10.5V19h8.5z"/>
          <line x1="16" y1="8" x2="2" y2="22"/>
          <line x1="17.5" y1="15" x2="9" y2="15"/>
        </svg>
      </div>
      <div class="float-item item-2">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="9" cy="21" r="1"/>
          <circle cx="20" cy="21" r="1"/>
          <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
        </svg>
      </div>
      <div class="float-item item-3">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 2L2 7l10 5 10-5-10-5z"/>
          <path d="M2 17l10 5 10-5"/>
          <path d="M2 12l10 5 10-5"/>
        </svg>
      </div>
      <div class="float-item item-4">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
        </svg>
      </div>
    </div>

    <header class="main-header">
      <div class="header-content">
        <div class="logo-section">
          <svg class="header-logo" viewBox="0 0 40 40">
            <defs>
              <linearGradient id="headerLogoGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" style="stop-color:#10b981"/>
                <stop offset="100%" style="stop-color:#3b82f6"/>
              </linearGradient>
            </defs>
            <circle cx="20" cy="20" r="18" fill="url(#headerLogoGrad)"/>
            <path d="M13 20 L18 24 L27 16" stroke="white" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span class="brand-name">校园二手集市</span>
        </div>

        <nav class="main-nav">
          <router-link to="/" class="nav-link active">首页</router-link>
          <router-link to="/products" class="nav-link">商品</router-link>
          <router-link to="/post" class="nav-link">发布</router-link>
          <router-link to="/messages" class="nav-link">消息</router-link>
          <router-link to="/profile" class="nav-link">我的</router-link>
          <router-link v-if="user.role === 1" to="/admin" class="nav-link">管理员</router-link>
        </nav>

        <div class="header-actions">
          <button class="action-btn search-btn" @click="toggleSearch">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
          </button>

          <div v-if="showSearch" class="search-modal" @click.self="toggleSearch">
            <div class="search-modal-content">
              <div class="search-modal-header">
                <div class="search-modal-bar">
                  <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="11" cy="11" r="8"/>
                    <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                  </svg>
                  <input
                    type="text"
                    v-model="searchKeyword"
                    placeholder="搜索商品名称、描述..."
                    @keyup.enter="handleSearch"
                    ref="searchInput"
                    autofocus
                  />
                  <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <line x1="18" y1="6" x2="6" y2="18"/>
                      <line x1="6" y1="6" x2="18" y2="18"/>
                    </svg>
                  </button>
                  <button class="search-submit-btn" @click="handleSearch">
                    搜索
                  </button>
                </div>
                <button class="close-search-btn" @click="toggleSearch">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="6" x2="6" y2="18"/>
                    <line x1="6" y1="6" x2="18" y2="18"/>
                  </svg>
                </button>
              </div>

              <div class="search-modal-body">
                <div v-if="searchHistory.length > 0 && !searchKeyword" class="search-section">
                  <div class="search-section-header">
                    <span>搜索历史</span>
                    <button class="clear-history-btn" @click="clearSearchHistory">清空</button>
                  </div>
                  <div class="search-items">
                    <div
                      v-for="(item, index) in searchHistory.slice(0, 8)"
                      :key="`history-${index}`"
                      class="search-item"
                      @click="selectSearchItem(item)"
                    >
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="12" cy="12" r="10"/>
                        <polyline points="12 6 12 12 16 14"/>
                      </svg>
                      <span>{{ item }}</span>
                    </div>
                  </div>
                </div>

                <div v-if="searchSuggestions.length > 0" class="search-section">
                  <div class="search-section-header">
                    <span>搜索建议</span>
                  </div>
                  <div class="search-items">
                    <div
                      v-for="(item, index) in searchSuggestions"
                      :key="`suggestion-${index}`"
                      class="search-item"
                      @click="selectSearchItem(item)"
                    >
                      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="11" cy="11" r="8"/>
                        <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                      </svg>
                      <span>{{ item }}</span>
                    </div>
                  </div>
                </div>

                <div v-if="!searchKeyword && searchHistory.length === 0" class="search-empty">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="11" cy="11" r="8"/>
                    <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                  </svg>
                  <p>输入关键词搜索商品</p>
                </div>
              </div>
            </div>
          </div>
          <button class="action-btn notify-btn" @click="go('/messages')">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
            <span v-if="notificationStore.unreadCount > 0" class="notify-badge">{{ notificationStore.unreadCount > 99 ? '99+' : notificationStore.unreadCount }}</span>
          </button>
          <button class="action-btn logout-btn" @click="handleLogout" title="退出登录">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
          </button>
          <div class="user-avatar" @click="go('/profile')" style="cursor: pointer;">
            <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 40 40'%3E%3Ccircle cx='20' cy='20' r='20' fill='%23333'/%3E%3Ccircle cx='20' cy='16' r='6' fill='%23666'/%3E%3Cpath d='M8 36c0-6.6 5.4-12 12-12s12 5.4 12 12' fill='%23666'/%3E%3C/svg%3E" alt="用户头像" />
          </div>
        </div>
      </div>
    </header>

    <main class="main-content">
      <div class="hero-section" :class="{ 'has-market-preview': featuredItems.length }">
        <div class="hero-content">
          <h1 class="hero-title">校园二手集市</h1>
          <p class="hero-subtitle">找同学转让的教材和生活用品，也给自己的闲置物品找个新主人。</p>
          <div class="hero-stats">
            <div class="stat-item">
              <div class="stat-value">{{ formatCount(marketplaceStats?.registeredUsers) }}</div>
              <div class="stat-label">注册用户</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-value">{{ formatCount(marketplaceStats?.availableProducts) }}</div>
              <div class="stat-label">在售商品</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-value">{{ formatCount(marketplaceStats?.completedOrders) }}</div>
              <div class="stat-label">成交订单</div>
            </div>
          </div>
          <div class="hero-actions">
            <button class="hero-btn secondary" @click="go('/post')">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              发布闲置
            </button>
            <button class="hero-btn primary" @click="go('/browse')">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/>
                <line x1="21" y1="21" x2="16.65" y2="16.65"/>
              </svg>
              浏览商品
            </button>
          </div>
        </div>

        <div v-if="featuredItems.length" class="market-preview" aria-label="在售商品预览">
          <router-link v-for="item in featuredItems" :key="item.id" class="market-preview-card"
            :to="{ name: 'ProductDetail', params: { id: item.id } }">
            <div class="market-preview-photo"><ProductThumbnail :src="item.cover" :alt="item.title" /></div>
            <div class="market-preview-caption">
              <span>{{ item.title }}</span>
              <strong>¥{{ item.price }}</strong>
            </div>
          </router-link>
        </div>
      </div>

      <div class="dashboard-row">
        <dashboard-card
          v-for="(c, i) in cards"
          :key="i"
          :title="c.title"
          :value="c.value"
          :icon="c.icon"
          :color="c.color"
          :clickable="true"
          @click="handleCardClick(c)"
        />
      </div>

      <div class="content-grid">
        <div class="main-column">
          <div class="content-section">
            <div class="section-header">
              <div class="section-title-wrapper">
                <div class="section-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                  </svg>
                </div>
                <h2 class="section-title">最新上架</h2>
              </div>
              <a href="#" class="view-all-link" @click.prevent="viewAllProducts">
                查看全部
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="5" y1="12" x2="19" y2="12"/>
                  <polyline points="12 5 19 12 12 19"/>
                </svg>
              </a>
            </div>
            <recent-items :items="recentItems" @view="viewProduct" />
          </div>

          <div class="content-section">
            <div class="section-header">
              <div class="section-title-wrapper">
                <div class="section-icon activity-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
                  </svg>
                </div>
                <h2 class="section-title">活动与公告</h2>
              </div>
            </div>
            <div class="activities-list">
              <p v-if="activities.length === 0">暂无公告</p>
              <div
                v-for="(a, idx) in activities"
                :key="idx"
                class="activity-item"
                @click="showActivityDetail(a)"
              >
                <div class="activity-date">
                  <div class="date-day">{{ getDay(a.time) }}</div>
                  <div class="date-month">{{ getMonth(a.time) }}</div>
                </div>
                <div class="activity-content">
                  <h4 class="activity-title">{{ a.title }}</h4>
                  <p class="activity-desc">{{ a.desc }}</p>
                </div>
                <div class="activity-badge" :class="idx === 0 ? 'new' : ''">
                  {{ idx === 0 ? '热门' : '公告' }}
                </div>
              </div>
            </div>
          </div>
        </div>

        <aside class="side-column">
          <div class="side-card recommendations-card">
            <div class="side-card-header">
              <div class="side-card-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
              </div>
              <h3 class="side-card-title">为你推荐</h3>
            </div>
            <recommendations :items="serverRecommendations ?? recommendations" @click="handleRecommendationClick" />
            <details v-if="announcements.length" class="faq-panel">
              <summary>平台公告</summary>
              <article v-for="notice in announcements" :key="notice.id">
                <h4>{{ notice.title }}</h4><p>{{ notice.body }}</p>
              </article>
            </details>
            <details class="faq-panel">
              <summary>客服问答</summary>
              <p>请勿在问题中填写密码、联系方式或支付信息。</p>
              <form @submit.prevent="answerQuestion()">
                <input v-model="faqQuestion" aria-label="客服问题" maxlength="200" placeholder="例如：订单怎么取消？" />
                <button type="submit" :disabled="faqBusy || !faqQuestion.trim()">提交问题</button>
              </form>
              <div class="faq-topics">
                <button v-for="topic in faqTopics" :key="topic" type="button" :disabled="faqBusy" @click="answerQuestion(topic)">{{ topic }}</button>
              </div>
              <p v-if="faqAnswer" role="status">{{ faqAnswer }}</p>
            </details>
          </div>

          <div class="side-card quick-actions-card">
            <div class="side-card-header">
              <div class="side-card-icon action-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
                </svg>
              </div>
              <h3 class="side-card-title">快速操作</h3>
            </div>
            <div class="quick-buttons">
              <button class="quick-btn" @click="go('/post')">
                <div class="btn-icon publish">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                </div>
                <span>发布闲置</span>
              </button>
              <button class="quick-btn" @click="go('/messages')">
                <div class="btn-icon message">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                  </svg>
                </div>
                <span>我的消息</span>
              </button>
              <button class="quick-btn" @click="go('/profile')">
                <div class="btn-icon favorite">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                  </svg>
                </div>
                <span>我的收藏</span>
              </button>
              <button class="quick-btn" @click="go('/profile')">
                <div class="btn-icon order">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                    <polyline points="14 2 14 8 20 8"/>
                    <line x1="16" y1="13" x2="8" y2="13"/>
                    <line x1="16" y1="17" x2="8" y2="17"/>
                    <polyline points="10 9 9 9 8 9"/>
                  </svg>
                </div>
                <span>我的订单</span>
              </button>
            </div>
          </div>

          <div class="side-card tags-card">
            <div class="side-card-header">
              <div class="side-card-icon tags-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/>
                  <line x1="7" y1="7" x2="7.01" y2="7"/>
                </svg>
              </div>
              <h3 class="side-card-title">热门分类</h3>
            </div>
            <div class="tags-list">
              <a href="#" class="tag-item">📚 教材书籍</a>
              <a href="#" class="tag-item">📱 电子产品</a>
              <a href="#" class="tag-item">🚴 出行工具</a>
              <a href="#" class="tag-item">🎮 游戏数码</a>
              <a href="#" class="tag-item">👕 服饰穿搭</a>
              <a href="#" class="tag-item">🏠 生活用品</a>
            </div>
          </div>
        </aside>
      </div>
    </main>

    <footer class="main-footer">
      <div class="footer-content">
        <div class="footer-section">
          <div class="footer-logo">
            <svg viewBox="0 0 40 40">
              <circle cx="20" cy="20" r="18" fill="rgba(255,255,255,0.2)"/>
              <path d="M13 20 L18 24 L27 16" stroke="white" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span>校园二手集市</span>
          </div>
          <p class="footer-desc">校园二手集市，让闲置物品重新发挥价值</p>
        </div>
        <div class="footer-section">
          <h4>快速链接</h4>
          <div class="footer-links">
            <a href="#">首页</a>
            <a href="#">商品列表</a>
            <a href="#">发布商品</a>
            <a href="#">关于我们</a>
          </div>
        </div>
        <div class="footer-section">
          <h4>帮助中心</h4>
          <div class="footer-links">
            <a href="#">常见问题</a>
            <a href="#">交易指南</a>
            <a href="#">联系我们</a>
            <a href="#">隐私政策</a>
          </div>
        </div>
        <div class="footer-section">
          <h4>关注我们</h4>
          <div class="social-links">
            <a href="#" class="social-link">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M23 3a10.9 10.9 0 0 1-3.14 1.53 4.48 4.48 0 0 0-7.86 3v1A10.66 10.66 0 0 1 3 4s-4 9 5 13a11.64 11.64 0 0 1-7 2c9 5 20 0 20-11.5a4.5 4.5 0 0 0-.08-.83A7.72 7.72 0 0 0 23 3z"/>
              </svg>
            </a>
            <a href="#" class="social-link">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="2" y="2" width="20" height="20" rx="5" ry="5"/>
                <path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"/>
                <line x1="17.5" y1="6.5" x2="17.51" y2="6.5"/>
              </svg>
            </a>
            <a href="#" class="social-link">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                <polyline points="22,6 12,13 2,6"/>
              </svg>
            </a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2025 校园二手集市</p>
      </div>
    </footer>

    <div v-if="showActivityModal" class="activity-modal" @click.self="closeActivityModal">
      <div class="activity-modal-content">
        <div class="activity-modal-header">
          <div class="activity-modal-badge" :class="currentActivity.isNew ? 'new' : ''">
            {{ currentActivity.isNew ? '热门' : '公告' }}
          </div>
          <button class="activity-modal-close" @click="closeActivityModal">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>

        <div class="activity-modal-body">
          <div class="activity-modal-date">
            <div class="activity-modal-day">{{ getDay(currentActivity.time) }}</div>
            <div class="activity-modal-month">{{ getMonth(currentActivity.time) }}</div>
          </div>

          <h2 class="activity-modal-title">{{ currentActivity.title }}</h2>

          <div class="activity-modal-desc">
            {{ currentActivity.fullDesc || currentActivity.desc }}
          </div>

          <div v-if="currentActivity.details" class="activity-modal-details">
            <div v-for="(detail, idx) in currentActivity.details" :key="idx" class="activity-detail-item">
              <div class="detail-icon">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
              </div>
              <div class="detail-content">{{ detail }}</div>
            </div>
          </div>
        </div>

        <div class="activity-modal-footer">
          <button class="activity-modal-btn" @click="closeActivityModal">
            关闭
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { accountStorage, clearSession, readSession } from '../api/session'
import { useRouter } from 'vue-router'
import DashboardCard from '../components/DashboardCard.vue'
import RecentItems from '../components/RecentItems.vue'
import ProductThumbnail from '../components/ProductThumbnail.vue'
import { parseProductImages } from '../utils/productImages'
import Recommendations from '../components/Recommendations.vue'
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { logout } from '../api/auth'
import { getBrowsePage } from '../api/product'
import { getFavorites } from '../api/favorite'
import { askFaq, loadRecommendations } from '../api/assist'
import { governance } from '../api/governance'
import { getOrderList } from '../api/order'
import { useNotificationStore } from '../stores/notification'

const router = useRouter()
const notificationStore = useNotificationStore()

const showSearch = ref(false)
const searchKeyword = ref('')
const searchHistory = ref([])
const allProducts = ref([])
const searchInput = ref(null)
const showActivityModal = ref(false)
const currentActivity = ref({})
const user = ref(JSON.parse(localStorage.getItem('user') || sessionStorage.getItem('user') || '{"role": 0}'))

function go(path) { router.push(path) }

function handleCardClick(card) {
  switch (card.icon) {
    case 'shopping':
      router.push('/products')
      break
    case 'order':
      router.push('/profile')
      break
    case 'message':
      router.push('/messages')
      break
    case 'user':
      router.push('/profile')
      break
  }
}

function viewProduct(item) {
  if (item.id) {
    router.push(`/products/${item.id}`)
  } else {
    router.push('/products')
  }
}

function viewAllProducts() {
  router.push('/products')
}

function showActivityDetail(activity) {
  currentActivity.value = activity
  showActivityModal.value = true
}

function closeActivityModal() {
  showActivityModal.value = false
  currentActivity.value = {}
}

function handleRecommendationClick(product) {
  viewProduct(product)
}

const searchSuggestions = computed(() => {
  if (!searchKeyword.value || searchKeyword.value.length < 1) {
    return []
  }

  const keyword = searchKeyword.value.toLowerCase()
  const suggestions = new Set()

  allProducts.value.forEach(product => {
    if (product.title && product.title.toLowerCase().includes(keyword)) {
      suggestions.add(product.title)
    }
    if (product.description && product.description.toLowerCase().includes(keyword)) {
      const words = product.description.split(/\s+/).filter(word =>
        word.toLowerCase().includes(keyword) && word.length > 1
      )
      words.forEach(word => suggestions.add(word))
    }
  })

  return Array.from(suggestions).slice(0, 6)
})

async function toggleSearch() {
  showSearch.value = !showSearch.value
  if (showSearch.value) {
    await nextTick()
    if (searchInput.value) {
      searchInput.value.focus()
    }
    await loadProducts()
  }
}

function clearSearch() {
  searchKeyword.value = ''
  if (searchInput.value) {
    searchInput.value.focus()
  }
}

function selectSearchItem(item) {
  searchKeyword.value = item
  handleSearch()
}

function handleSearch() {
  if (searchKeyword.value.trim()) {
    saveSearchHistory(searchKeyword.value)
    showSearch.value = false
    router.push({
      path: '/products',
      query: { search: searchKeyword.value }
    })
  }
}

function saveSearchHistory(keyword) {
  if (!keyword.trim()) return

  const index = searchHistory.value.indexOf(keyword)
  if (index > -1) {
    searchHistory.value.splice(index, 1)
  }

  searchHistory.value.unshift(keyword)
  searchHistory.value = searchHistory.value.slice(0, 10)

  accountStorage.setItem('homeSearchHistory', JSON.stringify(searchHistory.value))
}

function clearSearchHistory() {
  searchHistory.value = []
  accountStorage.removeItem('homeSearchHistory')
}

function loadSearchHistory() {
  const saved = accountStorage.getItem('homeSearchHistory')
  if (saved) {
    try {
      searchHistory.value = JSON.parse(saved)
    } catch (e) {
      console.error('Failed to parse search history:', e)
    }
  }
}

async function loadProducts() {
  try {
    const res = await getBrowsePage({ size: 12 })
    if (res.code === 200 && res.data) {
      allProducts.value = res.data.items
      // 更新最新上架商品
      recentItems.value = res.data.items.slice(0, 3).map(item => ({
        id: item.id,
        title: item.title,
        price: `¥${item.price}`,
        img: parseProductImages(item.images)[0]
      }))
    }
  } catch (e) {
    console.error('Failed to load products:', e)
  }
}

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    console.log('Logout API call completed')
  }
  clearSession()
  sessionStorage.removeItem('justLoggedIn')
  router.push('/login')
}

const pendingOrders = ref(null)
const marketplaceStats = ref(null)
const countFormatter = new Intl.NumberFormat('zh-CN')
const formatCount = count => Number.isInteger(count) ? countFormatter.format(count) : '—'

async function loadMarketplaceStats() {
  try {
    const response = await fetch('/api/marketplace/stats')
    if (!response.ok) return
    const result = await response.json()
    if (result.code === 200) marketplaceStats.value = result.data
  } catch (error) {
    console.error('读取平台统计失败', error)
  }
}

const cards = computed(() => [
  { title: '我的待处理订单', value: pendingOrders.value ?? '—', icon: 'order', color: '#36b37e' },
  { title: '未读私信', value: notificationStore.unreadCount, icon: 'message', color: '#5b8ff9' }
])
const recentItems = ref([])
const featuredItems = computed(() => {
  const categories = new Set()
  const results = []
  for (const product of allProducts.value) {
    const cover = parseProductImages(product.images)[0]
    if (!cover || categories.has(product.category)) continue
    results.push({ ...product, cover })
    categories.add(product.category)
    if (results.length === 2) break
  }
  return results
})
const announcements = ref([])
const serverRecommendations = ref(null)
const faqQuestion = ref('')
const faqAnswer = ref('')
const faqBusy = ref(false)
const faqTopics = ['发布商品', '订单与库存', '付款和收货', '查看评价', '联系交易对象']

async function answerQuestion(question = faqQuestion.value) {
  if (!question.trim() || faqBusy.value) return
  faqBusy.value = true
  faqAnswer.value = ''
  try {
    const result = await askFaq(question)
    faqAnswer.value = result.source === 'model' ? '模型匹配的帮助主题：' + result.answer : result.answer
  } catch {
    faqAnswer.value = '问答暂不可用。发布和库存请查看「发布」，付款、收货与评价请查看「我的订单」。'
  } finally {
    faqBusy.value = false
  }
}

const favoriteProducts = ref([])
const recommendations = computed(() => {
  const weights = new Map()
  const excluded = new Set()
  for (const favorite of favoriteProducts.value) {
    excluded.add(favorite.productId)
    const category = favorite.product?.category
    if (category) weights.set(category, (weights.get(category) || 0) + 1)
  }
  const accountId = readSession().user?.id
  return allProducts.value
    .filter(product => product.userId !== accountId && !excluded.has(product.id))
    .sort((a, b) => ((weights.get(b.category) || 0) - (weights.get(a.category) || 0)) ||
      ((b.viewCount || 0) - (a.viewCount || 0)) || (b.id - a.id))
    .slice(0, 6)
    .map(product => ({ ...product, desc: weights.has(product.category) ? '根据你的收藏' : `¥${product.price}` }))
})
const activities = ref([])

onMounted(() => {
  void governance('announcements').then(items => { announcements.value = items }).catch(() => {})
  notificationStore.startPolling(15000)
  loadSearchHistory()
  loadProducts()
  loadMarketplaceStats()
  getOrderList().then(result => {
    pendingOrders.value = result.data.filter(order => [0, 1, 2].includes(order.status)).length
  }).catch(() => {})
  loadRecommendations().then(items => { serverRecommendations.value = items }).catch(() => {
    getFavorites().then(items => { favoriteProducts.value = items }).catch(() => {})
  })
})

onUnmounted(() => {
  notificationStore.stopPolling()
})

function getDay(time) {
  return time.split('-')[2]
}

function getMonth(time) {
  const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
  return months[parseInt(time.split('-')[1]) - 1]
}
</script>

<style scoped>
.faq-panel { margin-top: 16px; }
.faq-panel summary { cursor: pointer; }
.faq-panel form, .faq-topics { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.faq-panel input { flex: 1 1 140px; min-width: 0; max-width: 100%; padding: 8px; background: var(--market-base); color: var(--market-text); border: 1px solid var(--market-line); border-radius: 8px; }
.faq-panel button { min-height: 36px; padding: 5px 9px; cursor: pointer; color: var(--market-text); background: var(--market-raised); border: 1px solid var(--market-line); border-radius: 8px; }
.home-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0f23 0%, #1a1a3e 50%, #2d1b4e 100%);
  position: relative;
  overflow-x: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.animated-bg {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.gradient-sphere {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.3;
  animation: floatBg 25s ease-in-out infinite;
}

.sphere-1 {
  width: 800px;
  height: 800px;
  background: linear-gradient(135deg, #10b981, #3b82f6);
  top: -400px;
  right: -200px;
}

.sphere-2 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #8b5cf6, #ec4899);
  bottom: -200px;
  left: -200px;
  animation-delay: -8s;
}

.sphere-3 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  top: 30%;
  left: 30%;
  animation-delay: -16s;
}

.sphere-4 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #36b37e, #10b981);
  bottom: 10%;
  right: 10%;
  animation-delay: -4s;
}

@keyframes floatBg {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(50px, -50px) scale(1.05); }
  50% { transform: translate(-30px, 30px) scale(0.95); }
  75% { transform: translate(30px, 50px) scale(1.02); }
}

.floating-decorations {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 1;
}

.float-item {
  position: absolute;
  opacity: 0.1;
  animation: floatItem 20s ease-in-out infinite;
}

.float-item svg {
  width: 48px;
  height: 48px;
  stroke: white;
}

.item-1 { top: 20%; left: 5%; animation-delay: 0s; }
.item-2 { top: 40%; right: 8%; animation-delay: -5s; }
.item-3 { bottom: 30%; left: 10%; animation-delay: -10s; }
.item-4 { bottom: 15%; right: 15%; animation-delay: -15s; }

@keyframes floatItem {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-30px) rotate(10deg); }
}

.main-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(15, 15, 35, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-logo {
  width: 40px;
  height: 40px;
}

.brand-name {
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 1px;
}

.main-nav {
  display: flex;
  gap: 8px;
}

.nav-link, .router-link {
  padding: 10px 20px;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  font-size: 15px;
  font-weight: 500;
  border-radius: 10px;
  transition: all 0.3s ease;
  cursor: pointer;
  display: inline-block;
}

.nav-link:hover, .router-link:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.1);
}

.nav-link.active, .router-link.active {
  color: #10b981;
  background: rgba(16, 185, 129, 0.15);
}

.router-link-exact-active {
  color: #10b981;
  background: rgba(16, 185, 129, 0.15);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.action-btn {
  width: 42px;
  height: 42px;
  border: none;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  position: relative;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.3);
  color: #ef4444;
}

.action-btn svg {
  width: 20px;
  height: 20px;
}

.notify-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 18px;
  height: 18px;
  background: linear-gradient(135deg, #ef4444, #f59e0b);
  border-radius: 50%;
  font-size: 10px;
  font-weight: 600;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  border-color: #10b981;
  transform: scale(1.05);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.search-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(8px);
  z-index: 1000;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 100px;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.search-modal-content {
  width: 100%;
  max-width: 700px;
  background: linear-gradient(135deg, rgba(20, 20, 40, 0.95), rgba(30, 30, 60, 0.95));
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 24px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  overflow: hidden;
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.search-modal-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.search-modal-bar {
  flex: 1;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 14px;
  padding: 8px 8px 8px 16px;
  transition: all 0.3s ease;
}

.search-modal-bar:focus-within {
  border-color: rgba(16, 185, 129, 0.5);
  background: rgba(255, 255, 255, 0.12);
}

.search-modal-bar .search-icon {
  width: 20px;
  height: 20px;
  color: rgba(255, 255, 255, 0.5);
  margin-right: 12px;
  flex-shrink: 0;
}

.search-modal-bar input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  font-size: 16px;
  color: white;
  padding: 8px 0;
}

.search-modal-bar input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.search-modal-bar .clear-btn {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  margin-right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.search-modal-bar .clear-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  color: white;
}

.search-modal-bar .clear-btn svg {
  width: 16px;
  height: 16px;
}

.search-submit-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  border-radius: 10px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.search-submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(16, 185, 129, 0.3);
}

.close-search-btn {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.close-search-btn:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.close-search-btn svg {
  width: 20px;
  height: 20px;
}

.search-modal-body {
  padding: 24px;
  max-height: 500px;
  overflow-y: auto;
}

.search-section {
  margin-bottom: 24px;
}

.search-section:last-child {
  margin-bottom: 0;
}

.search-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.search-section-header span {
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.clear-history-btn {
  font-size: 12px;
  color: rgba(239, 68, 68, 0.8);
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.clear-history-btn:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.search-items {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.search-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  transition: all 0.2s ease;
}

.search-item:hover {
  background: rgba(255, 255, 255, 0.08);
  color: white;
}

.search-item svg {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
  opacity: 0.5;
}

.search-item span {
  flex: 1;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.search-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: rgba(255, 255, 255, 0.5);
}

.search-empty svg {
  width: 48px;
  height: 48px;
  margin-bottom: 16px;
  opacity: 0.3;
}

.search-empty p {
  font-size: 14px;
  margin: 0;
}

.main-content {
  padding-top: 70px;
  position: relative;
  z-index: 10;
}

.hero-section {
  max-width: 1400px;
  margin: 0 auto;
  padding: 60px 24px 80px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 60px;
}

.hero-content {
  flex: 1;
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 20px;
}

.title-line {
  color: #ffffff;
  display: block;
}

.title-highlight {
  background: linear-gradient(135deg, #10b981, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 40px;
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 32px;
  margin-bottom: 40px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

.stat-divider {
  width: 1px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-btn {
  height: 52px;
  padding: 0 28px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: all 0.3s ease;
}

.hero-btn svg {
  width: 20px;
  height: 20px;
}

.hero-btn.primary {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.hero-btn.primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 15px 40px -10px rgba(16, 185, 129, 0.5);
}

.hero-btn.secondary {
  background: rgba(255, 255, 255, 0.1);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.hero-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
}

.hero-illustration {
  position: relative;
  width: 400px;
  height: 350px;
}

.illustration-card {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  animation: floatCard 6s ease-in-out infinite;
}

.illustration-card .card-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.illustration-card .card-icon svg {
  width: 24px;
  height: 24px;
  stroke: white;
}

.illustration-card .card-text {
  font-size: 14px;
  font-weight: 600;
  color: white;
}

.card-1 {
  top: 0;
  left: 0;
  animation-delay: 0s;
}

.card-1 .card-icon {
  background: linear-gradient(135deg, #10b981, #059669);
}

.card-2 {
  top: 80px;
  right: 0;
  animation-delay: -2s;
}

.card-2 .card-icon {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.card-3 {
  bottom: 40px;
  left: 50px;
  animation-delay: -4s;
}

.card-3 .card-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

@keyframes floatCard {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

.dashboard-row {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.content-grid {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px 60px;
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
}

.content-section {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 28px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.section-title-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-icon {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #10b981, #059669);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.section-icon svg {
  width: 22px;
  height: 22px;
  stroke: white;
}

.activity-icon {
  background: linear-gradient(135deg, #8b5cf6, #6d28d9);
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
}

.view-all-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.view-all-link:hover {
  color: #10b981;
}

.view-all-link svg {
  width: 16px;
  height: 16px;
}

.activities-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.activity-item:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateX(5px);
}

.activity-date {
  width: 60px;
  text-align: center;
  padding: 10px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.2), rgba(59, 130, 246, 0.2));
  border-radius: 12px;
}

.date-day {
  font-size: 24px;
  font-weight: 700;
  color: #ffffff;
  line-height: 1;
}

.date-month {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 4px;
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 6px 0;
}

.activity-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

.activity-badge {
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.activity-badge.new {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.2), rgba(245, 158, 11, 0.2));
  color: #f59e0b;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.side-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.side-card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.side-card-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.side-card-icon svg {
  width: 20px;
  height: 20px;
  stroke: white;
}

.side-card-title {
  font-size: 17px;
  font-weight: 600;
  color: #ffffff;
  margin: 0;
}

.recommendations-card .side-card-icon {
  background: linear-gradient(135deg, #10b981, #059669);
}

.quick-actions-card .side-card-icon.action-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.quick-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: translateY(-3px);
}

.quick-btn span {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.8);
}

.btn-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-icon svg {
  width: 22px;
  height: 22px;
  stroke: white;
}

.btn-icon.publish { background: linear-gradient(135deg, #10b981, #059669); }
.btn-icon.message { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
.btn-icon.favorite { background: linear-gradient(135deg, #ec4899, #be185d); }
.btn-icon.order { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }

.tags-card .side-card-icon {
  background: linear-gradient(135deg, #ec4899, #be185d);
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-item {
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  transition: all 0.3s ease;
}

.tag-item:hover {
  background: rgba(16, 185, 129, 0.2);
  color: #10b981;
}

.main-footer {
  background: rgba(0, 0, 0, 0.3);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 60px 24px 40px;
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 60px;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.footer-logo svg {
  width: 40px;
  height: 40px;
}

.footer-logo span {
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
}

.footer-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.6;
}

.footer-section h4 {
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
  margin: 0 0 20px 0;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.footer-links a {
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.footer-links a:hover {
  color: #10b981;
}

.social-links {
  display: flex;
  gap: 12px;
}

.social-link {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.social-link:hover {
  background: #10b981;
}

.social-link svg {
  width: 20px;
  height: 20px;
  stroke: rgba(255, 255, 255, 0.8);
}

.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 20px 24px;
  text-align: center;
}

.footer-bottom p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
  margin: 0;
}

.activity-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(8px);
  z-index: 1001;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  animation: fadeIn 0.2s ease;
}

.activity-modal-content {
  width: 100%;
  max-width: 600px;
  background: linear-gradient(135deg, rgba(20, 20, 40, 0.98), rgba(30, 30, 60, 0.98));
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 24px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  overflow: hidden;
  animation: slideUp 0.3s ease;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.activity-modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.activity-modal-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.activity-modal-badge.new {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.2), rgba(239, 68, 68, 0.2));
  color: #f59e0b;
}

.activity-modal-close {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.activity-modal-close:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.activity-modal-close svg {
  width: 20px;
  height: 20px;
}

.activity-modal-body {
  padding: 24px;
  overflow-y: auto;
  flex: 1;
}

.activity-modal-date {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(109, 40, 217, 0.2));
  border-radius: 16px;
  margin-bottom: 20px;
}

.activity-modal-day {
  font-size: 32px;
  font-weight: 700;
  color: white;
  line-height: 1;
}

.activity-modal-month {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-top: 4px;
}

.activity-modal-title {
  font-size: 24px;
  font-weight: 700;
  color: white;
  margin: 0 0 16px 0;
  line-height: 1.3;
}

.activity-modal-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.7;
  margin-bottom: 24px;
}

.activity-modal-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-detail-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.detail-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.2), rgba(5, 150, 105, 0.2));
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #10b981;
}

.detail-icon svg {
  width: 16px;
  height: 16px;
}

.detail-content {
  flex: 1;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
}

.activity-modal-footer {
  padding: 16px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.activity-modal-btn {
  width: 100%;
  padding: 14px 24px;
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.activity-modal-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
}

@media (max-width: 1200px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .side-column {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
  }

  .dashboard-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
  }

  .hero-title {
    font-size: 40px;
  }

  .hero-stats {
    justify-content: center;
  }

  .hero-actions {
    justify-content: center;
  }

  .hero-illustration {
    display: none;
  }

  .main-nav {
    display: none;
  }

  .footer-content {
    grid-template-columns: 1fr 1fr;
  }

  .side-column {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .hero-title {
    font-size: 32px;
  }

  .hero-stats {
    flex-wrap: wrap;
    gap: 20px;
  }

  .stat-divider {
    display: none;
  }

  .dashboard-row {
    grid-template-columns: 1fr;
  }

  .footer-content {
    grid-template-columns: 1fr;
  }
}
</style>
