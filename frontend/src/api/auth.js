import request from '../utils/request';

// 登录接口
export function login(data) {
    return request({
        url: '/auth/login',
        method: 'post',
        data // { username, password }
    });
}

// 注册接口
export function register(data) {
    return request({
        url: '/auth/register',
        method: 'post',
        data // { username, password, email, nickname }
    });
}

// 检查用户名
export function checkUsername(username) {
    return request({
        url: '/auth/check-username',
        method: 'get',
        params: { username }
    });
}