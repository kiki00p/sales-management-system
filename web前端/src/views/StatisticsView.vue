<template>
  <div class="statistics-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-decor decor-1"></div>
      <div class="banner-decor decor-2"></div>
      <div class="banner-decor decor-3"></div>

      <div class="welcome-left">
        <h2>{{ greeting }}，{{ username }}！</h2>
        <p>欢迎使用商品销售管理系统 · 今天是 {{ today }}</p>
      </div>

      <div class="welcome-right">
        <div class="ws-item">
          <div class="ws-num">{{ stats.totalOrders }}</div>
          <div class="ws-label">订单总数</div>
        </div>
        <div class="ws-divider"></div>
        <div class="ws-item">
          <div class="ws-num">{{ stats.totalCustomers }}</div>
          <div class="ws-label">客户总数</div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card" data-icon="¥">
        <div class="stat-icon total">¥</div>
        <div class="stat-info">
          <div class="stat-value value-total">{{ formatMoney(stats.totalAmount) }}</div>
          <div class="stat-label">销售总额</div>
        </div>
      </div>
      <div class="stat-card" data-icon="#">
        <div class="stat-icon orders">#</div>
        <div class="stat-info">
          <div class="stat-value value-green">{{ stats.totalOrders }}</div>
          <div class="stat-label">订单总数</div>
        </div>
      </div>
      <div class="stat-card" data-icon="品">
        <div class="stat-icon products">📦</div>
        <div class="stat-info">
          <div class="stat-value value-pink">{{ stats.totalProducts }}</div>
          <div class="stat-label">商品销量</div>
        </div>
      </div>
      <div class="stat-card" data-icon="客">
        <div class="stat-icon customers">👥</div>
        <div class="stat-info">
          <div class="stat-value value-orange">{{ stats.totalCustomers }}</div>
          <div class="stat-label">客户数量</div>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-grid">
      <div class="chart-item">
        <h3><span class="dot dot-violet"></span>分类销售统计</h3>
        <div ref="categoryChart" class="chart"></div>
      </div>
      <div class="chart-item">
        <h3><span class="dot dot-blue"></span>每日销售额趋势</h3>
        <div ref="dailyChart" class="chart"></div>
      </div>
      <div class="chart-item">
        <h3><span class="dot dot-pink"></span>热销商品TOP10</h3>
        <div ref="productChart" class="chart"></div>
      </div>
      <div class="chart-item">
        <h3><span class="dot dot-orange"></span>客户消费排行</h3>
        <div ref="customerChart" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

