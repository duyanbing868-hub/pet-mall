import request from '@/utils/request'

export const getAdminOverview = () => request.get('/api/admin/overview')
export const getAnalytics = (params) => request.get('/api/admin/analytics', { params })
export const getRecommendStrategies = (params) => request.get('/api/admin/recommend/strategies', { params })
export const reviewApplication = (data) => request.post('/api/admin/applications/review', data)
export const updateAccountStatus = (data) => request.post('/api/admin/accounts/status', data)
export const returnProduct = (data) => request.post('/api/admin/products/return', data)
export const getAiConfig = () => request.get('/api/admin/ai')
export const saveAiConfig = (data) => request.post('/api/admin/ai/config', data)
export const testAiConfig = () => request.post('/api/admin/ai/test', {})
export const saveKnowledge = (data) => request.post('/api/admin/ai/knowledge/save', data)
export const deleteKnowledge = (data) => request.post('/api/admin/ai/knowledge/delete', data)
