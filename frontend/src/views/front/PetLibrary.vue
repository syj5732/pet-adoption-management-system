<template>
  <div class="pet-library-container">
    <div class="library-banner">
      <h1>🐾 流浪动物领养中心</h1>
      <p>用领养代替购买，给流浪的毛孩子一个温暖的家</p>
    </div>

    <div class="filter-wrapper">
      <el-form :inline="true" :model="searchForm" size="default">
        <el-form-item label="宠物类别">
          <el-radio-group v-model="searchForm.petType" @change="handleSearch">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="猫">猫猫</el-radio-button>
            <el-radio-button label="狗">狗狗</el-radio-button>
            <el-radio-button label="其他">其他</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="品种搜索" style="margin-left: 20px;">
          <el-input v-model="searchForm.petBreed" placeholder="输入品种，如: 金毛" clearable @clear="handleSearch"
            style="width: 200px;">
            <template #append>
              <el-button icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </el-form-item>
      </el-form>
    </div>

    <div class="cards-grid" v-loading="loading">
      <el-empty v-if="filteredPetList.length === 0" description="暂无符合条件的毛孩子等待领养" />

      <el-card v-for="pet in filteredPetList" :key="pet.petId" class="pet-card" :body-style="{ padding: '0px' }"
        shadow="hover">
        <div class="card-image-wrapper">
          <el-image
            :src="Array.isArray(pet.petImages) && pet.petImages.length > 0 ? pet.petImages[0] : '/default-pet.png'"
            fit="cover"
            class="pet-image"
          />
          <el-tag :type="getStatusTag(pet.petStatus)" class="status-tag" effect="dark">
            {{ getStatusText(pet.petStatus) }}
          </el-tag>
        </div>

        <div class="card-info">
          <div class="info-header">
            <span class="pet-name">{{ pet.petName }}</span>
            <el-tag size="small" type="info" round>{{ pet.petBreed }}</el-tag>
          </div>

          <div class="info-tags">
            <el-tag size="small" title="性别">性别: {{ getGenderText(pet.petGender) }}</el-tag>
            <el-tag size="small" type="success" title="年龄">年龄: {{ getAgeText(pet.ageYear, pet.ageMonth) }}</el-tag>
            <el-tag size="small" type="warning" title="疫苗">疫苗: {{ getVaccineText(pet.isVaccine) }}</el-tag>
          </div>

          <p class="pet-desc">{{ pet.description }}</p>
          <div class="rescue-addr">📍 救助地点: {{ pet.rescueAddress }}</div>

          <div class="card-action">
            <el-button type="primary" class="adopt-btn" round :disabled="pet.petStatus !== 0"
              @click="openApplyDialog(pet)">
              {{ pet.petStatus === 0 ? '申请领养它' : '已被预定/领养' }}
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrapper">
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize"
        layout="prev, pager, next" :total="pagination.total" @current-change="handleCurrentChange" />
    </div>

    <el-dialog v-model="dialogVisible" title="🐾 填写领养申请表" width="500px" destroy-on-close>
      <div class="apply-notice">
        请如实填写以下问卷，救助站管理员将在3个工作日内进行人工审核，请保持电话畅通！
      </div>

      <el-form :model="applyForm" ref="applyFormRef" label-width="100px">
        <el-form-item label="意向宠物">
          <el-input :value="targetPetName" disabled style="font-weight: bold;" />
        </el-form-item>
        <el-form-item label="真实姓名" required>
          <el-input v-model="applyForm.realName" placeholder="请输入您的姓名" />
        </el-form-item>
        <el-form-item label="职业状况" required>
          <el-select v-model="applyForm.job" placeholder="请选择您的职业类型" style="width: 100%;">
            <el-option label="互联网/软件/电子" value="互联网软件工程师" />
            <el-option label="公务员/事业单位/教师" value="体制内教职工" />
            <el-option label="自由职业/个体工商户" value="自由职业者" />
            <el-option label="在校学生" value="在校学生" />
          </el-select>
        </el-form-item>
        <el-form-item label="居住环境" required>
          <el-select v-model="applyForm.liveType" placeholder="请选择居住条件" style="width: 100%;">
            <el-option label="自有住房（独居/与家人同住）" value="自有房产" />
            <el-option label="租房（整租独立居住）" value="独立租房" />
            <el-option label="租房（与他人合租）" value="合租环境" />
          </el-select>
        </el-form-item>
        <el-form-item label="常住地址" required>
          <el-input v-model="applyForm.address" placeholder="请输入您的常住详细地址" />
        </el-form-item>
        <el-form-item label="养宠经验" required>
          <el-input v-model="applyForm.petExperience" type="textarea" rows="3"
            placeholder="请简要描述您的养宠经历（如：没养过但做足了功课等）..." />
        </el-form-item>

        <el-form-item label="证明材料" required>
          <div class="upload-tip">请上传您的身份证件及常住家庭环境实景图（限4张）</div>
          <el-upload
            v-model:file-list="uploadedImages"
            action="/api/common/upload"
            :headers="{ 'Authorization': 'Bearer ' + authToken }"
            list-type="picture-card"
            :limit="4"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            :on-exceed="handleUploadExceed"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">我再想想</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitApply">提 交 申 请</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getPetPage } from '@/api/pet'
