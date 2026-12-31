<template>
  <div class="visit-manage-container">
    <!-- 🌟 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" size="default">
        <el-form-item label="领养人姓名">
          <el-input
            v-model="searchForm.realName"
            placeholder="请输入领养人姓名"
            clearable
            style="width: 160px;"
            @clear="handleSearch"
          />
        </el-form-item>

        <el-form-item label="宠物名称">
          <el-input
            v-model="searchForm.petName"
            placeholder="请输入宠物名称"
            clearable
            style="width: 160px;"
            @clear="handleSearch"
          />
        </el-form-item>

        <el-form-item label="回访阶段">
          <el-select
            v-model="searchForm.stageTag"
            placeholder="全部阶段"
            clearable
            style="width: 140px;"
            @change="handleSearch"
          >
            <el-option label="7天回访" value="7天回访" />
            <el-option label="百日回访" value="百日回访" />
            <el-option label="年度回访" value="年度回访" />
            <el-option label="紧急干预" value="紧急干预" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-wrapper">
      <el-table :data="visitTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="visitId" label="任务ID" width="150" align="center" />
        <el-table-column prop="petName" label="宠物名称" width="110" align="center" />
        <el-table-column prop="realName" label="领养人姓名" width="110" align="center" />
        <el-table-column prop="phone" label="联系电话" width="130" align="center" />

        <el-table-column prop="stageTag" label="当前回访阶段" min-width="120" align="center">
          <template #default="scope">
            <el-tag type="info" effect="plain">{{ scope.row.stageTag }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="visitTime" label="预计回访时间" width="180" align="center" />

        <el-table-column prop="visitContent" label="回访详细内容" min-width="200" show-overflow-tooltip />

        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <!-- 🌟 判断是否为紧急干预任务 -->
            <el-button
              v-if="scope.row.taskType === 1"
              size="small"
              type="success"
              icon="CircleCheck"
              @click="handleResolveEmergency(scope.row)">
              ✅ 已解决
            </el-button>
            <el-button
              v-else
              size="small"
              type="primary"
              icon="DocumentAdd"
              @click="openVisitDialog(scope.row)">
              登记回访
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
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="流浪动物领养后期跟踪回访登记" width="520px" destroy-on-close>
      <div
        style="background-color: #fcfdfe; padding: 12px; border-radius: 6px; margin-bottom: 20px; font-size: 14px; border: 1px solid #eef1f6;">
        <span style="margin-right: 20px;"><b>追踪宠物：</b>{{ currentPet }}</span>
        <span><b>领养家庭：</b>{{ currentApplicant }}</span>
      </div>

      <el-form :model="visitForm" ref="visitFormRef" label-width="100px" style="padding-right: 15px;">
        <el-form-item label="关联申请单">
          <el-input v-model="visitForm.applyId" disabled />
        </el-form-item>

        <el-form-item label="回访阶段">
          <el-input v-model="visitForm.stageTag" disabled />
        </el-form-item>

        <el-form-item label="执行时间" required>
          <el-date-picker v-model="visitForm.visitTime" type="datetime" placeholder="选择本次回访的准确时间"
            value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
        </el-form-item>

        <el-form-item label="养宠状态评估" required>
          <el-radio-group v-model="visitForm.visitStatus">
            <el-radio :label="0">正常 (宠物健在且生活良好)</el-radio>
            <el-radio :label="1">异常 (存在虐待或弃养隐患)</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="回访详细汇报" required>
          <el-input v-model="visitForm.visitContent" type="textarea" rows="4"
            placeholder="请详实登记本次上门或视频回访的沟通内容、流浪动物在家庭中的实际精神状态、体格健康情况..." />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitVisitForm">保 存 登 记</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTodoVisitList, submitVisitRecord, resolveEmergencyTask } from '@/api/visit'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)

const currentPet = ref('')
const currentApplicant = ref('')
const visitTableData = ref([]) // 表格响应数据存放地

// 🌟 搜索表单
const searchForm = reactive({
  realName: '',
  petName: '',
  stageTag: ''
})

// 🌟 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 🌟 5.2 提交回访记录的表单变量：字段名称完全对应你的接口截图 Body！
const visitForm = reactive({
  visitId: '',      // 🌟 核心修复：回访记录ID（用于UPDATE操作）
  applyId: '',        // 关联申请单号
  stageTag: '',       // 回访所处阶段标签
  visitTime: '',      // 实际执行时间
  visitContent: '',   // 详细沟通内容文本
  visitImages: '',    // 回访图片（JSON字符串格式）
  visitStatus: 0      // 健康状态评估：0正常，1异常
})

// 获取待回访任务列表
const fetchVisitTasks = async () => {
  loading.value = true
  try {
    const res = await getTodoVisitList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      realName: searchForm.realName || undefined,
      petName: searchForm.petName || undefined,
      stageTag: searchForm.stageTag || undefined
    })
    if (res.code === 200) {
      visitTableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.message || '获取回访列表失败')
    }
  } catch (error) {
    console.error('获取回访列表出错：', error)
    ElMessage.error('获取回访列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchVisitTasks()
})

