import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const client = axios.create({
  baseURL: import.meta.env.VITE_APP_Address || 'http://localhost:9090',
  timeout: 20000
})

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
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
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(body)
    }
    return body
  },
  (err) => {
    const message = err?.response?.data?.message || '网络异常，请确认后端已启动'
    ElMessage.error(message)
    return Promise.reject(err)
  }
)

export const get = (url, params) => client.get(url, { params })
export const post = (url, data) => client.post(url, data)
// AI 对话等耗时接口用长超时
export const postLong = (url, data) => client.post(url, data, { timeout: 90000 })
export const put = (url, data) => client.put(url, data)
export const del = (url) => client.delete(url)

export default client
