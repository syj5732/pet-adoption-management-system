<template>
  <div class="adopt-audit-container">
    <!-- 🌟 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" size="default">
        <el-form-item label="申请人姓名">
          <el-input
            v-model="searchForm.realName"
            placeholder="请输入申请人姓名"
            clearable
            style="width: 180px;"
            @clear="handleSearch"
          />
        </el-form-item>

        <el-form-item label="申请状态">
          <el-select
            v-model="searchForm.applyStatus"
            placeholder="全部状态"
            clearable
            style="width: 150px;"
            @change="handleSearch"
          >
            <el-option label="待审核" :value="0" />
            <el-option label="已成功领养" :value="1" />
            <el-option label="审核驳回" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-wrapper">
      <el-table :data="auditTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column prop="applyId" label="申请单号" width="160" align="center" />
        <el-table-column label="目标宠物" width="110" align="center">
          <template #default="scope">
            {{ scope.row.petName || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="申请人姓名" width="110" align="center" />
        <el-table-column label="联系电话" width="130" align="center">
          <template #default="scope">
            {{ scope.row.phone || '暂无' }}
          </template>
        </el-table-column>
        <el-table-column prop="job" label="职业状况" width="130" align="center" show-overflow-tooltip />
        <el-table-column prop="liveType" label="居住环境" width="120" align="center" />
        <el-table-column prop="address" label="常住地址" min-width="150" show-overflow-tooltip />
        <el-table-column prop="petExperience" label="养宠经验描述" min-width="180" show-overflow-tooltip />

        <el-table-column label="认证图片" width="100" align="center">
          <template #default="scope">
            <el-button
              size="small"
              type="primary"
              icon="View"
              @click="viewImages(scope.row)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>

        <el-table-column prop="applyStatus" label="单据状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row.applyStatus)" size="small">
              {{ getStatusText(scope.row.applyStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="warning" icon="Stamp" :disabled="scope.row.applyStatus !== 0"
              @click="openAuditDialog(scope.row)">
              去审核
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

    <el-dialog v-model="dialogVisible" title="领养申请人工审批" width="500px" destroy-on-close>
      <div style="margin-bottom: 20px; font-size: 14px; color: #606266;">
        <p><b>当前审核单号：</b>{{ auditForm.applyId }}</p>
        <p><b>申请领养人：</b>{{ currentApplicant }}</p>
      </div>

      <el-form :model="auditForm" ref="auditFormRef" label-width="80px">
        <el-form-item label="审批结果" required>
          <el-radio-group v-model="auditForm.applyStatus">
            <el-radio :label="1">准予通过 (签发电子协议)</el-radio>
            <el-radio :label="2">予以驳回 (拒绝领养申请)</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="审核意见" required>
          <el-input v-model="auditForm.auditOpinion" type="textarea" rows="4" placeholder="请填写详细的审批批注或具体的拒绝原因..." />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitAuditResult">确 定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 🌟 认证图片查看对话框 -->
    <el-dialog v-model="imageDialogVisible" title="📷 认证资料查看" width="800px" destroy-on-close>
      <div style="text-align: center;">
        <el-image
          v-for="(img, index) in currentImages"
          :key="index"
          :src="img"
          :preview-src-list="currentImages"
          :initial-index="index"
          fit="contain"
          style="width: 200px; height: 200px; margin: 10px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);"
        />
      </div>
      <div v-if="currentImages.length === 0" style="text-align: center; padding: 40px; color: #999;">
        暂无上传的认证图片
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminApplyPage, auditAdoptApply } from '@/api/adopt'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const imageDialogVisible = ref(false) // 🌟 图片查看对话框
const currentApplicant = ref('')
const currentImages = ref([]) // 🌟 当前查看的图片列表

const auditTableData = ref([]) // 表格待审单据数据

// 🌟 搜索表单
const searchForm = reactive({
  realName: '',
  applyStatus: null
})

// 🌟 分页配置
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 🌟 审核表单变量：这里的属性字段名字，已经完全对齐了你发给我的 4.2 截图请求体！
const auditForm = reactive({
  applyId: '',       // 对应单据ID
  applyStatus: 1,    // 对应单据状态：1通过，2驳回
  auditOpinion: ''   // 对应审批意见内容
})

// 🌟 辅助方法：根据 petId 获取宠物名称（已通过后端 remark 字段返回）
const getPetName = (petId) => {
  return petMap.value[petId] || `ID: ${petId}`
}

// 获取后端申请列表数据
const fetchApplyList = async () => {
  loading.value = true
  try {
    const res = await getAdminApplyPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      applyStatus: searchForm.applyStatus != null ? searchForm.applyStatus : undefined,
      realName: searchForm.realName || undefined
    })
    if (res.code === 200) {
      let records = res.data.records || []
      pagination.total = res.data.total || 0

      // 🌟 处理每条记录的电话和图片
      auditTableData.value = records.map(apply => {
        // 1. 处理认证图片（applyImg 是 JSON 字符串）
        let images = []
        if (apply.applyImg) {
          try {
            const parsed = JSON.parse(apply.applyImg)
            images = Array.isArray(parsed) ? parsed : [parsed]
          } catch (e) {
            images = [apply.applyImg]
          }
        }

        // 🌟 为每张图片拼接完整的访问路径
        const baseUrl = 'http://localhost:8080/api/uploads/'
        apply.images = images.map(img => {
          return img.startsWith('http') ? img : baseUrl + img
        })

        console.log('📷 数据处理 - 申请单:', apply.applyId, '图片:', apply.images)

        // 2. 电话字段从 remark 中提取（如果后端已填充）
        // 注意：如果后端没有返回 phone 字段，这里会是 undefined
        apply.phone = apply.phone || '暂无'

        return apply
      })
    } else {
      ElMessage.error(res.message || '获取申请列表失败')
    }
  } catch (error) {
    console.error('获取申请列表出错：', error)
    ElMessage.error('获取申请列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchApplyList()
})

// 🌟 搜索处理
const handleSearch = () => {
  pagination.pageNum = 1
  fetchApplyList()
}

// 🌟 重置搜索
const resetSearch = () => {
  searchForm.realName = ''
  searchForm.applyStatus = null
  pagination.pageNum = 1
  fetchApplyList()
}

// 🌟 分页大小改变
const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchApplyList()
}

// 🌟 页码改变
const handleCurrentChange = (val) => {
  pagination.pageNum = val
  fetchApplyList()
}

// 打开审核弹窗并回显对应的单据ID
const openAuditDialog = (row) => {
  dialogVisible.value = true
  currentApplicant.value = row.realName

  // 给表单赋上当前选中行的applyId值（完全对应 4.2 请求体）
  auditForm.applyId = row.applyId
  auditForm.applyStatus = 1 // 默认选中通过
  auditForm.auditOpinion = '实地评测房屋环境达标，资料属实，准予通过，并签发电子领养协议。' // 默认填入组长截图里的精美审批语
}

// 🌟 查看认证图片
const viewImages = (row) => {
  console.log('📷 查看图片 - 原始数据:', row)
  console.log('📷 查看图片 - 图片列表:', row.images)
  currentImages.value = row.images || []
  console.log('📷 查看图片 - 设置后的 currentImages:', currentImages.value)
  imageDialogVisible.value = true
}

// 🌟 点击弹窗“确定”按钮时触发的提交方法（对应接口 4.2）
const submitAuditResult = async () => {
  if (!auditForm.auditOpinion.trim()) {
    ElMessage.warning('审核意见内容不能为空！')
    return
  }

  submitLoading.value = true
  console.log('前端向后端发起 PUT 请求，执行 4.2 审批提交。发送的 Body 为：', auditForm)

  try {
    // 🌟 核心修复：将前端的字段名映射为后端 @RequestParam 要求的名称
    const params = {
      applyId: auditForm.applyId,
      status: auditForm.applyStatus, // 后端叫 status，前端叫 applyStatus
      opinion: auditForm.auditOpinion // 后端叫 opinion，前端叫 auditOpinion
    }

    const res = await auditAdoptApply(params)
    if (res.code === 200) {
      ElMessage.success('审批处理完成！')
      submitLoading.value = false
      dialogVisible.value = false
      fetchApplyList()
    } else {
      ElMessage.error(res.message || '审批失败')
      submitLoading.value = false
    }
  } catch (error) {
    console.error(error)
    submitLoading.value = false
    ElMessage.error('审批失败，请检查后端服务')
  }
}

// 辅助方法：状态样式转换
const getStatusTag = (status) => {
  if (status === 0) return 'info'
  if (status === 1) return 'success' // 审核通过/领养成功
  return 'danger' // 审核驳回
}

// 辅助方法：状态文字转换
const getStatusText = (status) => {
  if (status === 0) return '待审核'
  if (status === 1) return '已成功领养' // 一步到位，不再区分初审终审
  return '审核驳回'
}
</script>

<style scoped>
.adopt-audit-container {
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
