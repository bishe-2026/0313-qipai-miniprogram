<template>
  <div class="page-container">
    <div class="card-box">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-select v-model="searchType" placeholder="包间类型" clearable style="width: 150px">
          <el-option label="麻将房" value="mahjong" />
          <el-option label="棋牌房" value="poker" />
          <el-option label="VIP包间" value="vip" />
        </el-select>
        <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px">
          <el-option label="空闲" value="available" />
          <el-option label="使用中" value="in_use" />
          <el-option label="维护中" value="maintenance" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增包间
        </el-button>
      </div>

      <!-- 包间表格 -->
      <el-table :data="roomList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="包间名称" width="150" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            {{ typeMap[row.type] || row.type }}
          </template>
        </el-table-column>
        <el-table-column label="小时价格" width="120">
          <template #default="{ row }">
            ¥{{ row.hourlyRate }}/小时
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :class="['status-tag', row.status]">
              {{ statusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-dropdown @command="cmd => handleStatusChange(row, cmd)">
              <el-button type="warning" link>状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="available">设为空闲</el-dropdown-item>
                  <el-dropdown-item command="maintenance">设为维护</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="fetchRoomList"
        @current-change="fetchRoomList"
      />
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑包间' : '新增包间'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="包间名称" prop="name">
          <el-input v-model="form.name" placeholder="如：包间A01" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="麻将房" value="mahjong" />
            <el-option label="棋牌房" value="poker" />
            <el-option label="VIP包间" value="vip" />
          </el-select>
        </el-form-item>
        <el-form-item label="小时价格" prop="hourlyRate">
          <el-input-number v-model="form.hourlyRate" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="20" style="width: 100%" />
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
import { getRoomList, createRoom, updateRoom, deleteRoom, updateRoomStatus } from '@/api/room'

const typeMap = { mahjong: '麻将房', poker: '棋牌房', vip: 'VIP包间' }
const statusMap = { available: '空闲', in_use: '使用中', maintenance: '维护中' }

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchType = ref('')
const searchStatus = ref('')
const roomList = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  name: '',
  type: 'mahjong',
  hourlyRate: 30,
  capacity: 4,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入包间名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  hourlyRate: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const formRef = ref()

onMounted(() => {
  fetchRoomList()
})

async function fetchRoomList() {
  loading.value = true
  try {
    const res = await getRoomList({
      page: pagination.page,
      size: pagination.size,
      type: searchType.value,
      status: searchStatus.value
    })
    roomList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.page = 1
  fetchRoomList()
}

function handleAdd() {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.type = 'mahjong'
  form.hourlyRate = 30
  form.capacity = 4
  form.description = ''
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.hourlyRate = row.hourlyRate
  form.capacity = row.capacity
  form.description = row.description
  dialogVisible.value = true
}

async function handleStatusChange(row, status) {
  try {
    await updateRoomStatus(row.id, status)
    ElMessage.success('状态更新成功')
    fetchRoomList()
  } catch (error) {
    console.error(error)
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该包间吗？', '提示', { type: 'warning' })
  try {
    await deleteRoom(row.id)
    ElMessage.success('删除成功')
    fetchRoomList()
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
      type: form.type,
      hourlyRate: form.hourlyRate,
      capacity: form.capacity,
      description: form.description
    }
    if (isEdit.value) {
      await updateRoom(form.id, data)
      ElMessage.success('更新成功')
    } else {
      await createRoom(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchRoomList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
