<template>
  <div class="page-container">
    <div class="card-box">
      <div class="search-bar">
        <el-input v-model="searchKeyword" placeholder="搜索商品名称/分类" clearable style="width: 220px" />
        <el-select v-model="searchStatus" placeholder="商品状态" clearable style="width: 140px">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-input v-model="searchCategory" placeholder="分类" clearable style="width: 160px" />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="success" @click="handleCreate">新增商品</el-button>
      </div>

      <el-table :data="productList" v-loading="loading" stripe>
        <el-table-column prop="name" label="商品名称" min-width="140" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column label="售价" width="120">
          <template #default="{ row }">
            ¥{{ row.price || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleStock(row)">调库存</el-button>
            <el-button type="info" link @click="handleLogs(row)">库存流水</el-button>
            <el-button
              :type="row.status === 1 ? 'danger' : 'success'"
              link
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="fetchProductList"
        @current-change="fetchProductList"
      />
    </div>

    <el-dialog v-model="formVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="商品分类">
          <el-input v-model="form.category" maxlength="50" />
        </el-form-item>
        <el-form-item label="售价">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="图片">
          <el-input v-model="form.image" placeholder="图片地址（选填）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="stockVisible" title="调整库存" width="420px">
      <el-form :model="stockForm" label-width="90px">
        <el-form-item label="商品名称">
          <el-input :value="currentProduct?.name" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="currentProduct?.stock ?? 0" disabled />
        </el-form-item>
        <el-form-item label="调整数量">
          <el-input-number v-model="stockForm.changeQuantity" :precision="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="stockForm.remark" type="textarea" :rows="3" maxlength="255" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitStock">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="logsVisible" title="库存流水" width="720px">
      <div class="logs-header">
        <span>商品：{{ currentProduct?.name || '-' }}</span>
      </div>
      <el-table :data="stockLogs" v-loading="logsLoading" stripe max-height="420">
        <el-table-column prop="changeType" label="变动类型" width="140" />
        <el-table-column prop="changeQuantity" label="变动数量" width="120" />
        <el-table-column prop="beforeStock" label="变动前" width="100" />
        <el-table-column prop="afterStock" label="变动后" width="100" />
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="时间" width="180" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getProductList,
  createProduct,
  updateProduct,
  updateProductStatus,
  adjustProductStock,
  getProductStockLogs
} from '@/api/product'

const loading = ref(false)
const submitLoading = ref(false)
const logsLoading = ref(false)
const formVisible = ref(false)
const stockVisible = ref(false)
const logsVisible = ref(false)
const isEdit = ref(false)
const productList = ref([])
const stockLogs = ref([])
const currentProduct = ref(null)

const searchKeyword = ref('')
const searchStatus = ref('')
const searchCategory = ref('')

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: '',
  name: '',
  category: '',
  price: 0,
  stock: 0,
  status: 1,
  image: '',
  description: ''
})

const stockForm = reactive({
  changeQuantity: 0,
  remark: ''
})

onMounted(() => {
  fetchProductList()
})

async function fetchProductList() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (searchStatus.value !== '' && searchStatus.value !== null && searchStatus.value !== undefined) {
      params.status = searchStatus.value
    }
    if (searchCategory.value) params.category = searchCategory.value
    const res = await getProductList(params)
    productList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.id = ''
  form.name = ''
  form.category = ''
  form.price = 0
  form.stock = 0
  form.status = 1
  form.image = ''
  form.description = ''
}

function handleSearch() {
  pagination.page = 1
  fetchProductList()
}

function handleReset() {
  searchKeyword.value = ''
  searchStatus.value = ''
  searchCategory.value = ''
  handleSearch()
}

function handleCreate() {
  isEdit.value = false
  resetForm()
  formVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.category = row.category
  form.price = Number(row.price || 0)
  form.stock = Number(row.stock || 0)
  form.status = row.status ?? 1
  form.image = row.image || ''
  form.description = row.description || ''
  formVisible.value = true
}

async function handleSubmitForm() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入商品名称')
    return
  }
  submitLoading.value = true
  try {
    const payload = {
      name: form.name,
      category: form.category,
      price: Number(form.price || 0),
      stock: Number(form.stock || 0),
      status: form.status,
      image: form.image,
      description: form.description
    }
    if (isEdit.value) {
      await updateProduct(form.id, payload)
      ElMessage.success('商品更新成功')
    } else {
      await createProduct(payload)
      ElMessage.success('商品创建成功')
    }
    formVisible.value = false
    fetchProductList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

function handleStock(row) {
  currentProduct.value = row
  stockForm.changeQuantity = 0
  stockForm.remark = ''
  stockVisible.value = true
}

async function handleSubmitStock() {
  if (!stockForm.changeQuantity) {
    ElMessage.warning('请输入调整数量')
    return
  }
  submitLoading.value = true
  try {
    await adjustProductStock(currentProduct.value.id, {
      changeQuantity: Number(stockForm.changeQuantity),
      remark: stockForm.remark
    })
    ElMessage.success('库存调整成功')
    stockVisible.value = false
    fetchProductList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

async function handleToggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确定要${nextStatus === 1 ? '上架' : '下架'}该商品吗？`, '提示', { type: 'warning' })
  try {
    await updateProductStatus(row.id, nextStatus)
    ElMessage.success('商品状态更新成功')
    fetchProductList()
  } catch (error) {
    console.error(error)
  }
}

async function handleLogs(row) {
  currentProduct.value = row
  logsVisible.value = true
  logsLoading.value = true
  try {
    const res = await getProductStockLogs(row.id)
    stockLogs.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    logsLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.logs-header {
  margin-bottom: 16px;
  color: #666;
}
</style>
