<template>
  <div class="page-container">
    <div class="page-header">
      <h2>利润看板</h2>
    </div>

    <el-row :gutter="20" style="margin-bottom: 30px;">
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 18px; color: #909399; margin-bottom: 10px;">销售总收入</div>
          <div style="font-size: 36px; font-weight: bold; color: #409eff;">{{ profit.totalSale || '0.00' }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 18px; color: #909399; margin-bottom: 10px;">采购总支出</div>
          <div style="font-size: 36px; font-weight: bold; color: #e6a23c;">{{ profit.totalPurchase || '0.00' }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 18px; color: #909399; margin-bottom: 10px;">日常支出</div>
          <div style="font-size: 36px; font-weight: bold; color: #f56c6c;">{{ profit.totalExpense || '0.00' }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" style="text-align: center;">
          <div style="font-size: 18px; color: #909399; margin-bottom: 10px;">当期利润</div>
          <div style="font-size: 36px; font-weight: bold;" :style="{ color: profitColor }">{{ profit.profit || '0.00' }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-size: 18px; font-weight: bold;">应收款项（未结清）</span>
          </template>
          <el-table :data="receivables" border stripe style="width: 100%" max-height="400">
            <el-table-column prop="partnerName" label="客户" min-width="120" />
            <el-table-column prop="orderNo" label="单号" width="180" />
            <el-table-column prop="unpaidAmount" label="未收金额" width="120">
              <template #default="{ row }">
                <span style="color: red; font-weight: bold;">{{ row.unpaidAmount }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="receivables.length === 0" style="text-align: center; color: #909399; padding: 20px;">暂无应收款项</div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-size: 18px; font-weight: bold;">应付款项（未结清）</span>
          </template>
          <el-table :data="payables" border stripe style="width: 100%" max-height="400">
            <el-table-column prop="partnerName" label="供应商" min-width="120" />
            <el-table-column prop="orderNo" label="单号" width="180" />
            <el-table-column prop="unpaidAmount" label="未付金额" width="120">
              <template #default="{ row }">
                <span style="color: red; font-weight: bold;">{{ row.unpaidAmount }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="payables.length === 0" style="text-align: center; color: #909399; padding: 20px;">暂无应付款项</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getProfit, getReceivable, getPayable } from '../../utils/api'

const profit = ref({})
const receivables = ref([])
const payables = ref([])

const profitColor = computed(() => {
  const v = Number(profit.value.profit || 0)
  return v >= 0 ? '#67c23a' : '#f56c6c'
})

const loadData = async () => {
  const [pRes, rRes, payRes] = await Promise.all([getProfit(), getReceivable(), getPayable()])
  profit.value = pRes.data
  receivables.value = rRes.data
  payables.value = payRes.data
}

onMounted(loadData)
</script>