const username = ref(sessionStorage.getItem('username') || '管理员')

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const today = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week[d.getDay()]}`
})

const stats = ref({
  totalAmount: 0,
  totalOrders: 0,
  totalProducts: 0,
  totalCustomers: 0,
  categorySales: [],
  dailySales: [],
  productSales: [],
  customerSales: []
})

const categoryChart = ref(null)
const dailyChart = ref(null)
const productChart = ref(null)
const customerChart = ref(null)

let chartInstances = []

const formatMoney = (value) => {
  if (!value) return '¥0.00'
  return '¥' + Number(value).toFixed(2)
}

const loadData = () => {
  request.get('/statistics/overview').then(res => {
    stats.value = res.data
    renderCharts()
  }).catch(err => {
    console.error('加载统计数据失败:', err)
  })
}

const renderCharts = () => {
  chartInstances.forEach(chart => chart.dispose())
  chartInstances = []

  if (stats.value.categorySales.length > 0) {
    const chart = echarts.init(categoryChart.value)
    chart.setOption({
      color: ['#6366F1', '#8B5CF6', '#EC4899', '#F59E0B', '#10B981', '#3B82F6'],
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data: stats.value.categorySales.map(item => ({
          name: item.categoryName,
          value: Number(item.totalAmount)
        }))
      }]
    })
    chartInstances.push(chart)
  }

  if (stats.value.dailySales.length > 0) {
    const chart = echarts.init(dailyChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: stats.value.dailySales.map(item => item.date)
      },
      yAxis: { type: 'value' },
      series: [{
        name: '销售额',
        type: 'line',
        smooth: true,
        symbolSize: 6,
        lineStyle: { width: 3, color: '#6366F1' },
        itemStyle: { color: '#6366F1' },
        data: stats.value.dailySales.map(item => Number(item.totalAmount)),
        areaStyle: {
          color: {
            type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(99, 102, 241, 0.45)' },
              { offset: 1, color: 'rgba(99, 102, 241, 0.02)' }
            ]
          }
        }
      }]
    })
    chartInstances.push(chart)
  }

  if (stats.value.productSales.length > 0) {
    const chart = echarts.init(productChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'value'
      },
      yAxis: {
        type: 'category',
        data: stats.value.productSales.map(item => item.productName)
      },
      series: [{
        name: '销售额',
        type: 'bar',
        barWidth: 16,
        itemStyle: {
          borderRadius: [0, 8, 8, 0],
          color: {
            type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [
              { offset: 0, color: '#8B5CF6' },
              { offset: 1, color: '#EC4899' }
            ]
          }
        },
        data: stats.value.productSales.map(item => Number(item.totalAmount))
      }]
    })
    chartInstances.push(chart)
  }

  if (stats.value.customerSales.length > 0) {
    const chart = echarts.init(customerChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'value'
      },
      yAxis: {
        type: 'category',
        data: stats.value.customerSales.map(item => item.customerName)
      },
      series: [{
        name: '消费金额',
        type: 'bar',
        barWidth: 16,
        itemStyle: {
          borderRadius: [0, 8, 8, 0],
          color: {
            type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
            colorStops: [
              { offset: 0, color: '#8B5CF6' },
              { offset: 1, color: '#EC4899' }
            ]
          }
        },
        data: stats.value.customerSales.map(item => Number(item.totalAmount))
      }]
    })
    chartInstances.push(chart)
  }
}

const handleResize = () => {
  chartInstances.forEach(chart => chart.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart.dispose())
})
</script>

<style scoped>
.statistics-container {
  padding: 0;
}

/* ========== 欢迎横幅 ========== */
.welcome-banner {
  position: relative;
  overflow: hidden;
  background: linear-gradient(120deg, #4F46E5 0%, #7C3AED 55%, #A855F7 80%, #EC4899 120%);
  border-radius: 16px;
  padding: 28px 32px;
  color: #fff;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 10px 30px rgba(124, 58, 237, 0.28);
}

.banner-decor {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.decor-1 {
  width: 180px;
  height: 180px;
  right: 150px;
  top: -70px;
}

.decor-2 {
  width: 110px;
  height: 110px;
  right: 60px;
  bottom: -40px;
  background: rgba(255, 255, 255, 0.08);
}

.decor-3 {
  width: 50px;
  height: 50px;
  left: 40%;
  bottom: -20px;
  background: rgba(255, 255, 255, 0.06);
}

.welcome-left {
  position: relative;
  z-index: 1;
}

.welcome-left h2 {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.welcome-left p {
  margin-top: 10px;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
}

.welcome-right {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 24px;
}

.ws-item {
  text-align: center;
}

.ws-num {
  font-size: 30px;
  font-weight: 800;
  line-height: 1;
}

.ws-label {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  margin-top: 6px;
}

.ws-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.25);
}

/* ========== 统计卡片 ========== */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  background: white;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 12px rgba(79, 70, 229, 0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card::after {
  content: attr(data-icon);
  position: absolute;
  right: -6px;
  bottom: -22px;
  font-size: 74px;
  font-weight: 800;
  opacity: 0.05;
  color: #1F2937;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 24px rgba(99, 102, 241, 0.18);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: bold;
  flex-shrink: 0;
}

.stat-icon.total {
  background: linear-gradient(135deg, #6366F1 0%, #8B5CF6 100%);
  color: white;
}

.stat-icon.orders {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
}

.stat-icon.products {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon.customers {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-value {
  font-size: 26px;
  font-weight: 800;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

.value-total { color: #6366F1; }
.value-green { color: #10B981; }
.value-pink { color: #EC4899; }
.value-orange { color: #F59E0B; }

/* ========== 图表区 ========== */
.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-item {
  background: white;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(79, 70, 229, 0.08);
}

.chart-item h3 {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #374151;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-item .dot {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  display: inline-block;
}

.dot-violet { background: #8B5CF6; }
.dot-blue { background: #3B82F6; }
.dot-pink { background: #EC4899; }
.dot-orange { background: #F59E0B; }

.chart {
  height: 300px;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  .chart-grid {
    grid-template-columns: 1fr;
  }
  .welcome-right {
    display: none;
  }
}
</style>
