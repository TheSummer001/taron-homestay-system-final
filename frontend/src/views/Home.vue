<script setup>
import { ref, onMounted, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { getHomestayList } from '../api/homestay';

const router = useRouter();
// 防止 JSON.parse 报错，增加空对象兜底
const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}');

const query = reactive({
  pageNum: 1,
  pageSize: 12, // 增加每页数量，适应大屏展示
  destination: '',
  keyword: ''
});

const homestayList = ref([]);
const loading = ref(false);

const fetchData = async () => {
  loading.value = true;
  try {
    const res = await getHomestayList(query);
    homestayList.value = res.records || [];
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  query.pageNum = 1;
  fetchData();
};

const goToDetail = (id) => {
  router.push(`/homestay/${id}`);
};

const handleLogout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user_info');
  router.push('/');
};

onMounted(() => {
  fetchData();
});
</script>

<template>
  <div class="home-container">
    <header class="navbar">
      <div class="nav-content">
        <div class="logo" @click="router.push('/home')">ET Homestay</div>
        <div class="user-actions">
          <span class="welcome">你好, {{ userInfo.nickname || userInfo.username || '旅行者' }}</span>
          <button @click="router.push('/orders')" class="nav-btn">我的订单</button>
          <button @click="handleLogout" class="nav-btn logout">退出</button>
        </div>
      </div>
    </header>

    <div class="hero-section">
      <div class="search-box">
        <div class="input-group">
          <label>目的地</label>
          <input v-model="query.destination" placeholder="你想去哪里？(如: 济南)" @keyup.enter="handleSearch"/>
        </div>
        <div class="divider"></div>
        <div class="input-group">
          <label>关键词</label>
          <input v-model="query.keyword" placeholder="民宿名 / 位置" @keyup.enter="handleSearch"/>
        </div>
        <button @click="handleSearch" class="search-btn">
          搜索
        </button>
      </div>
    </div>

    <div class="main-content">
      <h2 class="section-title">精选民宿</h2>
      
      <div v-if="loading" class="loading-state">精彩即将呈现...</div>
      
      <div v-else-if="homestayList.length === 0" class="empty-state">
        暂无符合条件的民宿，换个搜索词试试？
      </div>

<div v-else class="homestay-grid">
        <div v-for="item in homestayList" :key="item.id" class="homestay-card" @click="goToDetail(item.id)">
          <div class="img-wrapper">
            <img 
              :src="item.imageUrl || 'https://placehold.co/400x300?text=No+Image'" 
              :alt="item.name" 
              loading="lazy"
            />
            <div class="price-tag">¥{{ item.minPrice }} / 晚</div>
          </div>
          <div class="card-body">
            <div class="card-header">
              <h3 class="name" :title="item.name">{{ item.name }}</h3>
              <span class="rating">★ {{ item.rating }}</span>
            </div>
            <p class="location">📍 {{ item.location }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-container { min-height: 100vh; background-color: #fff; }

/* 导航栏 */
.navbar {
  position: sticky; top: 0; z-index: 100;
  background: white; box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  height: 64px; display: flex; align-items: center;
}
.nav-content {
  width: 100%; max-width: 1200px; margin: 0 auto; padding: 0 20px;
  display: flex; justify-content: space-between; align-items: center;
}
.logo { font-size: 24px; font-weight: bold; color: #ff385c; cursor: pointer; }
.user-actions { display: flex; align-items: center; gap: 15px; }
.welcome { font-size: 14px; color: #484848; }
.nav-btn {
  padding: 8px 16px; border-radius: 20px; font-size: 14px; background: #f7f7f7; color: #484848;
}
.nav-btn:hover { background: #e6e6e6; }
.nav-btn.logout { background: #fff; border: 1px solid #ddd; }

/* Hero 搜索区 */
.hero-section {
  background-image: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  height: 240px; display: flex; align-items: center; justify-content: center;
  margin-bottom: 40px;
}
.search-box {
  background: white; border-radius: 32px; padding: 8px;
  display: flex; align-items: center; box-shadow: 0 6px 16px rgba(0,0,0,0.12);
  width: 700px; max-width: 90%;
}
.input-group { flex: 1; padding: 0 20px; display: flex; flex-direction: column; }
.input-group label { font-size: 12px; font-weight: bold; color: #333; margin-bottom: 2px; }
.input-group input { border: none; outline: none; font-size: 14px; color: #666; width: 100%; }
.divider { width: 1px; height: 30px; background: #ddd; }
.search-btn {
  width: 48px; height: 48px; border-radius: 50%; background: #ff385c;
  color: white; display: flex; align-items: center; justify-content: center;
  font-weight: bold; margin-left: 10px; flex-shrink: 0;
}
.search-btn:hover { background: #e31c5b; transform: scale(1.05); }

/* 列表区 */
.main-content { max-width: 1200px; margin: 0 auto; padding: 0 20px 60px; }
.section-title { font-size: 22px; margin-bottom: 20px; font-weight: 600; color: #222; }
.homestay-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); /* 响应式网格 */
  gap: 24px;
}
.homestay-card {
  cursor: pointer; transition: transform 0.2s;
  border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  background: white;
}
.homestay-card:hover { transform: translateY(-4px); box-shadow: 0 4px 12px rgba(0,0,0,0.15); }
.img-wrapper { position: relative; height: 200px; background: #eee; }
.img-wrapper img { width: 100%; height: 100%; object-fit: cover; }
.price-tag {
  position: absolute; bottom: 10px; right: 10px;
  background: rgba(0,0,0,0.7); color: white; padding: 4px 8px;
  border-radius: 4px; font-size: 12px;
}
.card-body { padding: 15px; }
.card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px; }
.name { font-size: 16px; font-weight: 600; margin: 0; color: #222; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 80%; }
.rating { font-size: 14px; color: #333; display: flex; align-items: center; }
.location { color: #717171; font-size: 14px; margin: 0; }

.loading-state, .empty-state { text-align: center; padding: 40px; color: #999; font-size: 16px; }
</style>