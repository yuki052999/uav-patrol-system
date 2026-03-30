import axios from 'axios'
import { ElMessage } from 'element-plus'

// 🌟 消除硬编码：统一配置基础路径
const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 8000
})

// 🌟 请求拦截器：每次发请求自动带上登录 Token
request.interceptors.request.use(config => {
    const token = localStorage.getItem('uav_token')
    if (token) {
        config.headers['Authorization'] = token
    }
    return config
}, error => Promise.reject(error))

// 🌟 响应拦截器：结合后端的全局异常，优雅报错
request.interceptors.response.use(res => {
    if (res.data.code === 500) {
        ElMessage.error(res.data.message || '系统内部异常')
        return Promise.reject(new Error(res.data.message))
    }
    return res // 直接返回通过的数据
}, error => {
    ElMessage.error('网络连接失败，请检查后端服务是否启动')
    return Promise.reject(error)
})

export default request