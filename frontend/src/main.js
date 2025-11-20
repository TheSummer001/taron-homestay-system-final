import { createApp } from 'vue'
import { createPinia } from 'pinia'
import './style.css' // Vite 默认样式，保留即可
import App from './App.vue'
import router from './router' // 引入路由

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')