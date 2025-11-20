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
    'CONFIRMED': '已确认 (进行中)',
    'CANCELLED': '已取消',
    'COMPLETED': '已完成'
};

// 获取订单列表
const fetchOrders = async () => {
    loading.value = true;
    try {
        const res = await getUserReservations({ pageNum: pageNum.value, pageSize: pageSize.value });
        orders.value = res.records;
        total.value = res.total;
    } catch (error) {
        console.error(error);
    } finally {
        loading.value = false;
    }
};

// 取消订单操作
const handleCancel = async (orderId) => {
    if (!confirm('确定要取消该订单吗？取消后库存将回滚。')) return;
    try {
        await cancelReservation(orderId);
        alert('订单取消成功！');
        fetchOrders(); // 刷新列表
    } catch (error) {
        console.error(error);
    }
};

// 删除订单记录操作
const handleDelete = async (orderId) => {
    if (!confirm('确定要删除该订单记录吗？（仅允许删除已取消的订单）')) return;
    try {
        // 后端逻辑只允许删除 CANCELLED 状态的订单
        await deleteReservation(orderId);
        alert('订单记录删除成功！');
        fetchOrders(); // 刷新列表
    } catch (error) {
        console.error(error);
    }
};

// 简单的分页切换
const handlePageChange = (newPage) => {
    pageNum.value = newPage;
    fetchOrders();
};

onMounted(() => {
    fetchOrders();
});
</script>

<template>
  <div class="orders-container">
    <header class="header">
        <h1>我的订单</h1>
        <button @click="router.push('/home')" class="back-home-btn">返回首页</button>
    </header>

    <div class="order-list">
      <div v-if="loading" class="loading">订单加载中...</div>

      <div v-else-if="orders.length === 0" class="empty">
        暂无订单记录
      </div>

      <div v-else>
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-id">订单编号: {{ order.id }}</span>
            <span class="order-status" :class="order.status.toLowerCase()">
              {{ statusMap[order.status] || order.status }}
            </span>
          </div>
          <div class="order-body">
            <p><strong>民宿:</strong> {{ order.homestayName }}</p>
            <p><strong>房型:</strong> {{ order.roomName }} (x {{ order.roomCount }})</p>
            <p><strong>入住日期:</strong> {{ order.checkInDate }} (共 {{ order.durationDays }} 天)</p>
            <p class="amount">总金额: <span class="price">¥{{ order.totalAmount }}</span></p>
          </div>
          <div class="order-footer">
            <button 
                v-if="order.status === 'CONFIRMED' || order.status === 'PENDING'" 
                @click="handleCancel(order.id)" 
                class="action-btn cancel-btn">
              取消订单
            </button>
            <button 
                v-if="order.status === 'CANCELLED' || order.status === 'COMPLETED'" 
                @click="handleDelete(order.id)" 
                class="action-btn delete-btn">
              删除记录
            </button>
          </div>
        </div>

        <div class="pagination">
            <button :disabled="pageNum <= 1" @click="handlePageChange(pageNum - 1)">上一页</button>
            <span>页码: {{ pageNum }} / 共 {{ Math.ceil(total / pageSize) }} 页 ({{ total }} 条)</span>
            <button :disabled="pageNum * pageSize >= total" @click="handlePageChange(pageNum + 1)">下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.orders-container { max-width: 1000px; margin: 0 auto; padding: 20px; min-height: 100vh; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-home-btn { background-color: #409EFF; color: white; border: none; padding: 8px 15px; border-radius: 4px; cursor: pointer; }

.order-list { margin-top: 20px; }
.order-card { background: white; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); margin-bottom: 20px; padding: 20px; }
.order-header { display: flex; justify-content: space-between; border-bottom: 1px solid #eee; padding-bottom: 10px; margin-bottom: 10px; }
.order-id { color: #999; font-size: 14px; }
.order-status { font-weight: bold; }
.order-status.confirmed { color: #67C23A; }
.order-status.cancelled { color: #F56C6C; }
.order-status.pending { color: #E6A23C; }

.order-body p { margin: 5px 0; }
.amount { margin-top: 10px; text-align: right; }
.price { font-size: 20px; color: #f56c6c; font-weight: bold; }

.order-footer { text-align: right; margin-top: 15px; }
.action-btn { padding: 8px 15px; border: none; border-radius: 4px; cursor: pointer; margin-left: 10px; }
.cancel-btn { background-color: #E6A23C; color: white; }
.delete-btn { background-color: #F56C6C; color: white; }

.pagination { text-align: center; margin-top: 30px; }
.pagination button { padding: 8px 15px; margin: 0 5px; cursor: pointer; }
</style>