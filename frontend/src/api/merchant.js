import request from '@/utils/request'

export const getMerchantDashboard = () => request.get('/api/merchant/dashboard')
export const saveMerchantProduct = (data) => request.post('/api/merchant/products', data)
export const uploadMerchantProductImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/merchant/products/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
export const updateProductStatus = (data) => request.post('/api/merchant/products/status', data)
export const shipOrder = (data) => request.post('/api/merchant/orders/ship', data)
