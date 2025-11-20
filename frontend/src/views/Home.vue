<script setup>
import { ref, onMounted, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { getHomestayList } from '../api/homestay';

const router = useRouter();
const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}');

// 搜索参数
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  destination: '',
  keyword: ''
});

// 数据列表
const homestayList = ref([]);
const total = ref(0);
const loading = ref(false);

// 获取数据的方法
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await getHomestayList(query);
    // 后端 Mybatis-Plus Page 对象返回结构: { records: [], total: 100, ... }
    homestayList.value = res.records;
    total.value = res.total;
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// 搜索按钮事件
const handleSearch = () => {
  query.pageNum = 1; // 重置到第一页
  fetchData();
};

// 跳转详情页
const goToDetail = (id) => {
  router.push(`/homestay/${id}`);
};

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user_info');
  router.push('/');
};

// 页面加载时获取数据
onMounted(() => {
  fetchData();
});
</script>

<template>
  <div class="home-container">
    <header class="header">
      <div class="logo">ET 民宿</div>
      <div class="user-info">
        <button @click="router.push('/orders')" class="my-orders-btn">我的订单</button>
        <span>你好, {{ userInfo.nickname || '用户' }}</span>
        <button @click="handleLogout" class="logout-btn">退出</button>
      </div>
    </header>


    <div class="search-bar">
      <input v-model="query.destination" placeholder="目的地 (如: 济南)" />
      <input v-model="query.keyword" placeholder="关键词 (民宿名/位置)" />
      <button @click="handleSearch" class="search-btn">搜索</button>
    </div>

    <div class="list-container">
      <div v-if="loading" class="loading">加载中...</div>
      
      <div v-else class="homestay-grid">
        <div 
          v-for="item in homestayList" 
          :key="item.id" 
          class="card" 
          @click="goToDetail(item.id)"
        >
          <img src="https://placehold.co/300x200?text=Homestay" alt="封面" class="card-img" />
          <div class="card-info">
            <h3 class="title">{{ item.name }}</h3>
            <p class="location">📍 {{ item.location }}</p>
            <div class="bottom">
              <span class="rating">⭐ {{ item.rating }}</span>
              <span class="price">¥{{ item.minPrice }} 起</span>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!loading && homestayList.length === 0" class="empty">
        暂无相关民宿
      </div>
    </div>
  </div>
</template>

<style scoped>
.my-orders-btn { 
  margin-right: 15px; 
  cursor: pointer; 
  background-color: #606266; 
  color: white;
  border: none; 
  padding: 5px 10px; 
  border-radius: 4px;
}
.home-container { background-color: #f5f7fa; min-height: 100vh; }
.header {
  background: white; padding: 0 20px; height: 60px; display: flex;
  justify-content: space-between; align-items: center; box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.logo { font-size: 20px; font-weight: bold; color: #409EFF; }
.logout-btn { margin-left: 10px; cursor: pointer; background: none; border: 1px solid #ccc; padding: 4px 8px; border-radius: 4px;}

.search-bar {
  background: white; padding: 20px; margin: 20px auto; width: 80%; max-width: 800px;
  border-radius: 8px; display: flex; gap: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.search-bar input { flex: 1; padding: 10px; border: 1px solid #eee; border-radius: 4px; }
.search-btn { background: #409EFF; color: white; border: none; padding: 0 20px; border-radius: 4px; cursor: pointer; }

.list-container { width: 90%; max-width: 1200px; margin: 0 auto; padding-bottom: 40px; }
.homestay-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 20px; }

.card { background: white; border-radius: 8px; overflow: hidden; cursor: pointer; transition: transform 0.2s; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1); }
.card:hover { transform: translateY(-5px); }
.card-img { width: 100%; height: 180px; object-fit: cover; }
.card-info { padding: 15px; }
.title { margin: 0 0 10px; font-size: 18px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.location { color: #666; font-size: 14px; margin-bottom: 10px; }
.bottom { display: flex; justify-content: space-between; align-items: center; }
.rating { color: #f7ba2a; font-weight: bold; }
.price { color: #f56c6c; font-size: 20px; font-weight: bold; }
.loading, .empty { text-align: center; padding: 40px; color: #999; }
</style>