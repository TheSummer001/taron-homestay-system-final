<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getUserReservations, cancelReservation, deleteReservation } from '../api/reservation';

const router = useRouter();

const orders = ref([]);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(true);

const statusMap = {
    'PENDING': '待确认',
    'CONFIRMED': '已确认',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成'
};

const fetchOrders = async () => {
    loading.value = true;
    try {
        const res = await getUserReservations({ pageNum: pageNum.value, pageSize: pageSize.value });
        orders.value = res.records || [];
        total.value = res.total || 0;
    } catch (error) {
        console.error(error);
    } finally {
        loading.value = false;
    }
};

const handleCancel = async (orderId) => {
    if (!confirm('确定要取消该订单吗？取消后库存将回滚。')) return;
    try {
        await cancelReservation(orderId);
        alert('订单取消成功！');
        fetchOrders();
    } catch (error) {
        console.error(error);
    }
};

const handleDelete = async (orderId) => {
    if (!confirm('确定要删除该订单记录吗？')) return;
    try {
        await deleteReservation(orderId);
        alert('记录已删除');
        fetchOrders();
    } catch (error) {
        console.error(error);
    }
};

const handlePageChange = (newPage) => {
    pageNum.value = newPage;
    fetchOrders();
};

onMounted(() => {
    fetchOrders();
});
</script>

<template>
  <div class="order-page">
    <div class="container">
      <header class="page-header">
        <h1>我的行程</h1>
        <button @click="router.push('/home')" class="home-link">返回首页</button>
      </header>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="orders.length === 0" class="empty">
        <p>暂无订单记录，快去预订你的第一次旅行吧！</p>
      </div>

      <div v-else class="order-list">
        <div v-for="order in orders" :key="order.id" class="order-item">
          <div class="order-main">
            <div class="homestay-info">
              <h3>{{ order.homestayName }}</h3>
              <p class="room-detail">{{ order.roomName }} · {{ order.roomCount }}间 · {{ order.durationDays }}晚</p>
              <p class="date-range">{{ order.checkInDate }} 入住</p>
            </div>
            <div class="order-meta">
              <span class="status-badge" :class="order.status ? order.status.toLowerCase() : ''">
                {{ statusMap[order.status] || order.status }}
              </span>
              <div class="price">总价 ¥{{ order.totalAmount }}</div>
            </div>
          </div>
          
          <div class="order-actions">
             <span class="order-id">订单编号: {{ order.id }}</span>
             <div class="btns">
                <button 
                  v-if="['CONFIRMED', 'PENDING'].includes(order.status)" 
                  @click="handleCancel(order.id)" 
                  class="act-btn cancel"
                >取消订单</button>
                <button 
                  v-if="['CANCELLED', 'COMPLETED'].includes(order.status)" 
                  @click="handleDelete(order.id)" 
                  class="act-btn delete"
                >删除记录</button>
             </div>
          </div>
        </div>
      </div>

      <div class="pagination" v-if="total > pageSize">
        <button :disabled="pageNum <= 1" @click="handlePageChange(pageNum - 1)">上一页</button>
        <span class="page-info">第 {{ pageNum }} 页</span>
        <button :disabled="pageNum * pageSize >= total" @click="handlePageChange(pageNum + 1)">下一页</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-page { background: #f7f7f7; min-height: 100vh; padding: 40px 0; }
.container { max-width: 800px; margin: 0 auto; padding: 0 20px; }

.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.page-header h1 { font-size: 32px; margin: 0; font-weight: 600; }
.home-link { background: white; border: 1px solid #ddd; padding: 8px 16px; border-radius: 8px; font-size: 14px; }
.home-link:hover { border-color: #333; }

.empty { text-align: center; padding: 60px; color: #999; font-size: 16px; }
.loading { text-align: center; padding: 40px; color: #666; }

.order-item { 
  background: white; border-radius: 12px; padding: 24px; margin-bottom: 20px; 
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); border: 1px solid transparent;
}
.order-item:hover { border-color: #ddd; }

.order-main { display: flex; justify-content: space-between; margin-bottom: 20px; }
.homestay-info h3 { margin: 0 0 8px; font-size: 20px; color: #222; }
.room-detail { color: #222; margin: 4px 0; font-weight: 500; }
.date-range { color: #717171; font-size: 14px; margin-top: 4px; }

.order-meta { text-align: right; display: flex; flex-direction: column; align-items: flex-end; }
.price { font-size: 18px; font-weight: bold; margin-top: 10px; color: #222; }

.status-badge {
  display: inline-block; padding: 4px 12px; border-radius: 4px; font-size: 12px; font-weight: 600;
}
.status-badge.confirmed { background: #e6fffa; color: #008489; }
.status-badge.cancelled { background: #fff5f5; color: #c00; }
.status-badge.pending { background: #fffae5; color: #8a6d3b; }
.status-badge.completed { background: #f0f2f5; color: #666; }

.order-actions { 
  border-top: 1px solid #eee; padding-top: 15px; 
  display: flex; justify-content: space-between; align-items: center; 
}
.order-id { font-size: 12px; color: #999; }

.act-btn { padding: 6px 16px; border-radius: 6px; font-size: 14px; margin-left: 10px; cursor: pointer; transition: all 0.2s; }
.act-btn.cancel { background: #fff; border: 1px solid #ccc; color: #333; }
.act-btn.cancel:hover { background: #f2f2f2; border-color: #999; }
.act-btn.delete { background: white; border: 1px solid #ffcccc; color: #cc0000; }
.act-btn.delete:hover { background: #fff5f5; }

.pagination { text-align: center; margin-top: 40px; }
.pagination button { background: white; border: 1px solid #ddd; padding: 8px 16px; cursor: pointer; border-radius: 4px; margin: 0 5px; }
.pagination button:disabled { opacity: 0.5; cursor: not-allowed; }
.page-info { margin: 0 10px; font-size: 14px; color: #666; }
</style>