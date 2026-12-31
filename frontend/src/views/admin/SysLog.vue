<template>
  <div class="sys-log-container">
    <!-- 🌟 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="操作人">
          <el-input v-model="searchForm.operatorName" placeholder="请输入操作人" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="业务模块">
          <el-input v-model="searchForm.title" placeholder="请输入模块名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="成功" :value="0" />
            <el-option label="失败" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 🌟 数据表格 -->
    <div class="table-wrapper">
      <el-table :data="logTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="logId" label="日志ID" width="180" align="center" />
        <el-table-column prop="operatorName" label="操作人" width="120" align="center" />
        <el-table-column prop="title" label="业务模块" width="140" align="center" />
        <el-table-column label="动作类型" width="130" align="center">
          <template #default="scope">
            <el-tag :type="getBusinessTypeTag(scope.row.businessType)" size="small">
              {{ getBusinessTypeText(scope.row.businessType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operIp" label="客户端IP" width="140" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="100" align="center" />
        <el-table-column prop="logTime" label="发生时间" width="180" align="center" />
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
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
        @size-change="fetchLogList"
        @current-change="fetchLogList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSysLogPage, deleteSysLog } from '@/api/syslog'

const loading = ref(false)
const logTableData = ref([])

// 🌟 搜索表单
const searchForm = reactive({
  operatorName: '',
  title: '',
  status: null
})

// 🌟 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 🌟 获取日志列表
const fetchLogList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      operatorName: searchForm.operatorName || undefined,
      title: searchForm.title || undefined,
      status: searchForm.status
    }
    const res = await getSysLogPage(params)
    if (res.code === 200) {
      logTableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取日志失败')
    }
  } catch (error) {
    console.error('获取日志失败：', error)
    ElMessage.error('获取日志失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

// 🌟 搜索
const handleSearch = () => {
  pagination.pageNum = 1
  fetchLogList()
}

// 🌟 重置
const handleReset = () => {
  searchForm.operatorName = ''
  searchForm.title = ''
  searchForm.status = null
  pagination.pageNum = 1
  fetchLogList()
}

onMounted(() => {
  fetchLogList()
})

// 🌟 辅助方法：动作类型转换
const getBusinessTypeText = (type) => {
  const map = { 0: '其他', 1: '新增', 2: '修改', 3: '删除', 4: '审核授权' }
  return map[type] || '未知'
}

// 🌟 辅助方法：动作类型标签颜色
const getBusinessTypeTag = (type) => {
  const map = { 0: 'info', 1: 'success', 2: 'primary', 3: 'danger', 4: 'warning' }
  return map[type] || 'info'
}

// 🌟 删除日志
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除该条操作日志吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteSysLog(row.logId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchLogList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除日志出错：', error)
      ElMessage.error('删除失败，请检查后端服务')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.sys-log-container {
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
