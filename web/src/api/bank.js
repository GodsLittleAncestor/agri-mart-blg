import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 银行端独立账号体系：使用 bank_token，与主站用户 token 互不干扰
const client = axios.create({
  baseURL: import.meta.env.VITE_APP_Address || 'http://localhost:9090',
  timeout: 20000
})

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('bank_token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

client.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && body.code !== 200) {
      ElMessage.error(body.message || '请求失败')
      if (body.code === 401) {
        localStorage.removeItem('bank_token')
        localStorage.removeItem('bank_user')
        router.push('/login?role=bank')
      }
      return Promise.reject(body)
    }
    return body
  },
  (err) => {
    ElMessage.error(err?.response?.data?.message || '网络异常，请确认后端已启动')
    return Promise.reject(err)
  }
)

export const get = (url, params) => client.get(url, { params })
export const post = (url, data) => client.post(url, data)
export default client
