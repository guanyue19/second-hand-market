import request from './request'

export const getCaptcha = () => request.get('/auth/captcha')
export const register = (data) => request.post('/auth/register', data)
export const login = (data) => request.post('/auth/login', data)

export const getProducts = (params) => request.get('/products', { params })
export const getProduct = (id) => request.get(`/products/${id}`)
export const publishProduct = (data) => request.post('/products', data)
export const offProduct = (id) => request.put(`/products/${id}/off`)
export const getShopProducts = (merchantId) => request.get(`/shops/${merchantId}/products`)
export const getMyProducts = () => request.get('/merchant/products')

export const addCart = (data) => request.post('/cart', data)
export const getCart = () => request.get('/cart')
export const removeCart = (id) => request.delete(`/cart/${id}`)

export const createOrder = (data) => request.post('/orders', data)
export const confirmOrder = (id) => request.post(`/orders/${id}/confirm`)
export const refundOrder = (id, data) => request.post(`/orders/${id}/refund`, data)
export const auditRefund = (id, approved) => request.post(`/orders/${id}/refund-audit`, null, { params: { approved } })
export const reviewOrder = (id, data) => request.post(`/orders/${id}/review`, data)
export const reviewMerchant = (id, data) => request.post(`/merchants/${id}/review`, data)
export const getMyOrders = () => request.get('/orders/my')

export const getWallet = () => request.get('/wallet')
export const getPoints = () => request.get('/points')

export const adminUsers = (params) => request.get('/admin/users', { params })
export const adminAuditUser = (id, approved) => request.put(`/admin/users/${id}/audit`, { approved })
export const adminRecharge = (id, amount) => request.put(`/admin/users/${id}/recharge`, { amount })
export const adminSetLevel = (id, level) => request.put(`/admin/users/${id}/level`, { level })
export const adminProducts = (params) => request.get('/admin/products', { params })
export const adminAuditProduct = (id, approved) => request.put(`/admin/products/${id}/audit`, { approved })
