<template>
  <div class="vip-page">
    <div class="vip-header">
      <button class="back-btn" @click="goBack">返回</button>
      <h2 class="title">👑 VIP 套餐</h2>
      <div class="header-spacer"></div>
    </div>

    <p class="subtitle">选择适合你的套餐，享受更多专属权益</p>

    <div class="tab-bar">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-btn"
        :class="{ active: selectedPlanKey === tab.key }"
        @click="selectPlan(tab.key)"
      >
        {{ tab.label }}
      </button>
    </div>


    <div class="content">
      <div class="section">
        <div class="section-title">选择时长</div>
        <div class="price-cards">
          <div
            v-for="plan in plans"
            :key="plan.key"
            class="price-card"
            :class="{ active: selectedPlanKey === plan.key }"
            @click="selectPlan(plan.key)"
          >
            <div class="price-card-name">{{ plan.priceLabel }}</div>
            <div class="price-card-price">¥ {{ plan.price }}</div>
            <div class="price-card-daily">约 ¥ {{ formatMoney(plan.price / plan.days) }}/天</div>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-title">对应权益</div>
        <div class="rights">
          <div v-for="(right, idx) in selectedPlan.rights" :key="idx" class="right-item">
            {{ right }}
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-title">支付</div>
        <div class="pay-panel">
          <div class="qr-area">
            <div class="qr-title">请使用{{ currentPayMethodName }}扫码支付</div>
            <img class="qr-image" :src="qrCodeDataUrl" alt="QR" />
          </div>

          <div class="pay-right">
            <div class="pay-methods">
              <div class="methods-title">选择支付方式</div>
              <label v-for="method in payMethods" :key="method.key" class="method-item">
                <input type="radio" name="payMethod" :value="method.key" v-model="selectedPayMethod" />
                <span class="method-name">{{ method.name }}</span>
              </label>
            </div>

            <div class="pay-actions">
              <div class="pay-total">合计应付：<span class="pay-total-amount">¥ {{ selectedPlan.price }}</span></div>
              <button class="confirm-btn" :disabled="!selectedPayMethod" @click="confirmPay">确认支付</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { childEnglishApi } from '@/api/childEnglishApi';