import { applyAdopt } from '@/api/adopt'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const targetPetName = ref('')

const petList = ref([])
const searchForm = reactive({ petType: '', petBreed: '' })
const pagination = reactive({ pageNum: 1, pageSize: 8, total: 0 })

const uploadedImages = ref([])

// 🌟 核心修复：使用 ref 存储 Token，确保在模板渲染时已定义
const authToken = ref('')

const applyForm = reactive({
  petId: '',
  realName: '',
  job: '',
  liveType: '',
  address: '',
  petExperience: '',
  applyImg: ''
})

// 🌟 核心增强：用 Vue 计算属性做前端联动过滤，让“全部、猫、狗、其他”点击按钮时立刻起作用！
const filteredPetList = computed(() => {
  return petList.value.filter(pet => {
    // 增加空值保护，防止后端返回的字段为 null 导致前端报错
    const matchType = !searchForm.petType || (pet.petType && pet.petType === searchForm.petType)
    const matchBreed = !searchForm.petBreed || (pet.petBreed && pet.petBreed.includes(searchForm.petBreed))
    return matchType && matchBreed
  })
})

const fetchPetList = async () => {
  loading.value = true
  try {
    const res = await getPetPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      petType: searchForm.petType || undefined,
      petBreed: searchForm.petBreed || undefined
    })

    if (res.code === 200) {
      // 后端返回的是 MyBatis-Plus 的 Page 对象，数据在 records 字段中
      const pageData = res.data;
      let records = pageData.records || []

      // 🌟 核心修复：处理 petImages 字段（可能是字符串数组或 JSON 字符串）
      petList.value = records.map(pet => {
        // 1. 尝试解析 petImg (后端返回的字段名是 petImg)
        let images = []
        if (pet.petImg) {
          try {
            const parsed = JSON.parse(pet.petImg)
            images = Array.isArray(parsed) ? parsed : [parsed]
          } catch (e) {
            images = [pet.petImg]
          }
        }

        // 2. 拼接完整路径
        const baseUrl = 'http://localhost:8080/api/uploads/'
        pet.petImages = images.map(img => img.startsWith('http') ? img : baseUrl + img)

        // 3. 映射描述字段
        pet.description = pet.petDesc || ''

        return pet
      })

      pagination.total = pageData.total || 0
    } else {
      ElMessage.error(res.message || '获取宠物列表失败')
    }
  } catch (error) {
    console.error('获取宠物列表出错：', error)
    ElMessage.error('获取宠物列表失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  authToken.value = localStorage.getItem('token') || ''
  fetchPetList()
})

const openApplyDialog = (pet) => {
  dialogVisible.value = true
  targetPetName.value = pet.petName

  uploadedImages.value = []
  applyForm.petId = pet.petId
  applyForm.realName = ''
  applyForm.job = ''
  applyForm.liveType = ''
  applyForm.address = ''
  applyForm.petExperience = ''
  applyForm.applyImg = ''
}

const handleUploadSuccess = (response, uploadFile) => {
  uploadFile.urlPath = response.data || '/uploads/' + uploadFile.name
  ElMessage.success('证明照片上传成功！')
}

const handleUploadRemove = () => {
  ElMessage.info('已移除该证明材料')
}

const handleUploadExceed = () => {
  ElMessage.warning('最多只能上传 4 张证明资料哦！')
}

