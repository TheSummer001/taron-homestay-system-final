import axios from 'axios';

// 1. 创建 axios 实例
const service = axios.create({
    // 基础路径，匹配 vite.config.js 中的代理
    baseURL: '/api/v1',
    timeout: 10000 // 请求超时时间
});

// 2. 请求拦截器：每次请求自动携带 Token
service.interceptors.request.use(
    config => {
        // 从 localStorage 获取 token
        const token = localStorage.getItem('token');
        if (token) {
            // JWT 标准认证头：Authorization: Bearer <token>
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 3. 响应拦截器：统一处理结果
service.interceptors.response.use(
    response => {
        const res = response.data;

        // 根据后端 CommonResult，20000 代表成功
        if (res.code === 20000) {
            return res.data;
        } else {
            // 业务错误处理
            console.error('业务错误:', res.message);

            // 40100: 未授权或 Token 过期
            if (res.code === 40100) {
                alert('登录已过期，请重新登录');
                localStorage.removeItem('token');
                localStorage.removeItem('user_info');
                // 强制刷新跳转回登录页
                window.location.href = '/';
            } else {
                alert(res.message || '系统错误');
            }
            return Promise.reject(new Error(res.message || 'Error'));
        }
    },
    error => {
        console.error('网络错误:', error);
        alert('网络请求失败，请检查后端服务是否启动');
        return Promise.reject(error);
    }
);

export default service;