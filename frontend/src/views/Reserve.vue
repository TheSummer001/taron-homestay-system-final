<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { createReservation } from '../api/reservation';

const route = useRoute();
const router = useRouter();

// 接收房型信息
const roomInfo = ref({
    roomTypeId: null,
    homestayName: '',
    roomName: '',
    price: 0
});

// 表单数据
const form = reactive({
    checkInDate: '',
    durationDays: 1,
    roomCount: 1,
    guestName: '',
    contactPhone: ''
});

// 预计算总金额
const totalAmount = ref(0);

// 计算总金额
const calculateAmount = () => {
    const price = roomInfo.value.price || 0;
    const count = form.roomCount || 0;
    const days = form.durationDays || 0;
    totalAmount.value = (price * count * days).toFixed(2);
};

onMounted(() => {
    // 页面加载时从路由 query 中获取参数
    roomInfo.value = {
        roomTypeId: route.query.roomTypeId,
        homestayName: route.query.homestayName,
        roomName: route.query.roomName,
        price: parseFloat(route.query.price || 0)
    };
    
    // 初始化日期为明天
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    form.checkInDate = tomorrow.toISOString().split('T')[0];
    
    calculateAmount();
});

// 监听房间数和天数变化
watch([() => form.durationDays, () => form.roomCount], calculateAmount);

// 提交订单
const handleSubmit = async () => {
    if (!form.checkInDate || !form.guestName || !form.contactPhone) {
        alert('请填写所有必填信息');
        return;
    }
    if (form.roomCount <= 0 || form.durationDays <= 0) {
        alert('房间数和入住天数必须大于0');
        return;
    }

    const reservationData = {
        ...form,
        roomTypeId: roomInfo.value.roomTypeId,
    };
    
    try {
        await createReservation(reservationData);
        alert('订单创建成功！');
        router.push('/orders'); // 跳转到订单列表页
    } catch (error) {
        // 错误已在 request.js 中统一处理 (库存不足等)
        console.error('订单创建失败', error);
    }
};

// Vue 3 中 watch 需要手动引入
import { watch } from 'vue'; 
</script>

<template>
  <div class="reserve-container">
    <div class="reserve-box">
      <h2>预订 {{ roomInfo.homestayName }} - {{ roomInfo.roomName }}</h2>

      <div class="summary">
          <p>单价：¥{{ roomInfo.price }} / 晚</p>
          <p>房型 ID：{{ roomInfo.roomTypeId }}</p>
      </div>

      <div class="form-group">
        <label>入住日期</label>
        <input type="date" v-model="form.checkInDate" required />
      </div>

      <div class="form-group">
        <label>入住天数</label>
        <input type="number" v-model.number="form.durationDays" min="1" required />
      </div>
      
      <div class="form-group">
        <label>预订房间数</label>
        <input type="number" v-model.number="form.roomCount" min="1" required />
      </div>

      <div class="form-group">
        <label>入住人姓名</label>
        <input type="text" v-model="form.guestName" placeholder="请填写入住人姓名" required />
      </div>

      <div class="form-group">
        <label>联系电话</label>
        <input type="tel" v-model="form.contactPhone" placeholder="请填写联系电话" required />
      </div>

      <div class="total-bar">
        <span>总金额：</span>
        <span class="total-amount">¥{{ totalAmount }}</span>
      </div>

      <button @click="handleSubmit" class="submit-btn">确认预订并支付</button>
      <button @click="router.back()" class="back-btn">返回上一页</button>
    </div>
  </div>
</template>

<style scoped>
.reserve-container { display: flex; justify-content: center; padding: 40px 0; background-color: #f0f2f5; min-height: 100vh; }
.reserve-box { width: 450px; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.summary { background: #f5f5f5; padding: 15px; border-radius: 4px; margin-bottom: 20px; }
.summary p { margin: 5px 0; color: #666; }

.form-group { margin-bottom: 15px; }
.form-group label { display: block; margin-bottom: 5px; font-weight: bold; color: #333; }
.form-group input { width: 100%; padding: 10px; box-sizing: border-box; border: 1px solid #ddd; border-radius: 4px; }

.total-bar { display: flex; justify-content: flex-end; align-items: center; margin-top: 20px; font-size: 18px; font-weight: bold; }
.total-amount { color: #f56c6c; margin-left: 10px; font-size: 24px; }

.submit-btn { 
  width: 100%; padding: 12px; background-color: #ff9900; color: white; border: none; 
  border-radius: 4px; cursor: pointer; margin-top: 20px; font-size: 18px; 
}
.submit-btn:hover { background-color: #e68a00; }
.back-btn { 
  width: 100%; padding: 10px; background: none; border: 1px solid #ccc; 
  border-radius: 4px; cursor: pointer; margin-top: 10px; color: #666;
}
</style>