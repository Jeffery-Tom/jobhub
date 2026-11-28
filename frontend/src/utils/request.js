import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

/** Axios 封装：自动带 token，统一解包 Result{code,msg,data} */
const request = axios.create({ timeout: 30000 })

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  (resp) => {
    const r = resp.data
    if (r && r.code !== undefined) {
      if (r.code === '200') return r.data
      // silent：兜底类请求（如报告幂等回传）失败时不弹提示、不踢登录
      if (!resp.config?.silent) {
        if (r.code === '401') {
          localStorage.removeItem('token')
          router.push('/login')
        }
        ElMessage.error(r.msg || '请求失败')
      }
      return Promise.reject(new Error(r.msg || '请求失败'))
    }
    return r
  },
  (err) => {
    if (!err.config?.silent) {
      const r = err.response?.data
      if (r?.code === '401') {
        localStorage.removeItem('token')
        router.push('/login')
      }
      ElMessage.error(r?.msg || '网络错误，请稍后重试')
    }
    return Promise.reject(err)
  }
)

export default request
