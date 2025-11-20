<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getHomestayDetail } from '../api/homestay';

const route = useRoute();
const router = useRouter();
const homestayId = route.params.id; // 获取路由参数中的 ID

const homestay = ref({});
const roomTypes = ref([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const data = await getHomestayDetail(homestayId);
    // 后端返回的是 Homestay 对象，我们在 Service 实现中把 roomTypes 放进去了
    homestay.value = data;
    roomTypes.value = data.roomTypes || [];
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
});

// 预订按钮点击事件 (进入阶段 3)
const handleBook = (room) => {
  if (room.stock <= 0) {
    alert('房型已售罄');
    return;
  }
  // 将房型信息传递给预订页（通过 Query 参数）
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
  <div class="detail-container" v-if="!loading">
    <div class="homestay-header">
      <button @click="router.back()" class="back-btn">← 返回列表</button>
      <div class="info-box">
        <h1>{{ homestay.name }}</h1>
        <p class="rating">评分：⭐ {{ homestay.rating }}</p>
        <p class="location">📍 地址：{{ homestay.location }}</p>
        <p class="desc">{{ homestay.description || '暂无描述' }}</p>
      </div>
    </div>

    <div class="room-list">
      <h2>房型选择</h2>
      <div v-if="roomTypes.length === 0" class="empty">暂无房型信息</div>
      
      <div v-for="room in roomTypes" :key="room.id" class="room-card">
        <div class="room-info">
          <h3>{{ room.name }}</h3>
          <p>入住人数：{{ room.capacity }}人</p>
          <p class="stock" :class="{ 'sold-out': room.stock <= 0 }">
            剩余库存：{{ room.stock > 0 ? room.stock + ' 间' : '售罄' }}
          </p>
        </div>
        <div class="room-action">
          <span class="price">¥{{ room.price }}</span>
          <button 
            class="book-btn" 
            :disabled="room.stock <= 0"
            @click="handleBook(room)"
          >
            {{ room.stock > 0 ? '预订' : '已售罄' }}
          </button>
        </div>
      </div>
    </div>
  </div>
  <div v-else class="loading">加载中...</div>
</template>

<style scoped>
.detail-container { max-width: 1000px; margin: 0 auto; padding: 20px; background: #f9f9f9; min-height: 100vh; }
.homestay-header { background: white; padding: 20px; border-radius: 8px; margin-bottom: 20px; }
.back-btn { background: none; border: none; cursor: pointer; color: #666; margin-bottom: 10px; font-size: 16px;}
.info-box h1 { margin: 10px 0; }
.location, .desc { color: #666; line-height: 1.6; }
.rating { color: #f7ba2a; font-weight: bold; }

.room-list { background: white; padding: 20px; border-radius: 8px; }
.room-card { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #eee; padding: 20px 0; }
.room-card:last-child { border-bottom: none; }
.stock { color: #67C23A; }
.stock.sold-out { color: #F56C6C; }

.price { font-size: 24px; color: #f56c6c; font-weight: bold; margin-right: 20px; }
.book-btn { 
  background-color: #ff9900; color: white; border: none; padding: 10px 25px; 
  border-radius: 4px; cursor: pointer; font-size: 16px;
}
.book-btn:disabled { background-color: #ccc; cursor: not-allowed; }
.loading { text-align: center; padding: 50px; }
</style>