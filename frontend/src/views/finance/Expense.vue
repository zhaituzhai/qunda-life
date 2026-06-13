<template>
  <div class="page-container">
    <div class="page-header">
      <h2>日常支出</h2>
      <div>
        <el-button type="primary" @click="handleAdd">新增支出</el-button>
        <el-button type="success" @click="handleExport">导出Excel</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="category" label="支出类别" width="150" />
      <el-table-column prop="amount" label="金额" width="120" />
      <el-table-column prop="remark" label="备注" min-width="250" />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑支出' : '新增支出'" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="支出类别" required>
          <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%" filterable allow-create>
            <el-option label="电费" value="电费" />
            <el-option label="水费" value="水费" />
            <el-option label="工资" value="工资" />
            <el-option label="房租" value="房租" />
            <el-option label="运费" value="运费" />
            <el-option label="维修费" value="维修费" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" required>
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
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
import { getDailyExpenseList, saveDailyExpense, deleteDailyExpense, exportDailyExpense } from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, category: '', amount: 0, remark: '' })

const loadData = async () => {
  const res = await getDailyExpenseList()
  tableData.value = res.data
}

const handleAdd = () => {
  form.value = { id: null, category: '', amount: 0, remark: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.category) return ElMessage.warning('请选择支出类别')
  if (!form.value.amount || form.value.amount <= 0) return ElMessage.warning('请输入金额')
  await saveDailyExpense(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该支出记录吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteDailyExpense(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleExport = () => {
  window.open(exportDailyExpense(), '_blank')
}

onMounted(loadData)
</script>
