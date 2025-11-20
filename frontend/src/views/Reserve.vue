<script setup>
import { ref, reactive, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { createReservation } from '../api/reservation';

const route = useRoute();
const router = useRouter();

const roomInfo = ref({
    roomTypeId: null, homestayName: '', roomName: '', price: 0
});

const form = reactive({
    checkInDate: '', durationDays: 1, roomCount: 1, guestName: '', contactPhone: ''
});

const totalAmount = ref(0);
// ★★★ 新增：最小可选日期变量 ★★★
const minDate = ref('');

const calculateAmount = () => {
    const price = roomInfo.value.price || 0;
    const count = form.roomCount || 0;
    const days = form.durationDays || 0;
    totalAmount.value = (price * count * days).toFixed(2);
};

onMounted(() => {
    roomInfo.value = {
        roomTypeId: route.query.roomTypeId,
        homestayName: route.query.homestayName,
        roomName: route.query.roomName,
        price: parseFloat(route.query.price || 0)
    };
    
    // ★★★ 修改：计算最小日期为今天 ★★★
    const today = new Date();
    // 处理时区问题，确保获取的是本地日期的 YYYY-MM-DD 格式
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');
    minDate.value = `${year}-${month}-${day}`;

    // 默认选中日期设置为明天
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    const tYear = tomorrow.getFullYear();
    const tMonth = String(tomorrow.getMonth() + 1).padStart(2, '0');
    const tDay = String(tomorrow.getDate()).padStart(2, '0');
    form.checkInDate = `${tYear}-${tMonth}-${tDay}`;
    
    calculateAmount();
});

watch([() => form.durationDays, () => form.roomCount], calculateAmount);

const handleSubmit = async () => {
    if (!form.checkInDate || !form.guestName || !form.contactPhone) {
        alert('请填写所有必填信息');
        return;
    }
    // ★★★ 新增：提交前再次校验日期 ★★★
    if (form.checkInDate < minDate.value) {
        alert('入住日期不能早于今天');
        return;
    }
    if (form.roomCount <= 0 || form.durationDays <= 0) {
        alert('数量必须大于0');
        return;
    }
    try {
        await createReservation({ ...form, roomTypeId: roomInfo.value.roomTypeId });
        alert('预订成功！');
        router.push('/orders');
    } catch (error) {
        console.error(error);
    }
};
</script>

<template>
  <div class="reserve-wrapper">
    <div class="reserve-card">
      <header class="card-header">
        <h2>确认预订</h2>
        <p class="sub-header">{{ roomInfo.homestayName }}</p>
      </header>
      
      <div class="content-split">
        <div class="form-section">
          <h3>入住信息</h3>
          
          <div class="form-row">
            <div class="form-group">
              <label>入住日期</label>
              <input 
                type="date" 
                v-model="form.checkInDate" 
                :min="minDate"
                class="input-field" 
                required 
              />
            </div>
            <div class="form-group">
              <label>入住晚数</label>
              <input type="number" v-model.number="form.durationDays" min="1" class="input-field" required />
            </div>
          </div>

          <div class="form-group">
            <label>房间数量</label>
            <input type="number" v-model.number="form.roomCount" min="1" class="input-field" required />
          </div>

          <h3>联系人信息</h3>
          <div class="form-group">
            <label>真实姓名</label>
            <input type="text" v-model="form.guestName" placeholder="入住人姓名" class="input-field" required />
          </div>
          <div class="form-group">
            <label>手机号码</label>
            <input type="tel" v-model="form.contactPhone" placeholder="接收通知的手机号" class="input-field" required />
          </div>
        </div>

        <div class="summary-section">
          <div class="room-card">
            <h4>{{ roomInfo.roomName }}</h4>
            <div class="price-detail">
              <div class="line-item">
                <span>¥{{ roomInfo.price }} × {{ form.roomCount }}间 × {{ form.durationDays }}晚</span>
                <span>¥{{ totalAmount }}</span>
              </div>
            </div>
            <div class="divider"></div>
            <div class="total">
              <span>总价</span>
              <span class="amount">¥{{ totalAmount }}</span>
            </div>
            
            <button @click="handleSubmit" class="submit-btn">提交订单</button>
            <button @click="router.back()" class="back-btn">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.reserve-wrapper {
  background-color: #f5f7fa; min-height: 100vh; padding: 40px 0;
  display: flex; justify-content: center;
}
.reserve-card {
  background: white; width: 900px; max-width: 95%; border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08); overflow: hidden;
  padding: 0; display: flex; flex-direction: column;
}

.card-header {
  padding: 20px 40px; border-bottom: 1px solid #eee;
}
.card-header h2 { margin: 0; font-size: 24px; }
.sub-header { color: #666; margin: 5px 0 0; }

.content-split { display: flex; }
.form-section { flex: 3; padding: 30px 40px; border-right: 1px solid #eee; }
.summary-section { flex: 2; padding: 30px; background: #fafafa; }

h3 { margin-top: 0; margin-bottom: 20px; font-size: 18px; color: #333; }

.form-row { display: flex; gap: 20px; }
.form-group { margin-bottom: 20px; flex: 1; }
.form-group label { display: block; margin-bottom: 8px; font-weight: 600; font-size: 14px; color: #333; }
.input-field {
  width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 6px;
  font-size: 14px; box-sizing: border-box;
}

.room-card { background: white; padding: 20px; border: 1px solid #eee; border-radius: 8px; }
.room-card h4 { margin: 0 0 15px; font-size: 18px; }
.line-item { display: flex; justify-content: space-between; color: #666; margin-bottom: 10px; font-size: 14px; }
.divider { height: 1px; background: #eee; margin: 15px 0; }
.total { display: flex; justify-content: space-between; align-items: center; font-weight: bold; font-size: 18px; margin-bottom: 20px; }
.amount { color: #ff385c; }

.submit-btn {
  width: 100%; padding: 12px; background: #ff385c; color: white; border-radius: 6px;
  font-weight: bold; font-size: 16px; margin-bottom: 10px;
}
.submit-btn:hover { background: #e31c5b; }
.back-btn {
  width: 100%; padding: 10px; background: none; border: 1px solid #ddd;
  color: #666; border-radius: 6px;
}
.back-btn:hover { border-color: #333; color: #333; }

@media (max-width: 768px) {
  .content-split { flex-direction: column; }
  .form-section { border-right: none; border-bottom: 1px solid #eee; }
}
</style>