<template>
  <div class="page-container">
    <div class="page-header">
      <h2>应收管理</h2>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="orderNo" label="销售单号" width="200" />
      <el-table-column prop="partnerName" label="客户" min-width="150" />
      <el-table-column prop="totalAmount" label="总金额" width="120" />
      <el-table-column prop="paidAmount" label="已收金额" width="120" />
      <el-table-column prop="unpaidAmount" label="未收金额" width="120">
        <template #default="{ row }">
          <span style="color: red; font-weight: bold;">{{ row.unpaidAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleReceive(row)" :disabled="row.status === 'PAID'">收款</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="收款登记" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="客户">
          <el-input :model-value="currentRow.partnerName" disabled />
        </el-form-item>
        <el-form-item label="未收金额">
          <el-input :model-value="currentRow.unpaidAmount" disabled />
        </el-form-item>
        <el-form-item label="收款金额" required>
          <el-input-number v-model="form.amount" :min="0" :max="Number(currentRow.unpaidAmount)" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确认收款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getReceivable, savePayment } from '../../utils/api'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const currentRow = ref({})
const form = ref({ amount: 0, remark: '' })

const statusTagType = (s) => ({ UNPAID: 'danger', PARTIAL: 'warning', PAID: 'success' }[s] || 'info')
const statusText = (s) => ({ UNPAID: '未收款', PARTIAL: '部分收款', PAID: '已收款' }[s] || s)

const loadData = async () => {
  const res = await getReceivable()
  tableData.value = res.data
}

const handleReceive = (row) => {
  currentRow.value = row
  form.value = { amount: Number(row.unpaidAmount), remark: '' }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.amount || form.value.amount <= 0) return ElMessage.warning('请输入收款金额')
  await savePayment({
    type: 'RECEIVE',
    orderType: 'SALE',
    orderId: currentRow.value.id,
    partnerId: currentRow.value.partnerId,
    amount: form.value.amount,
    remark: form.value.remark,
  })
  ElMessage.success('收款登记成功')
  dialogVisible.value = false
  loadData()
}

onMounted(loadData)
</script>
