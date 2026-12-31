<template>
  <div class="pet-manage-container">
    <div class="search-wrapper">
      <el-form :inline="true" :model="searchForm" size="default">
        <el-form-item label="宠物大类">
          <el-select v-model="searchForm.petType" placeholder="全部" clearable style="width: 120px;">
            <el-option label="猫" value="猫" />
            <el-option label="狗" value="狗" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="具体品种">
          <el-input v-model="searchForm.petBreed" placeholder="请输入品种，如金毛" clearable style="width: 180px;" />
        </el-form-item>

        <el-form-item label="领养状态">
          <el-select v-model="searchForm.petStatus" placeholder="全部" clearable style="width: 120px;">
            <el-option label="待领养" :value="0" />
            <el-option label="审核中" :value="1" />
            <el-option label="已领养" :value="2" />
            <el-option label="隔离/医疗中" :value="3" />
            <el-option label="🚨 紧急回收中" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="action-wrapper" style="margin-bottom: 15px; text-align: left;">
      <el-button type="success" icon="Plus" @click="openDialog('add')">新增宠物档案</el-button>
    </div>

    <div class="table-wrapper">
      <el-table :data="petTableData" border style="width: 100%" v-loading="loading" stripe>
        <el-table-column label="宠物照片" width="110" align="center">
          <template #default="scope">
            <el-image style="width: 70px; height: 70px; border-radius: 6px;"
              :src="Array.isArray(scope.row.petImages) && scope.row.petImages.length > 0 ? scope.row.petImages[0] : '/default-pet.png'"
              fit="cover" />
          </template>
        </el-table-column>

        <el-table-column prop="petName" label="宠物名称" width="110" align="center" />
        <el-table-column prop="petType" label="大类" width="70" align="center" />
        <el-table-column prop="petBreed" label="品种" width="120" align="center" />
        <el-table-column label="性别" width="60" align="center">
          <template #default="scope">
            {{ getGenderText(scope.row.petGender) }}
          </template>
        </el-table-column>
        <el-table-column label="年龄" width="100" align="center">
          <template #default="scope">
            {{ getAgeText(scope.row.ageYear, scope.row.ageMonth) }}
          </template>
        </el-table-column>
        <el-table-column label="疫苗状态" width="110" align="center">
          <template #default="scope">
            {{ getVaccineText(scope.row.isVaccine) }}
          </template>
        </el-table-column>
        <el-table-column label="绝育状态" width="110" align="center">
          <template #default="scope">
            {{ scope.row.isSterile === 1 ? '已绝育' : '未绝育' }}
          </template>
        </el-table-column>
        <el-table-column label="特点描述" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.petDesc || '暂无描述' }}
          </template>
        </el-table-column>
        <el-table-column prop="rescueAddress" label="救助地点" min-width="150" show-overflow-tooltip />

        <el-table-column prop="petStatus" label="状态" width="90" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row.petStatus)" size="small">
              {{ getStatusText(scope.row.petStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" icon="Edit" @click="openDialog('edit', scope.row)">编辑</el-button>
            <el-button size="small" type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrapper">
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增宠物档案' : '编辑宠物信息'" width="520px"
      destroy-on-close>
      <el-form :model="petForm" ref="petFormRef" label-width="90px" style="padding-right: 10px;">
        <el-form-item label="宠物名称" required>
          <el-input v-model="petForm.petName" placeholder="请输入宠物昵称" />
        </el-form-item>
        <el-form-item label="宠物大类" required>
          <el-radio-group v-model="petForm.petType">
            <el-radio label="猫">猫</el-radio>
            <el-radio label="狗">狗</el-radio>
            <el-radio label="其他">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="具体品种" required>
          <el-input v-model="petForm.petBreed" placeholder="请输入品种" />
        </el-form-item>
        <el-form-item label="宠物性别" required>
          <el-radio-group v-model="petForm.petSex">
            <el-radio label="公">公</el-radio>
            <el-radio label="母">母</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="宠物年龄" required>
          <div style="display: flex; gap: 10px; align-items: center;">
            <el-input-number v-model="petForm.ageYear" :min="0" :max="30" placeholder="年" style="width: 100px;" />
            <span>岁</span>
            <el-input-number v-model="petForm.ageMonth" :min="0" :max="11" placeholder="月" style="width: 100px;" />
            <span>个月</span>
          </div>
        </el-form-item>
        <el-form-item label="疫苗状态" required>
          <el-select v-model="petForm.vaccineStatus" placeholder="请选择" style="width: 100%;">
            <el-option label="已接种" value="已接种" />
            <el-option label="未接种" value="未接种" />
            <el-option label="全部接种完毕" value="全部接种完毕" />
          </el-select>
        </el-form-item>
        <el-form-item label="绝育状态" required>
          <el-select v-model="petForm.sterilizationStatus" placeholder="请选择" style="width: 100%;">
            <el-option label="已绝育" value="已绝育" />
            <el-option label="未绝育" value="未绝育" />
          </el-select>
        </el-form-item>
        <el-form-item label="救助地点">
          <el-input v-model="petForm.rescueAddress" placeholder="请输入救助地点" />
        </el-form-item>
        <el-form-item label="特点描述">
          <el-input v-model="petForm.description" type="textarea" rows="3" placeholder="特点描述..." />
        </el-form-item>
        <el-form-item label="宠物照片">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleFileChange"
          >
            <img v-if="previewUrl" :src="previewUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div style="font-size: 12px; color: #999;">支持 jpg/png，大小不超过 10MB</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitPetForm">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPetPage, addPet, updatePet, deletePet } from '@/api/pet'
import { uploadFile } from '@/api/common'

const loading = ref(false)
const petTableData = ref([])

const searchForm = reactive({ petType: '', petBreed: '', petStatus: '' })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const dialogVisible = ref(false)
const dialogType = ref('add')
const previewUrl = ref('') // 🌟 图片预览地址

const petForm = reactive({
  petId: '', petName: '', petType: '猫', petBreed: '', petSex: '公', petAge: '',
  vaccineStatus: '', sterilizationStatus: '', rescueAddress: '', description: '',
  petImages: []
})

const fetchPetList = async () => {
  loading.value = true
  try {
    const res = await getPetPage({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      petType: searchForm.petType || undefined,
      petBreed: searchForm.petBreed || undefined,
      petStatus: searchForm.petStatus != null ? searchForm.petStatus : undefined
    })

    if (res.code === 200) {
      let records = res.data.records || []

      // 🌟 核心修复：全面处理后端返回的数据格式
      petTableData.value = records.map(pet => {
        // 1. 处理宠物照片 (petImg 可能是 JSON 字符串)
        let images = []
        if (pet.petImg) {
          try {
            // 尝试解析 JSON 字符串
            const parsed = JSON.parse(pet.petImg)
            images = Array.isArray(parsed) ? parsed : [parsed]
          } catch (e) {
            // 如果不是 JSON，直接当作字符串处理
            images = [pet.petImg]
          }
        }

        // 🌟 关键修复：为每张图片拼接完整的访问路径
        const baseUrl = 'http://localhost:8080/api/uploads/'
        pet.petImages = images.map(img => {
          // 确保图片路径是完整的 URL
          return img.startsWith('http') ? img : baseUrl + img
        })

        // 调试用：打印第一条数据的图片路径
        if (records.indexOf(pet) === 0) {
          console.log('第一条宠物数据处理结果:', pet.petName, '图片路径:', pet.petImages)
        }

        // 2. 处理特点描述 (映射 petDesc)
        pet.description = pet.petDesc || ''

        // 3. 处理状态显示 (确保是数字类型)
        pet.petStatus = Number(pet.petStatus)

        // 4. 处理性别显示 (映射 petGender -> petSex 用于表单回显)
        pet.petSex = pet.petGender === 1 ? '公' : (pet.petGender === 0 ? '母' : '未知')

        // 5. 处理年龄显示
        pet.petAge = ''
        if (pet.ageYear > 0) pet.petAge += `${pet.ageYear}岁`
        if (pet.ageMonth > 0) pet.petAge += `${pet.ageMonth}个月`

        // 6. 处理疫苗和绝育状态 (用于表单回显)
        pet.vaccineStatus = pet.isVaccine === 1 ? '已接种' : '未接种'
        pet.sterilizationStatus = pet.isSterile === 1 ? '已绝育' : '未绝育'

        return pet
      })

      pagination.total = res.data.total || 0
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

onMounted(() => { fetchPetList() })

const openDialog = (type, row = null) => {
  dialogType.value = type
  dialogVisible.value = true
  if (type === 'add') {
    petForm.petId = ''; petForm.petName = ''; petForm.petType = '猫'; petForm.petBreed = ''; petForm.petSex = '公'
    petForm.petAge = ''; petForm.vaccineStatus = ''; petForm.sterilizationStatus = ''; petForm.rescueAddress = ''; petForm.description = ''
  } else if (type === 'edit' && row) {
    Object.assign(petForm, row)
  }
}

const submitPetForm = async () => {
  try {
    // 🌟 核心修复：将前端的字符串性别转换为后端需要的数字类型
    const submitData = { ...petForm }
    if (submitData.petSex === '公') {
      submitData.petGender = 1
    } else if (submitData.petSex === '母') {
      submitData.petGender = 0
    } else {
      submitData.petGender = 2 // 未知
    }

    // 🌟 关键修复：将 petImages 数组转换为 JSON 字符串存入 petImg 字段
    if (submitData.petImages && Array.isArray(submitData.petImages)) {
      submitData.petImg = JSON.stringify(submitData.petImages)
    } else {
      submitData.petImg = '[]'
    }

    // 🌟 核心修复：直接使用 ageYear 和 ageMonth，无需解析
    submitData.ageYear = submitData.ageYear || 0
    submitData.ageMonth = submitData.ageMonth || 0

    // 处理疫苗和绝育状态
    submitData.isVaccine = submitData.vaccineStatus === '已接种' || submitData.vaccineStatus === '全部接种完毕' ? 1 : 0
    submitData.isSterile = submitData.sterilizationStatus === '已绝育' ? 1 : 0

    // 🌟 核心修复：将前端的 description 字段映射到后端的 petDesc
    submitData.petDesc = submitData.description || ''

    if (dialogType.value === 'add') {
      const res = await addPet(submitData)
      if (res.code === 200) {
        ElMessage.success(`新增成功【${submitData.petName}】！`)
      } else {
        ElMessage.error(res.message || '新增失败')
        return
      }
    } else {
      // 🌟 核心修复：编辑时调用 updatePet 而不是 addPet
      const res = await updatePet(submitData)
      if (res.code === 200) {
        ElMessage.success(`编辑成功【${submitData.petName}】！`)
      } else {
        ElMessage.error(res.message || '编辑失败')
        return
      }
    }
    dialogVisible.value = false
    fetchPetList()
  } catch (error) {
    console.error('提交宠物信息失败：', error)
    ElMessage.error('提交失败，请检查后端服务')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要彻底删除宠物【${row.petName}】吗？`, '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(async () => {
    try {
      const res = await deletePet(row.petId)
      if (res.code === 200) {
        ElMessage.success(`删除【${row.petName}】成功！`)
        fetchPetList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除宠物出错：', error)
      ElMessage.error('删除失败，请检查后端服务')
    }
  }).catch(() => { })
}

const handleSearch = () => { pagination.pageNum = 1; fetchPetList(); }
const resetSearch = () => { searchForm.petType = ''; searchForm.petBreed = ''; searchForm.petStatus = ''; pagination.pageNum = 1; fetchPetList(); }
const handleSizeChange = (val) => { pagination.pageSize = val; fetchPetList(); }
const handleCurrentChange = (val) => { pagination.pageNum = val; fetchPetList(); }

// 🌟 处理文件选择与上传
const handleFileChange = async (file) => {
  const rawFile = file.raw
  if (!rawFile) return

  // 1. 本地预览
  previewUrl.value = URL.createObjectURL(rawFile)

  // 2. 调用后端接口上传
  try {
    const res = await uploadFile(rawFile)
    if (res.code === 200) {
      ElMessage.success('图片上传成功')
      // 将返回的文件名存入表单，提交时会一起发给后端
      petForm.petImages = [res.data]
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    console.error('图片上传出错：', error)
    ElMessage.error('图片上传失败')
  }
}

// 🌟 字段映射工具函数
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
  if (status === 0) return 'success';
  if (status === 1) return 'warning';
  if (status === 2) return 'info';
  if (status === 3) return 'danger';
  if (status === 4) return 'danger'; // 🌟 紧急回收中
  return 'danger'
}
const getStatusText = (status) => {
  if (status === 0) return '待领养';
  if (status === 1) return '审核中';
  if (status === 2) return '已领养';
  if (status === 3) return '医疗/隔离中';
  if (status === 4) return '🚨 紧急回收中'; // 🌟 紧急回收状态
  return '未知状态'
}
</script>

<style scoped>
/* 容器背景美化，完美融入 Layout 外壳 */
.pet-manage-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.search-wrapper {
  background-color: #fafafa;
  padding: 18px 18px 0 18px;
  border-radius: 4px;
  border: 1px solid #f0f0f0;
  margin-bottom: 15px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 🌟 图片上传组件样式 */
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 148px;
  height: 148px;
  text-align: center;
}

.avatar {
  width: 148px;
  height: 148px;
  display: block;
  object-fit: cover;
}
</style>
