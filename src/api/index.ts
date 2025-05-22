import axios from 'axios';
import { ElMessage } from 'element-plus';
import { da } from 'element-plus/es/locales.mjs'; // 注意：这个导入当前在文件中未使用

const request = axios.create({
  // 将 baseURL 修改为代理将要匹配的路径前缀
  // 由于 vite.config.ts 中配置了 '/cont' 的代理
  // 所以这里的 baseURL 也应该是 '/cont'
  baseURL: '/cont', // 确保这个路径与 vite.config.ts 中 proxy 的 key 一致
  timeout: 5000,
});

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 可以在这里添加 token 等认证信息
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['token'] = `${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data ?? response
    // 根据后端返回的状态码判断请求是否成功
    if (response.status != 200) {
      ElMessage.error(response.msg || '请求失败')
      return Promise.reject(new Error(response.msg || '请求失败'))
    }
    return res.data
  },
  error => {
    ElMessage.error(error.response.data.msg || '未知错误')
    return Promise.reject(error)
  }
)

// 从新的模块中导出 loginApi
export { loginApi } from './modules/login';
export * from './modules/employees';

export default request;