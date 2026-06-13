<template>
  <div class="page-container">
    <div class="page-header">
      <h2>产品管理</h2>
      <div>
        <el-select v-model="queryType" placeholder="产品类型" clearable style="width: 150px; margin-right: 10px;" @change="loadData">
          <el-option label="成品" value="PRODUCT" />
          <el-option label="原料" value="MATERIAL" />
        </el-select>
        <el-button type="primary" @click="handleAdd">新增产品</el-button>
        <el-button type="success" @click="handleExport">导出Excel</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="name" label="产品名称" min-width="150" />
      <el-table-column prop="spec" label="规格型号" min-width="150" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 'PRODUCT' ? 'primary' : 'warning'">
            {{ row.type === 'PRODUCT' ? '成品' : '原料' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单位" width="80" />
      <el-table-column prop="salePrice" label="销售单价" width="120" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑产品' : '新增产品'" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品名称" required>
          <el-input v-model="form.name" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="form.spec" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="产品类型" required>
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="成品" value="PRODUCT" />
            <el-option label="原料" value="MATERIAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="单位" required>
          <el-select v-model="form.unit" placeholder="请选择单位" style="width: 100%">
            <el-option label="个" value="个" />
            <el-option label="公斤" value="公斤" />
            <el-option label="件" value="件" />
            <el-option label="米" value="米" />
          </el-select>
        </el-form-item>
        <el-form-item label="销售单价" required>
          <el-input-number v-model="form.salePrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProductList, saveProduct, deleteProduct, exportProduct } from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const queryType = ref('')
const tableData = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, name: '', spec: '', type: 'PRODUCT', unit: '个', salePrice: 0 })

const loadData = async () => {
  const res = await getProductList(queryType.value)
  tableData.value = res.data
}

const handleAdd = () => {
  form.value = { id: null, name: '', spec: '', type: 'PRODUCT', unit: '个', salePrice: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.name) return ElMessage.warning('请输入产品名称')
  await saveProduct(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该产品吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleExport = () => {
  window.open(exportProduct(queryType.value), '_blank')
}

onMounted(loadData)
</script>
