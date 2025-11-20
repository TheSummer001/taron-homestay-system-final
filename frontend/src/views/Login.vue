<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/auth';

const router = useRouter();

// 表单数据
const form = ref({
  username: '',
  password: ''
});

// 登录处理
const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    alert('请输入用户名和密码');
    return;
  }

  try {
    // 调用后端登录接口
    const data = await login(form.value);
    
    // 登录成功，存储 Token 和用户信息
    // 后端返回结构: { token: '...', user_id: 1, nickname: '...' }
    localStorage.setItem('token', data.token);
    localStorage.setItem('user_info', JSON.stringify(data));

    alert('登录成功！');
    
    // 跳转到首页
    router.push('/home');
    
  } catch (error) {
    // 错误已在 request.js 拦截器中处理过（弹窗提示），此处无需重复处理
    console.error(error);
  }
};

const goToRegister = () => {
  router.push('/register');
};
</script>

<template>
  <div class="login-container">
    <div class="login-box">
      <h2>ET 民宿预约系统</h2>
      <div class="form-item">
        <input type="text" v-model="form.username" placeholder="请输入用户名" />
      </div>
      <div class="form-item">
        <input type="password" v-model="form.password" placeholder="请输入密码" />
      </div>
      <div class="btn-group">
        <button @click="handleLogin" class="btn-primary">登录</button>
        <button @click="goToRegister" class="btn-text">没有账号？去注册</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-image: linear-gradient(to right, #74ebd5, #ACB6E5);
}
.login-box {
  background: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  width: 350px;
  text-align: center;
}
.form-item {
  margin-bottom: 20px;
}
input {
  width: 100%;
  padding: 10px;
  box-sizing: border-box;
  border: 1px solid #ddd;
  border-radius: 4px;
}
.btn-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.btn-primary {
  background-color: #409EFF;
  color: white;
  border: none;
  padding: 10px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}
.btn-primary:hover {
  background-color: #66b1ff;
}
.btn-text {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  text-decoration: underline;
}
</style>