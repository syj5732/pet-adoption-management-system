<template>
  <div class="news-list-container">
    <h3 class="page-title">📢 救助站通知资讯中心</h3>

    <!-- 🌟 分类筛选 -->
    <div class="filter-bar">
      <el-radio-group v-model="selectedCategory" @change="handleFilterChange">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="0">系统公告</el-radio-button>
        <el-radio-button :label="1">救助故事</el-radio-button>
        <el-radio-button :label="2">养宠科普</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 🌟 新闻列表 -->
    <div class="news-wrapper" v-loading="loading">
      <el-empty v-if="!loading && listData.length === 0" description="暂无资讯" />
      <el-card v-for="news in listData" :key="news.newsId" class="news-card" shadow="hover">
        <div class="news-header">
          <el-tag :type="getCategoryType(news.category)" size="small" style="margin-right: 12px;">
            {{ getCategoryText(news.category) }}
          </el-tag>
          <strong class="news-title">{{ news.title }}</strong>
          <span class="news-time">{{ formatTime(news.createTime) }}</span>
        </div>
        <p class="news-content">{{ truncateContent(news.content, 150) }}</p>
        <div class="news-footer">
          <span class="view-count">👁️ {{ news.viewCount || 0 }} 次阅读</span>
          <el-button type="primary" size="small" link @click="viewDetail(news)">查看详情 →</el-button>
        </div>
      </el-card>
    </div>

    <!-- 🌟 分页组件 -->
    <div class="pagination-wrapper" v-if="pagination.total > 0">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchNewsList"
        @current-change="fetchNewsList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const selectedCategory = ref(null)
const listData = ref([])

// 🌟 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 🌟 获取分类标签类型
const getCategoryType = (category) => {
  const types = { 0: 'danger', 1: 'success', 2: 'warning' }
  return types[category] || 'info'
}

// 🌟 获取分类文本
const getCategoryText = (category) => {
  const texts = { 0: '系统公告', 1: '救助故事', 2: '养宠科普' }
  return texts[category] || '未知'
}

// 🌟 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  // 如果已经是标准格式，直接返回前16位（yyyy-MM-dd HH:mm）
  return timeStr.substring(0, 16)
}

// 🌟 截断内容
const truncateContent = (content, maxLength) => {
  if (!content) return ''
  // 去除HTML标签
  const text = content.replace(/<[^>]+>/g, '')
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

// 🌟 获取新闻列表（公开接口，不需要认证）
const fetchNewsList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/news/page',
      method: 'get',
      params: {
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize,
        category: selectedCategory.value,
        status: 1  // 只查询已发布的
      }
    })

    if (res.code === 200) {
      listData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取资讯列表失败')
    }
  } catch (error) {
    console.error('获取资讯列表出错：', error)
    ElMessage.error('获取资讯列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

// 🌟 分类筛选变化
const handleFilterChange = () => {
  pagination.pageNum = 1
  fetchNewsList()
}

// 🌟 查看详情（简单实现，可以后续扩展为详情页）
const viewDetail = (news) => {
  ElMessage.info(`查看《${news.title}》详情功能待开发`)
  // TODO: 可以跳转到详情页或打开对话框显示完整内容
}

onMounted(() => {
  fetchNewsList()
})
</script>

<style scoped>
.news-list-container {
  max-width: 900px;
  margin: 0 auto;
  text-align: left;
  padding-bottom: 40px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 20px;
  font-weight: bold;
}

.filter-bar {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.news-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.news-card {
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  transition: all 0.3s;
}

.news-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.news-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.news-title {
  font-size: 16px;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.news-time {
  font-size: 13px;
  color: #909399;
  margin-left: 15px;
}

.news-content {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.news-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.view-count {
  font-size: 13px;
  color: #909399;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>
