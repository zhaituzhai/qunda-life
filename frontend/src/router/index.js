import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/finance/profit',
    children: [
      { path: 'base/product', component: () => import('../views/base/Product.vue'), meta: { title: '产品管理' } },
      { path: 'base/partner', component: () => import('../views/base/Partner.vue'), meta: { title: '客商管理' } },
      { path: 'trade/sale', component: () => import('../views/trade/Sale.vue'), meta: { title: '销售开单' } },
      { path: 'trade/purchase', component: () => import('../views/trade/Purchase.vue'), meta: { title: '采购入库' } },
      { path: 'trade/inventory', component: () => import('../views/trade/Inventory.vue'), meta: { title: '库存盘点' } },
      { path: 'finance/receivable', component: () => import('../views/finance/Receivable.vue'), meta: { title: '应收管理' } },
      { path: 'finance/payable', component: () => import('../views/finance/Payable.vue'), meta: { title: '应付管理' } },
      { path: 'finance/payment', component: () => import('../views/finance/Payment.vue'), meta: { title: '收付款记录' } },
      { path: 'finance/expense', component: () => import('../views/finance/Expense.vue'), meta: { title: '日常支出' } },
      { path: 'finance/profit', component: () => import('../views/finance/Profit.vue'), meta: { title: '利润看板' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
