<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getHomestayDetail } from '../api/homestay';

const route = useRoute();
const router = useRouter();
const homestay = ref({});
const roomTypes = ref([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const data = await getHomestayDetail(route.params.id);
    homestay.value = data;
    roomTypes.value = data.roomTypes || [];
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
});

const handleBook = (room) => {
  router.push({
    path: '/reserve',
    query: {
      roomTypeId: room.id,
      homestayName: homestay.value.name,
      roomName: room.name,
      price: room.price
    }
  });
};
</script>

<template>
  <div class="page-wrapper" v-if="!loading">
    <nav class="simple-nav">
      <button @click="router.back()" class="back-link">← 返回房源列表</button>
    </nav>

    <div class="detail-container">
      <div class="header-section">
        <h1 class="title">{{ homestay.name }}</h1>
        <div class="meta-info">
          <span class="rating">⭐ {{ homestay.rating }}</span>
          <span class="dot">·</span>
          <span class="loc">{{ homestay.location }}</span>
        </div>
      </div>

      <div class="gallery">
        <div 
          class="main-img" 
          :style="{ backgroundImage: `url(${homestay.imageUrl || 'https://placehold.co/800x600'})` }"
        ></div>
        <div class="sub-img top"></div>
        <div class="sub-img bottom"></div>
      </div>

      <div class="content-grid">
        <div class="left-col">
          <div class="host-desc">
            <h2>关于此房源</h2>
            <p>{{ homestay.description || '暂无描述' }}</p>
          </div>
          
          <div class="room-section">
            <h2>选择房型</h2>
            <div v-if="roomTypes.length === 0" class="empty">暂无可用房型</div>
            
            <div v-for="room in roomTypes" :key="room.id" class="room-item">
              <div class="room-img-box" v-if="room.imageUrl">
                 <img :src="room.imageUrl" alt="房型图" />
              </div>
              
              <div class="room-info">
                <h3>{{ room.name }}</h3>
                <div class="room-tags">
                  <span>🧑🤝🧑 最大入住: {{ room.capacity }}人</span>
                </div>
                <p class="stock" :class="{ 'out': room.stock <= 0 }">
                  {{ room.stock > 0 ? `仅剩 ${room.stock} 间` : '已售罄' }}
                </p>
              </div>
              <div class="room-action">
                <div class="price">¥{{ room.price }} <span class="unit">/ 晚</span></div>
                <button 
                  class="book-btn" 
                  :disabled="room.stock <= 0"
                  @click="handleBook(room)"
                >
                  {{ room.stock > 0 ? '预订' : '缺货' }}
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="right-col">
          <div class="sticky-card">
            <div class="price-preview">
              <span class="large-price">¥{{ homestay.minPrice }}</span> 起 / 晚
            </div>
            <div class="tips">
              <p>请在左侧列表选择您心仪的房型进行预订。</p>
              <p>保障：如未入住，支持全额退款。</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div v-else class="loading-state">加载中...</div>
</template>

<style scoped>
/* ... 保持之前的样式 ... */
.page-wrapper { background: white; min-height: 100vh; padding-bottom: 60px; }
.simple-nav { max-width: 1120px; margin: 0 auto; padding: 20px; }
.back-link { background: none; color: #333; font-weight: 500; font-size: 14px; cursor: pointer; }
.back-link:hover { text-decoration: underline; color: #ff385c; }
.detail-container { max-width: 1120px; margin: 0 auto; padding: 0 20px; }
.title { font-size: 26px; margin-bottom: 10px; color: #222; font-weight: 600; }
.meta-info { font-size: 14px; color: #222; font-weight: 500; text-decoration: underline; margin-bottom: 20px; }
.dot { margin: 0 5px; }

.gallery { 
  display: grid; grid-template-columns: 2fr 1fr; grid-template-rows: 200px 200px; gap: 8px; 
  border-radius: 12px; overflow: hidden; margin-bottom: 40px;
}
/* 修改为 background-size: cover 以适应图片 */
.main-img { grid-row: 1 / 3; background-position: center; background-size: cover; background-color: #ddd; }
.sub-img { background: #eee url('https://placehold.co/400x300?text=Detail') center/cover; }

.content-grid { display: grid; grid-template-columns: 2fr 1fr; gap: 60px; position: relative; }
.host-desc { border-bottom: 1px solid #eee; padding-bottom: 30px; margin-bottom: 30px; }
.host-desc h2, .room-section h2 { font-size: 22px; margin-bottom: 20px; color: #222; }
.host-desc p { line-height: 1.6; color: #444; font-size: 16px; }

/* 房型列表样式调整 */
.room-item { 
  border: 1px solid #ddd; border-radius: 12px; padding: 20px; margin-bottom: 20px; 
  display: flex; align-items: center; gap: 20px; /* 增加 gap 间距 */
  transition: box-shadow 0.2s;
}
.room-item:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.05); }

/* 新增：房型图片样式 */
.room-img-box {
  width: 120px; height: 80px; border-radius: 6px; overflow: hidden; flex-shrink: 0;
}
.room-img-box img {
  width: 100%; height: 100%; object-fit: cover;
}

.room-info { flex: 1; } /* 让信息占据剩余空间 */
.room-info h3 { margin: 0 0 8px; font-size: 18px; font-weight: 600; }
.room-tags span { display: inline-block; font-size: 14px; color: #717171; background: #f7f7f7; padding: 2px 8px; border-radius: 4px; }
.stock { font-size: 13px; color: #008489; font-weight: bold; margin-top: 10px; }
.stock.out { color: #c00; }

.room-action { text-align: right; min-width: 100px; }
.price { font-size: 20px; font-weight: bold; color: #222; margin-bottom: 8px; }
.unit { font-size: 14px; font-weight: normal; color: #717171; }
.book-btn {
  background: #ff385c; color: white; padding: 10px 24px; border-radius: 8px; font-weight: 600; cursor: pointer;
}
.book-btn:hover { background: #e31c5b; }
.book-btn:disabled { background: #ddd; cursor: not-allowed; color: #999; }

.sticky-card {
  position: sticky; top: 100px;
  border: 1px solid #ddd; border-radius: 12px; padding: 24px;
  box-shadow: 0 6px 16px rgba(0,0,0,0.12); background: white;
}
.price-preview { font-size: 16px; color: #717171; margin-bottom: 15px; }
.large-price { font-size: 22px; font-weight: bold; color: #222; }
.tips { font-size: 14px; color: #717171; line-height: 1.5; }
.loading-state { text-align: center; padding: 50px; font-size: 18px; color: #999; }

@media (max-width: 850px) {
  .content-grid { grid-template-columns: 1fr; }
  .gallery { display: none; }
  .sticky-card { position: static; margin-bottom: 20px; }
  .room-item { flex-direction: column; align-items: flex-start; }
  .room-img-box { width: 100%; height: 150px; margin-bottom: 10px; }
  .room-action { width: 100%; display: flex; justify-content: space-between; align-items: center; margin-top: 10px; }
}
</style>