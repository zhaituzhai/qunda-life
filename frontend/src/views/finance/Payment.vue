<template>
  <div class="page-container">
    <div class="page-header">
      <h2>收付款记录</h2>
      <div>
        <el-select v-model="queryType" placeholder="类型筛选" clearable style="width: 150px; margin-right: 10px;" @change="loadData">
          <el-option label="收款" value="RECEIVE" />
          <el-option label="付款" value="PAY" />
        </el-select>
        <el-button type="success" @click="handleExport">导出Excel</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 'RECEIVE' ? 'primary' : 'warning'">
            {{ row.type === 'RECEIVE' ? '收款' : '付款' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="partnerName" label="客商" min-width="150" />
      <el-table-column prop="amount" label="金额" width="120" />
      <el-table-column prop="orderType" label="关联单据类型" width="120">
        <template #default="{ row }">
          {{ row.orderType === 'SALE' ? '销售单' : '采购单' }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="200" />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPaymentList, deletePayment, exportPayment } from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const queryType = ref('')
const tableData = ref([])

const loadData = async () => {
  const res = await getPaymentList(queryType.value)
  tableData.value = res.data
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' }).then(async () => {
    await deletePayment(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleExport = () => {
  window.open(exportPayment(queryType.value), '_blank')
}

onMounted(loadData)
</script>
