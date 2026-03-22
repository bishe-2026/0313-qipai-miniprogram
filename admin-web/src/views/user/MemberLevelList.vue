<template>
  <div class="page-container">
    <div class="card-box">
      <!-- 操作栏 -->
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增等级
        </el-button>
      </div>

      <!-- 等级表格 -->
      <el-table :data="levelList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="等级名称" width="150" />
        <el-table-column label="折扣" width="120">
          <template #default="{ row }">
            {{ (row.discount * 100).toFixed(0) }}%
          </template>
        </el-table-column>
        <el-table-column prop="minPoints" label="所需积分" width="120" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑会员等级' : '新增会员等级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="等级名称" prop="name">
          <el-input v-model="form.name" placeholder="如：银卡会员" />
        </el-form-item>
        <el-form-item label="折扣比例" prop="discount">
          <el-slider v-model="form.discountPercent" :min="50" :max="100" :format-tooltip="val => val + '%'" />
          <span class="discount-tip">当前折扣：{{ form.discountPercent }}%</span>
        </el-form-item>
        <el-form-item label="所需积分" prop="minPoints">
          <el-input-number v-model="form.minPoints" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMemberLevels, createMemberLevel, updateMemberLevel, deleteMemberLevel } from '@/api/user'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const levelList = ref([])

const form = reactive({
  id: null,
  name: '',
  discountPercent: 100,
  minPoints: 0,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入等级名称', trigger: 'blur' }]
}

const formRef = ref()

onMounted(() => {
  fetchLevelList()
})

async function fetchLevelList() {
  loading.value = true
  try {
    const res = await getMemberLevels()
    levelList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.discountPercent = 100
  form.minPoints = 0
  form.description = ''
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.discountPercent = Math.round(row.discount * 100)
  form.minPoints = row.minPoints
  form.description = row.description
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该会员等级吗？', '提示', { type: 'warning' })
  try {
    await deleteMemberLevel(row.id)
    ElMessage.success('删除成功')
    fetchLevelList()
  } catch (error) {
    console.error(error)
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    const data = {
      name: form.name,
      discount: form.discountPercent / 100,
      minPoints: form.minPoints,
      description: form.description
    }
    if (isEdit.value) {
      await updateMemberLevel(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createMemberLevel(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchLevelList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.toolbar {
  margin-bottom: 20px;
}

.discount-tip {
  margin-left: 12px;
  color: #409eff;
  font-size: 14px;
}
</style>
