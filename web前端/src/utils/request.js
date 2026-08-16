import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      console.error('接口错误:', res.msg)
      if (res.code === 401) {
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('username')
        sessionStorage.removeItem('role')
        alert('登录已过期，请重新登录')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || '接口请求失败'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    if (error.response) {
      const status = error.response.status
      const data = error.response.data
      if (status === 401) {
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('username')
        sessionStorage.removeItem('role')
        alert('登录已过期，请重新登录')
        window.location.href = '/login'
      } else if (status === 403) {
        alert('权限不足，无法访问')
      } else if (status === 500) {
        alert('服务器错误: ' + (data?.msg || data?.message || '内部错误'))
      } else {
        alert('请求失败(' + status + '): ' + (data?.msg || data?.message || error.message))
      }
    } else if (error.code === 'ECONNABORTED') {
      alert('请求超时，请检查后端服务是否启动')
    } else {
      alert('网络连接失败，请检查后端服务是否启动')
    }
    return Promise.reject(error)
  }
)

export default service