import request from '../utils/request'

export const getProductList = (type) => request.get('/product/list', { params: { type } })
export const getProductPage = (params) => request.get('/product/page', { params })
export const saveProduct = (data) => request.post('/product/save', data)
export const deleteProduct = (id) => request.delete(`/product/${id}`)
export const exportProduct = (type) => `/api/product/export?type=${type || ''}`

export const getPartnerList = (type) => request.get('/partner/list', { params: { type } })
export const getPartnerPage = (params) => request.get('/partner/page', { params })
export const savePartner = (data) => request.post('/partner/save', data)
export const deletePartner = (id) => request.delete(`/partner/${id}`)
export const exportPartner = (type) => `/api/partner/export?type=${type || ''}`

export const getSaleOrderList = () => request.get('/sale-order/list')
export const saveSaleOrder = (data) => request.post('/sale-order/save', data)
export const deleteSaleOrder = (id) => request.delete(`/sale-order/${id}`)
export const exportSaleOrder = () => '/api/sale-order/export'

export const getPurchaseOrderList = () => request.get('/purchase-order/list')
export const savePurchaseOrder = (data) => request.post('/purchase-order/save', data)
export const deletePurchaseOrder = (id) => request.delete(`/purchase-order/${id}`)
export const exportPurchaseOrder = () => '/api/purchase-order/export'

export const getPaymentList = (type) => request.get('/payment/list', { params: { type } })
export const savePayment = (data) => request.post('/payment/save', data)
export const deletePayment = (id) => request.delete(`/payment/${id}`)
export const exportPayment = (type) => `/api/payment/export?type=${type || ''}`

export const getDailyExpenseList = () => request.get('/daily-expense/list')
export const getDailyExpensePage = (params) => request.get('/daily-expense/page', { params })
export const saveDailyExpense = (data) => request.post('/daily-expense/save', data)
export const deleteDailyExpense = (id) => request.delete(`/daily-expense/${id}`)
export const exportDailyExpense = () => '/api/daily-expense/export'

export const getInventoryList = () => request.get('/inventory/list')
export const exportInventory = () => '/api/inventory/export'

export const getProfit = () => request.get('/finance/profit')
export const getReceivable = () => request.get('/finance/receivable')
export const getPayable = () => request.get('/finance/payable')

export const shutdownSystem = () => request.get('/shutdown')
