<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/auth';

const router = useRouter();
const form = ref({ username: '', password: '' });

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    alert('请输入用户名和密码');
    return;
  }
  try {
    const data = await login(form.value);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user_info', JSON.stringify(data));
    router.push('/home');
  } catch (error) {
    console.error(error);
  }
};
</script>

<template>
  <div class="login-wrapper">
    <div class="login-box">
      <h2 class="title">ET Homestay</h2>
      <p class="subtitle">欢迎回来，请登录您的账号</p>
      
      <div class="form-group">
        <input type="text" v-model="form.username" placeholder="用户名" class="input-field" @keyup.enter="handleLogin"/>
      </div>
      <div class="form-group">
        <input type="password" v-model="form.password" placeholder="密码" class="input-field" @keyup.enter="handleLogin"/>
      </div>
      
      <button @click="handleLogin" class="btn-primary">登 录</button>
      
      <div class="footer">
        <span>还没有账号？</span>
        <span @click="router.push('/register')" class="link">立即注册</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-wrapper {
  width: 100%; height: 100vh;
  display: flex; justify-content: center; align-items: center;
  background-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  background: white; padding: 40px; border-radius: 16px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
  width: 360px; text-align: center;
}
.title { margin: 0; font-size: 28px; color: #333; font-weight: 700; }
.subtitle { margin: 10px 0 30px; color: #666; font-size: 14px; }

.form-group { margin-bottom: 20px; }
.input-field {
  width: 100%; padding: 12px 15px; box-sizing: border-box;
  border: 1px solid #ddd; border-radius: 8px; font-size: 15px;
  transition: border-color 0.3s;
}
.input-field:focus { border-color: #667eea; outline: none; }

.btn-primary {
  width: 100%; padding: 12px; background-color: #667eea; color: white;
  border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer;
}
.btn-primary:hover { background-color: #5a67d8; }

.footer { margin-top: 20px; font-size: 14px; color: #666; }
.link { color: #667eea; cursor: pointer; margin-left: 5px; font-weight: 600; }
.link:hover { text-decoration: underline; }
</style>