const submitApply = async () => {
  if (!applyForm.realName || !applyForm.address || !applyForm.petExperience) {
    ElMessage.warning('请将申请表单信息填写完整！')
    return
  }
  if (uploadedImages.value.length === 0) {
    ElMessage.warning('为了提高通过率，请至少上传一张家庭环境或证件图！')
    return
  }

  submitLoading.value = true

  const pathArray = uploadedImages.value.map(file => file.urlPath || file.url)
  applyForm.applyImg = JSON.stringify(pathArray)

  console.log('触发 4.1 接口，发送给后端的 Body 数据模型：', applyForm)
  try {
    const res = await applyAdopt(applyForm)
    if (res.code === 200) {
      ElMessage.success('您的领养申请已成功提交！后台管理员将尽快审核！')
      dialogVisible.value = false
      fetchPetList()
    } else {
      ElMessage.error(res.message || '提交申请失败')
    }
  } catch (error) {
    console.error('提交申请出错：', error)
    ElMessage.error('提交申请失败，请检查后端服务')
  } finally {
    submitLoading.value = false
  }
}

// 联动前端搜索
const handleSearch = () => {
  pagination.pageNum = 1
  fetchPetList()
}
const handleCurrentChange = (val) => {
  pagination.pageNum = val
  fetchPetList()
}

// 🌟 字段映射工具函数：将后端的枚举值转换为前端友好的显示文本
const getGenderText = (gender) => {
  if (gender === 0) return '母';
  if (gender === 1) return '公';
  return '未知';
}

const getAgeText = (year, month) => {
  if (!year && !month) return '未知';
  let text = '';
  if (year > 0) text += `${year}岁`;
  if (month > 0) text += `${month}个月`;
  return text || '未满月';
}

const getVaccineText = (status) => {
  if (status === 0) return '未接种';
  if (status === 1) return '已接种';
  if (status === 2) return '接种中';
  return '未知';
}

const getStatusTag = (status) => {
  if (status === 0) return 'success'
  if (status === 1) return 'warning'
  if (status === 3) return 'danger'
  if (status === 4) return 'danger' // 🌟 紧急回收中
  return 'info'
}
const getStatusText = (status) => {
  if (status === 0) return '寻求领养'
  if (status === 1) return '有缘人审核中'
  if (status === 2) return '已被领养'
  if (status === 3) return '救助医疗/隔离中'
  if (status === 4) return '🚨 紧急回收中' // 🌟 紧急回收状态
  return '未知状态'
}
</script>

<style scoped>
.pet-library-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 10px;
}

.library-banner {
  background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
  padding: 40px 20px;
  border-radius: 12px;
  text-align: center;
  margin-bottom: 25px;
  box-shadow: 0 4px 15px rgba(255, 183, 77, 0.15);
}

.library-banner h1 {
  margin: 0 0 10px 0;
  color: #e65100;
  font-size: 28px;
}

.library-banner p {
  margin: 0;
  color: #ef6c00;
  font-size: 15px;
}

.filter-wrapper {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 25px;
}

.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(270px, 1fr));
  gap: 25px;
}

.pet-card {
  border-radius: 10px;
  overflow: hidden;
  transition: all 0.3s;
  border: 1px solid #f0f0f0;
}

.pet-card:hover {
  transform: translateY(-5px);
}

.card-image-wrapper {
  position: relative;
  height: 220px;
  width: 100%;
  background-color: #f5f7fa;
}

.pet-image {
  width: 100%;
  height: 100%;
}

.status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
}

.card-info {
  padding: 15px;
  text-align: left;
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.pet-name {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.info-tags {
  display: flex;
  gap: 5px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.pet-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  margin: 0 0 12px 0;
}

.rescue-addr {
  font-size: 12px;
  color: #909399;
  margin-bottom: 15px;
}

.adopt-btn {
  width: 100%;
  height: 38px;
  font-size: 14px;
  font-weight: bold;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 35px;
}

.apply-notice {
  background-color: #f4f4f5;
  color: #909399;
  padding: 10px 15px;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 20px;
  border-left: 4px solid #909399;
}

.upload-tip {
  font-size: 12px;
  color: #f56c6c;
  line-height: 1.2;
  margin-bottom: 8px;
  width: 100%;
}
</style>
