<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '../api/auth';

const router = useRouter();

const form = ref({
  username: '',
  password: '',
  email: '',
  nickname: ''
});

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
    alert('用户名和密码必填');
    return;
  }

  try {
    // 调用注册接口
    await register(form.value);
    alert('注册成功，请登录');
    router.push('/');
  } catch (error) {
    console.error(error);
  }
};
</script>

<template>
  <div class="register-container">
    <div class="register-box">
      <h2>注册新账号</h2>
      <div class="form-item">
        <input type="text" v-model="form.username" placeholder="用户名 (必填)" />
      </div>
      <div class="form-item">
        <input type="password" v-model="form.password" placeholder="密码 (必填)" />
      </div>
      <div class="form-item">
        <input type="text" v-model="form.nickname" placeholder="昵称" />
      </div>
      <div class="form-item">
        <input type="email" v-model="form.email" placeholder="邮箱" />
      </div>
      <div class="btn-group">
        <button @click="handleRegister" class="btn-primary">注册</button>
        <button @click="router.push('/')" class="btn-secondary">返回登录</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f0f2f5;
}
.register-box {
  background: white;
  padding: 40px;
  border-radius: 8px;
  width: 350px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.form-item { margin-bottom: 15px; }
input {
  width: 100%; padding: 10px; box-sizing: border-box;
  border: 1px solid #ddd; border-radius: 4px;
}
.btn-group { display: flex; flex-direction: column; gap: 10px; }
.btn-primary {
  background-color: #42b983; color: white; border: none;
  padding: 10px; border-radius: 4px; cursor: pointer;
}
.btn-secondary {
  background-color: #909399; color: white; border: none;
  padding: 10px; border-radius: 4px; cursor: pointer;
}
</style>