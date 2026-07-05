import axios from 'axios'
import config from '../config'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: config.baseURL,
  timeout: 15000,
  withCredentials: true
})

service.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const message = error.response?.data?.message || error.message || '请求失败'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
)

export default service
