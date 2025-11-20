<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '../api/auth';

const router = useRouter();
const form = ref({ username: '', password: '', email: '', nickname: '' });

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
    alert('用户名和密码必填');
    return;
  }
  try {
    await register(form.value);
    alert('注册成功，请登录');
    router.push('/');
  } catch (error) {
    console.error(error);
  }
};
</script>

<template>
  <div class="register-wrapper">
    <div class="register-box">
      <h2 class="title">创建账号</h2>
      <p class="subtitle">加入 ET Homestay 开始旅程</p>
      
      <div class="form-group">
        <input type="text" v-model="form.username" placeholder="用户名 (必填)" class="input-field" />
      </div>
      <div class="form-group">
        <input type="password" v-model="form.password" placeholder="密码 (必填)" class="input-field" />
      </div>
      <div class="form-group">
        <input type="text" v-model="form.nickname" placeholder="昵称" class="input-field" />
      </div>
      <div class="form-group">
        <input type="email" v-model="form.email" placeholder="电子邮箱" class="input-field" />
      </div>
      
      <button @click="handleRegister" class="btn-primary">注 册</button>
      
      <div class="footer">
        <span @click="router.push('/')" class="link">返回登录</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-wrapper {
  width: 100%; height: 100vh;
  display: flex; justify-content: center; align-items: center;
  background-image: linear-gradient(135deg, #42b983 0%, #2c3e50 100%);
}
.register-box {
  background: white; padding: 40px; border-radius: 16px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
  width: 360px; text-align: center;
}
.title { margin: 0; font-size: 26px; color: #333; }
.subtitle { margin: 10px 0 25px; color: #666; font-size: 14px; }

.form-group { margin-bottom: 15px; }
.input-field {
  width: 100%; padding: 12px 15px; box-sizing: border-box;
  border: 1px solid #ddd; border-radius: 8px; font-size: 15px;
}
.input-field:focus { border-color: #42b983; outline: none; }

.btn-primary {
  width: 100%; padding: 12px; background-color: #42b983; color: white;
  border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer;
}
.btn-primary:hover { background-color: #3aa876; }

.footer { margin-top: 20px; font-size: 14px; }
.link { color: #666; cursor: pointer; text-decoration: underline; }
</style>