// 🌟 搜索处理
const handleSearch = () => {
  pagination.pageNum = 1
  fetchVisitTasks()
}

// 🌟 重置搜索
const resetSearch = () => {
  searchForm.realName = ''
  searchForm.petName = ''
  searchForm.stageTag = ''
  pagination.pageNum = 1
  fetchVisitTasks()
}

// 🌟 分页大小改变
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchVisitTasks()
}

// 🌟 页码改变
const handleCurrentChange = (val) => {
  pagination.pageNum = val
  fetchVisitTasks()
}

// 点击操作列“登记回访”时触发，自动回显单据信息并填充截图中的范例数据
const openVisitDialog = (row) => {
  dialogVisible.value = true
  currentPet.value = row.petName
  currentApplicant.value = row.realName

  // 自动化对应 5.2 请求字段填充
  visitForm.visitId = row.visitId  // 🌟 核心修复：保存回访记录ID
  visitForm.applyId = row.applyId
  visitForm.stageTag = row.stageTag

  // 🌟 核心修复：使用当前时间作为默认值，格式为 "yyyy-MM-dd HH:mm:ss"
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  visitForm.visitTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`

  visitForm.visitStatus = 0 // 默认良好
  visitForm.visitContent = '今日完成上门，宠物健康开朗，疫苗齐全。判定正常。' // 默认填入截图里的精美内容文本
}

// 🌟 点击“保存登记”按钮时提交数据（对应 5.2 接口 POST）
const submitVisitForm = async () => {
  if (!visitForm.visitTime) {
    ElMessage.warning('请选择执行回访的准确时间！')
    return
  }
  if (!visitForm.visitContent.trim()) {
    ElMessage.warning('请填写回访汇报登记内容！')
    return
  }

  submitLoading.value = true

  // 🌟 核心修复：将 visitImages 数组转换为 JSON 字符串（如果还是数组的话）
  const submitData = { ...visitForm }
  if (Array.isArray(submitData.visitImages)) {
    submitData.visitImages = JSON.stringify(submitData.visitImages)
  }

  console.log('前端向后端发起 POST 请求，提交 5.2 回访单据。发送的 Body 为：', submitData)

  try {
    try {
      const res = await submitVisitRecord(submitData)
      if (res.code === 200) {
        ElMessage.success('回访登记成功！')
        submitLoading.value = false
        dialogVisible.value = false
        fetchVisitTasks()
      } else {
        ElMessage.error(res.message || '登记失败')
        submitLoading.value = false
      }
    } catch (error) {
      console.error(error)
      submitLoading.value = false
      ElMessage.error('登记失败，请检查后端服务')
    }

  } catch (error) {
    console.error(error)
    submitLoading.value = false
  }
}

// 🌟 新增：处理紧急干预任务解决
const handleResolveEmergency = (row) => {
  ElMessageBox.confirm(
    `确定要将此紧急干预任务标记为已解决吗？宠物状态将恢复为【待领养】。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await resolveEmergencyTask(row.visitId)
      if (res.code === 200) {
        ElMessage.success('紧急干预任务已解决，宠物状态已恢复为待领养！')
        fetchVisitTasks()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      console.error('解决紧急干预任务出错：', error)
      ElMessage.error('操作失败，请检查后端服务')
    }
  }).catch(() => {
    // 用户取消操作
  })
}
</script>

<style scoped>
.visit-manage-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  min-height: 100vh;
}

/* 🌟 搜索栏样式 */
.search-bar {
  background-color: #fafafa;
  padding: 18px 18px 0 18px;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
  margin-bottom: 15px;
}

/* 🌟 分页样式 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.table-wrapper {
  margin-top: 5px;
}
</style>
