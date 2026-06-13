<template>
  <div class="page-container">
    <div class="page-header">
      <h2>采购入库</h2>
      <div>
        <el-button type="primary" @click="handleAdd">新建采购单</el-button>
        <el-button type="success" @click="handleExport">导出Excel</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe style="width: 100%">
      <el-table-column prop="orderNo" label="单号" width="200" />
      <el-table-column prop="partnerName" label="供应商" min-width="150" />
      <el-table-column prop="totalAmount" label="总金额" width="120" />
      <el-table-column prop="paidAmount" label="已付金额" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleView(row)">查看</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="viewMode ? '采购单详情' : '新建采购单'" width="800px" :close-on-click-modal="false">
      <el-form :model="form" label-width="100px">
        <el-form-item label="供应商" required>
          <el-select v-model="form.partnerId" placeholder="请选择供应商" :disabled="viewMode" style="width: 100%">
            <el-option v-for="p in suppliers" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" :disabled="viewMode" type="textarea" :rows="2" />
        </el-form-item>
        <el-divider>采购明细</el-divider>
        <el-table :data="form.items" border style="width: 100%" v-if="viewMode">
          <el-table-column prop="productName" label="产品/原料" />
          <el-table-column prop="productSpec" label="规格" />
          <el-table-column prop="quantity" label="数量" width="100" />
          <el-table-column prop="unitPrice" label="单价" width="100" />
          <el-table-column prop="amount" label="金额" width="120" />
        </el-table>
        <div v-else>
          <div v-for="(item, idx) in form.items" :key="idx" style="display: flex; gap: 10px; margin-bottom: 10px; align-items: center;">
            <el-select v-model="item.productId" placeholder="选择产品/原料" style="flex: 2" @change="onProductChange(item)">
              <el-option v-for="p in allProducts" :key="p.id" :label="p.name + (p.spec ? '(' + p.spec + ')' : '')" :value="p.id" />
            </el-select>
            <el-input-number v-model="item.quantity" :min="0" :precision="2" placeholder="数量" style="flex: 1" @change="calcItemAmount(item)" />
            <el-input-number v-model="item.unitPrice" :min="0" :precision="2" placeholder="单价" style="flex: 1" @change="calcItemAmount(item)" />
            <span style="width: 100px; text-align: right; font-weight: bold;">{{ item.amount ? item.amount.toFixed(2) : '0.00' }}</span>
            <el-button type="danger" link @click="form.items.splice(idx, 1)" :disabled="form.items.length <= 1">删除</el-button>
          </div>
          <el-button type="primary" link @click="addItem">+ 添加一行</el-button>
          <div style="text-align: right; font-size: 20px; font-weight: bold; margin-top: 10px;">
            合计金额：{{ totalAmount }}
          </div>
        </div>
      </el-form>
      <template #footer v-if="!viewMode">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存单据</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getPurchaseOrderList, savePurchaseOrder, deletePurchaseOrder, exportPurchaseOrder, getPartnerList, getProductList } from '../../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const viewMode = ref(false)
const suppliers = ref([])
const allProducts = ref([])
const form = ref({ partnerId: null, remark: '', items: [] })

const statusTagType = (s) => ({ UNPAID: 'danger', PARTIAL: 'warning', PAID: 'success' }[s] || 'info')
const statusText = (s) => ({ UNPAID: '未付款', PARTIAL: '部分付款', PAID: '已付款' }[s] || s)

const totalAmount = computed(() => {
  return form.value.items.reduce((sum, i) => sum + (i.amount || 0), 0).toFixed(2)
})

const loadData = async () => {
  const res = await getPurchaseOrderList()
  tableData.value = res.data
}

const loadOptions = async () => {
  const [sRes, pRes] = await Promise.all([getPartnerList('SUPPLIER'), getProductList()])
  suppliers.value = sRes.data
  allProducts.value = pRes.data
}

const addItem = () => {
  form.value.items.push({ productId: null, quantity: 1, unitPrice: 0, amount: 0 })
}

const onProductChange = (item) => {
  const p = allProducts.value.find(x => x.id === item.productId)
  if (p) item.unitPrice = p.salePrice
  calcItemAmount(item)
}

const calcItemAmount = (item) => {
  item.amount = (item.quantity || 0) * (item.unitPrice || 0)
}

const handleAdd = async () => {
  viewMode.value = false
  form.value = { partnerId: null, remark: '', items: [] }
  addItem()
  await loadOptions()
  dialogVisible.value = true
}

const handleView = async (row) => {
  viewMode.value = true
  form.value = { partnerId: row.partnerId, remark: row.remark, items: row.items || [] }
  await loadOptions()
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.partnerId) return ElMessage.warning('请选择供应商')
  const validItems = form.value.items.filter(i => i.productId)
  if (validItems.length === 0) return ElMessage.warning('请添加采购明细')
  await savePurchaseOrder({ partnerId: form.value.partnerId, remark: form.value.remark, items: validItems })
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该采购单吗？', '提示', { type: 'warning' }).then(async () => {
    await deletePurchaseOrder(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

const handleExport = () => {
  window.open(exportPurchaseOrder(), '_blank')
}

onMounted(loadData)
</script>
