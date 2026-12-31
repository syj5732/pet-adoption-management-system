<template>
  <div class="sys-news-container">
    <!-- 🌟 搜索和操作栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题关键词" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="请选择分类" clearable style="width: 150px">
            <el-option label="系统公告" :value="0" />
            <el-option label="救助故事" :value="1" />
            <el-option label="养宠科普" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" icon="Plus" @click="openAddDialog">新增公告</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 🌟 数据表格 -->
    <div class="table-wrapper">
      <el-table :data="newsTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="newsId" label="公告ID" width="180" align="center" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="content" label="内容摘要" min-width="260" show-overflow-tooltip />

        <el-table-column prop="category" label="分类" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getCategoryType(scope.row.category)" size="small">
              {{ getCategoryText(scope.row.category) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="viewCount" label="浏览量" width="100" align="center" />

        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />

        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" icon="Edit" @click="openEditDialog(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" icon="Delete" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 🌟 分页组件 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchNewsList"
        @current-change="fetchNewsList"
      />
    </div>

    <!-- 🌟 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑公告' : '新增公告'"
      width="700px"
      destroy-on-close
    >
      <el-form :model="newsForm" ref="newsFormRef" label-width="100px" :rules="formRules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newsForm.title" placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-radio-group v-model="newsForm.category">
            <el-radio :label="0">系统公告</el-radio>
            <el-radio :label="1">救助故事</el-radio>
            <el-radio :label="2">养宠科普</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="newsForm.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
            <el-radio :label="2">已下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="newsForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入公告详细内容（支持富文本HTML）"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="newsForm.remark"
            type="textarea"
            :rows="3"
            placeholder="内部审核备注（选填）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNewsPage, createNews, updateNews, deleteNews } from '@/api/news'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const newsTableData = ref([])
const newsFormRef = ref(null)

// 🌟 搜索表单
const searchForm = reactive({
  title: '',
  category: null,
  status: null
})

// 🌟 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 🌟 表单数据
const newsForm = reactive({
  newsId: null,
  title: '',
  content: '',
  category: 0,
  status: 1,
  remark: ''
})

// 🌟 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入正文内容', trigger: 'blur' }
  ]
}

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

// 🌟 获取状态标签类型
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

// 🌟 获取状态文本
const getStatusText = (status) => {
  const texts = { 0: '草稿', 1: '已发布', 2: '已下架' }
  return texts[status] || '未知'
}

// 🌟 获取新闻列表
const fetchNewsList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      title: searchForm.title || undefined,
      category: searchForm.category,
      status: searchForm.status
    }
    const res = await getNewsPage(params)
    if (res.code === 200) {
      newsTableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取公告列表失败')
    }
  } catch (error) {
    console.error('获取公告列表出错：', error)
    ElMessage.error('获取公告列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

// 🌟 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  fetchNewsList()
}

// 🌟 重置
const handleReset = () => {
  searchForm.title = ''
  searchForm.category = null
  searchForm.status = null
  pagination.pageNum = 1
  fetchNewsList()
}

// 🌟 打开新增对话框
const openAddDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 🌟 打开编辑对话框
const openEditDialog = (row) => {
  isEdit.value = true
  newsForm.newsId = row.newsId
  newsForm.title = row.title
  newsForm.content = row.content
  newsForm.category = row.category
  newsForm.status = row.status
  newsForm.remark = row.remark || ''
  dialogVisible.value = true
}

// 🌟 重置表单
const resetForm = () => {
  newsForm.newsId = null
  newsForm.title = ''
  newsForm.content = ''
  newsForm.category = 0
  newsForm.status = 1
  newsForm.remark = ''
  if (newsFormRef.value) {
    newsFormRef.value.clearValidate()
  }
}

// 🌟 提交表单
const submitForm = async () => {
  if (!newsFormRef.value) return

  await newsFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      const res = isEdit.value
        ? await updateNews(newsForm)
        : await createNews(newsForm)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功！' : '新增成功！')
        dialogVisible.value = false
        fetchNewsList()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      console.error('提交失败：', error)
      ElMessage.error('操作失败，请检查后端服务')
    } finally {
      submitLoading.value = false
    }
  })
}

// 🌟 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除公告「${row.title}」吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteNews(row.newsId)
      if (res.code === 200) {
        ElMessage.success('删除成功！')
        fetchNewsList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除失败：', error)
      ElMessage.error('删除失败，请检查后端服务')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

onMounted(() => {
  fetchNewsList()
})
</script>

<style scoped>
.sys-news-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.search-bar {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.table-wrapper {
  margin-top: 5px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
