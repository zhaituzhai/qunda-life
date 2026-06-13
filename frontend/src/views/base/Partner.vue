<template>
  <div class="page-container">
    <div class="page-header">
      <h2>客商管理</h2>
      <div>
        <el-select v-model="queryType" placeholder="客商类型" clearable style="width: 150px; margin-right: 10px;" @change="loadData">
          <el-option label="客户" value="CUSTOMER" />
          <el-option label="供应商" value="SUPPLIER" />
        </el-select>
        <el-button type="primary" @click="handleAdd">新增客商</el-button>
        <el-button type="success" @click="handleExport">导出Excel</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 'CUSTOMER' ? 'primary' : 'success'">
            {{ row.type === 'CUSTOMER' ? '客户' : '供应商' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="contact" label="联系人" width="120" />
      <el-table-column prop="phone" label="电话" width="150" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑客商' : '新增客商'" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="客户" value="CUSTOMER" />
            <el-option label="供应商" value="SUPPLIER" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入电话" />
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
import { getPartnerList, savePartner, deletePartner, exportPartner } from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const queryType = ref('')
const tableData = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, name: '', type: 'CUSTOMER', contact: '', phone: '' })

const loadData = async () => {
  const res = await getPartnerList(queryType.value)
  tableData.value = res.data
}

const handleAdd = () => {
  form.value = { id: null, name: '', type: 'CUSTOMER', contact: '', phone: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.name) return ElMessage.warning('请输入名称')
  await savePartner(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该客商吗？', '提示', { type: 'warning' }).then(async () => {
    await deletePartner(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleExport = () => {
  window.open(exportPartner(queryType.value), '_blank')
}

onMounted(loadData)
</script>
