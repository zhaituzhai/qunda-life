<template>
  <div class="page-container">
    <div class="page-header">
      <h2>库存盘点</h2>
      <el-button type="success" @click="handleExport">导出Excel</el-button>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="productName" label="产品/原料名称" min-width="180" />
      <el-table-column prop="productSpec" label="规格型号" min-width="150" />
      <el-table-column prop="productType" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.productType === 'PRODUCT' ? 'primary' : 'warning'">
            {{ row.productType === 'PRODUCT' ? '成品' : '原料' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="库存数量" width="120">
        <template #default="{ row }">
          <span :style="{ color: row.quantity < 0 ? 'red' : '', fontWeight: 'bold' }">{{ row.quantity }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="productUnit" label="单位" width="80" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getInventoryList, exportInventory } from '../../utils/api'

const tableData = ref([])

const loadData = async () => {
  const res = await getInventoryList()
  tableData.value = res.data
}

const handleExport = () => {
  window.open(exportInventory(), '_blank')
}

onMounted(loadData)
</script>