export default {
  name: 'VipPage',
  data() {
    return {
      tabs: [
        { key: 'month', label: '月卡' },
        { key: 'season', label: '季卡' },
        { key: 'year', label: '年卡' }
      ],
      plans: [
        {
          key: 'month',
          name: '月卡',
          price: 38,
          days: 30,
          priceLabel: '38/月',
          rights: [
            '家长端学习报告：更详细的数据展示',
            '学习计划：更多可创建/调整次数',
            '专属服务：优先响应咨询',
            '推荐更多简单绘本',
            '推荐更多音频'
          ]
        },
        {
          key: 'season',
          name: '季卡',
          price: 88,
          days: 90,
          priceLabel: '88/季度',
          rights: [
            '包含月卡全部权益',
            '学习报告：历史趋势对比与导出',
            '学习资源：解锁更多内容推荐',
            '推荐更多中等难度绘本',
            '更多单词游戏'
          ]
        },
        {
          key: 'year',
          name: '年卡',
          price: 188,
          days: 365,
          priceLabel: '188/年',
          rights: [
            '包含季卡全部权益',
            '专属权益：年度学习总结报告',
            '专属服务：VIP专属客服通道',
            '推荐更多困难绘本',
            '对应部分得到更多星星（用于排名）'
          ]
        }
      ],
      selectedPlanKey: 'month',
      selectedPayMethod: 'wechat',
      payMethods: [
        { key: 'wechat', name: '微信支付' },
        { key: 'alipay', name: '支付宝' },
        { key: 'bank', name: '银行卡' }
      ]
    };
  },
  computed: {
    selectedPlan() {
      const plan = this.plans.find(p => p.key === this.selectedPlanKey);
      const fallback = this.plans[0];
      const p = plan || fallback;
      return {
        ...p,
        dailyPrice: (p.price || 0) / (p.days || 1)
      };
    },
    currentPayMethodName() {
      const m = this.payMethods.find(x => x.key === this.selectedPayMethod);
      return m ? m.name : '';
    },
    qrCodeDataUrl() {
      const method = this.currentPayMethodName || '支付';
      const amount = this.selectedPlan ? this.selectedPlan.price : '';
      const text = `${method} ¥${amount}`;
      const svg = `<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="260" height="260" viewBox="0 0 260 260">
  <rect width="260" height="260" fill="#fff"/>
  <rect x="18" y="18" width="64" height="64" fill="#111"/>
  <rect x="26" y="26" width="48" height="48" fill="#fff"/>
  <rect x="34" y="34" width="32" height="32" fill="#111"/>

  <rect x="178" y="18" width="64" height="64" fill="#111"/>
  <rect x="186" y="26" width="48" height="48" fill="#fff"/>
  <rect x="194" y="34" width="32" height="32" fill="#111"/>

  <rect x="18" y="178" width="64" height="64" fill="#111"/>
  <rect x="26" y="186" width="48" height="48" fill="#fff"/>
  <rect x="34" y="194" width="32" height="32" fill="#111"/>

  <g fill="#111">
    <rect x="108" y="30" width="10" height="10"/>
    <rect x="128" y="46" width="10" height="10"/>
    <rect x="146" y="30" width="10" height="10"/>
    <rect x="108" y="74" width="10" height="10"/>
    <rect x="126" y="92" width="10" height="10"/>
    <rect x="146" y="74" width="10" height="10"/>

    <rect x="92" y="124" width="10" height="10"/>
    <rect x="110" y="142" width="10" height="10"/>
    <rect x="128" y="124" width="10" height="10"/>
    <rect x="146" y="142" width="10" height="10"/>
    <rect x="164" y="124" width="10" height="10"/>
    <rect x="182" y="142" width="10" height="10"/>
    <rect x="200" y="124" width="10" height="10"/>

    <rect x="104" y="190" width="10" height="10"/>
    <rect x="122" y="208" width="10" height="10"/>
    <rect x="140" y="190" width="10" height="10"/>
    <rect x="158" y="208" width="10" height="10"/>
  </g>

  <text x="130" y="252" text-anchor="middle" font-size="12" fill="#555" font-family="Arial, sans-serif">${text}</text>
</svg>`;
      return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`;
    }
  },
  methods: {
    goBack() {
      this.$router.back();
    },
    selectPlan(key) {
      this.selectedPlanKey = key;
    },
    formatMoney(num) {
      if (num === null || num === undefined) return '0.00';
      const n = Number(num);
      if (Number.isNaN(n)) return '0.00';
      return n.toFixed(2);
    },
    async confirmPay() {
      if (!this.selectedPayMethod) return;
      try {
        const raw = sessionStorage.getItem('user');
        if (raw) {
          const u = JSON.parse(raw);
          u.isVip = true;
          sessionStorage.setItem('user', JSON.stringify(u));

          const key = 'vip_parents';
          let vipList = [];
          try {
            vipList = JSON.parse(localStorage.getItem(key) || '[]');
          } catch (e) {
            vipList = [];
          }

          if (u.username && !vipList.includes(u.username)) {
            vipList.push(u.username);
          }
          localStorage.setItem(key, JSON.stringify(vipList));

          try {
            const res = await childEnglishApi.getParentChildren();
            const children = Array.isArray(res?.data) ? res.data : (res?.data?.children || []);
            const usernames = children.map(c => c?.username).filter(Boolean);

            const childKey = 'vip_children';
            let existing = [];
            try {
              existing = JSON.parse(localStorage.getItem(childKey) || '[]');
            } catch (e) {
              existing = [];
            }
            const merged = [...new Set([...(existing || []), ...usernames])];
            localStorage.setItem(childKey, JSON.stringify(merged));
          } catch (e) {
            // ignore
          }
        }
      } catch (e) {
        // ignore
      }
      alert('支付功能为演示UI：已提交支付请求');
    }
  }
};
</script>

<style scoped>
.vip-page {
  min-height: 100vh;
  padding: 18px 20px 32px;
  background: linear-gradient(135deg, #6c5ce7, #a29bfe);
  display: flex;
  flex-direction: column;
}

.vip-header {
  display: grid;
  grid-template-columns: 90px 1fr 90px;
  align-items: center;
  margin-bottom: 10px;
}

.title {
  margin: 0;
  text-align: center;
  color: #fff;
  font-size: 22px;
  font-weight: 800;
}

.subtitle {
  text-align: center;
  margin: 0 0 18px;
  color: rgba(255, 255, 255, 0.9);
}

.tab-bar {
  width: 100%;
  max-width: 1100px;
  margin: 0 auto 14px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.tab-btn {
  padding: 12px 10px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.35);
  background: rgba(255, 255, 255, 0.14);
  color: rgba(255, 255, 255, 0.92);
  font-weight: 900;
  cursor: pointer;
}

.tab-btn.active {
  background: rgba(255, 255, 255, 0.92);
  color: #6c5ce7;
  border-color: rgba(255, 255, 255, 0.92);
}

.content {
  width: 100%;
  max-width: 1100px;
  margin: 0 auto;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 18px;
  padding: 18px;
  box-shadow: 0 12px 35px rgba(0, 0, 0, 0.18);
}

.section-title {
  font-weight: 900;
  color: #2d3436;
  font-size: 16px;
  margin-bottom: 12px;
}

.price-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.price-card {
  border-radius: 16px;
  padding: 14px 14px 12px;
  border: 2px solid rgba(108, 92, 231, 0.2);
  background: linear-gradient(180deg, rgba(108, 92, 231, 0.06), rgba(255, 255, 255, 1));
  cursor: pointer;
}

.price-card.active {
  border-color: rgba(108, 92, 231, 0.75);
  box-shadow: 0 10px 24px rgba(108, 92, 231, 0.18);
}

.price-card-name {
  font-weight: 900;
  color: #2d3436;
}

.price-card-price {
  margin-top: 6px;
  font-weight: 900;
  font-size: 20px;
  color: #6c5ce7;
}

.price-card-daily {
  margin-top: 6px;
  color: #636e72;
  font-size: 13px;
}

.back-btn {
  width: 90px;
  padding: 8px 10px;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  font-weight: 700;
}

.header-spacer {
  width: 90px;
}

.plans {
  width: 100%;
  max-width: 1100px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(2, minmax(360px, 1fr));
  gap: 20px;
  --plans-gap: 20px;
  align-content: start;
  flex: 1;
}

.plan-card:last-child {
  grid-column: 1 / -1;
  width: calc((100% - var(--plans-gap)) / 2);
  justify-self: center;
}

.plan-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 22px;
  box-shadow: 0 12px 35px rgba(0, 0, 0, 0.18);
  min-height: 240px;
  display: flex;
  flex-direction: column;
}

.plan-top {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 14px;
}

.plan-name {
  font-size: 20px;
  font-weight: 900;
  color: #2d3436;
}

.plan-price {
  font-size: 20px;
  font-weight: 900;
  color: #6c5ce7;
}

.rights {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
  color: #636e72;
  font-size: 15px;
  margin-bottom: 0;
}

.right-item {
  padding-left: 10px;
  position: relative;
}

.right-item:before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #6c5ce7;
}

.pay-summary {
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 14px;
  background: #fafafa;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
}

.label {
  color: #636e72;
  font-size: 14px;
}

.value {
  color: #2d3436;
  font-weight: 800;
}

.value.price {
  color: #6c5ce7;
}

.pay-methods {
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 16px;
}

.pay-panel {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 16px;
  align-items: start;
}

.qr-area {
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 12px;
  background: #fafafa;
}

.qr-title {
  font-weight: 900;
  color: #2d3436;
  margin-bottom: 10px;
}

.qr-image {
  width: 100%;
  max-width: 260px;
  display: block;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #eee;
  padding: 10px;
}

.pay-right {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.methods-title {
  font-weight: 900;
  color: #2d3436;
  margin-bottom: 10px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  color: #2d3436;
}

.method-name {
  font-weight: 700;
}

.pay-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.pay-total {
  font-weight: 900;
  color: #2d3436;
}

.pay-total-amount {
  color: #e74c3c;
  font-size: 22px;
  margin-left: 6px;
}

.cancel-btn {
  padding: 10px 14px;
  border-radius: 12px;
  border: 1px solid #ddd;
  background: #fff;
  cursor: pointer;
  font-weight: 800;
}

.confirm-btn {
  padding: 10px 14px;
  border-radius: 12px;
  border: none;
  background: #27ae60;
  color: #fff;
  cursor: pointer;
  font-weight: 900;
}

.confirm-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .vip-page {
    padding: 18px 14px 30px;
  }

  .tab-bar {
    max-width: 100%;
  }

  .content {
    max-width: 100%;
  }

  .price-cards {
    grid-template-columns: 1fr;
  }

  .pay-panel {
    grid-template-columns: 1fr;
  }

  .pay-actions {
    align-items: stretch;
  }

  .confirm-btn {
    width: 100%;
  }
}
</style>
