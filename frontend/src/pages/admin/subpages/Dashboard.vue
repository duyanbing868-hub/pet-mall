<template>
  <section class="metrics">
    <div class="metric"><span>今日事件</span><strong>{{ data.todayEvents || 0 }}</strong></div>
    <div class="metric"><span>画像用户</span><strong>{{ data.profiles?.length || 0 }}</strong></div>
    <div class="metric"><span>推荐商品</span><strong>{{ data.recommendations?.length || 0 }}</strong></div>
    <div class="metric"><span>总销售额</span><strong>￥{{ money(totalRevenue) }}</strong></div>
  </section>

  <section class="analytics-grid">
    <div class="panel chart-panel">
      <h2>销售趋势</h2>
      <div ref="salesChartRef" class="chart-box"></div>
    </div>
    <div class="panel chart-panel">
      <h2>分类收入</h2>
      <div ref="categoryChartRef" class="chart-box"></div>
    </div>
  </section>

  <section class="analytics-grid">
    <div class="panel chart-panel">
      <h2>用户分层</h2>
      <div ref="segmentChartRef" class="chart-box"></div>
    </div>
    <div class="panel chart-panel">
      <h2>转化漏斗</h2>
      <div ref="funnelChartRef" class="chart-box"></div>
    </div>
  </section>

  <section class="analytics-grid">
    <div class="panel chart-panel">
      <h2>事件类型分布</h2>
      <div ref="eventChartRef" class="chart-box small"></div>
    </div>
    <div class="panel">
      <h2>热销商品排行</h2>
      <table>
        <thead><tr><th>商品</th><th>购买次数</th></tr></thead>
        <tbody>
          <tr v-for="item in data.topPurchasedProducts || []" :key="item.label">
            <td>{{ item.label }}</td>
            <td>{{ item.value }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <section class="analytics-grid">
    <div class="panel">
      <h2>转化漏斗明细</h2>
      <table>
        <thead><tr><th>阶段</th><th>数量</th></tr></thead>
        <tbody>
          <tr v-for="item in data.conversionFunnel || []" :key="item.label">
            <td>{{ item.label }}</td>
            <td>{{ item.value }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="panel">
      <h2>分类收入明细</h2>
      <table>
        <thead><tr><th>分类</th><th>金额</th></tr></thead>
        <tbody>
          <tr v-for="item in data.revenueByCategory || []" :key="item.label">
            <td>{{ item.label }}</td>
            <td>￥{{ money(item.value) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getAnalytics } from '@/api/admin'

const data = ref({})
const salesChartRef = ref(null)
const categoryChartRef = ref(null)
const segmentChartRef = ref(null)
const funnelChartRef = ref(null)
const eventChartRef = ref(null)
let charts = []

const totalRevenue = computed(() => (data.value.revenueByCategory || []).reduce((sum, item) => sum + number(item.value), 0))

function money(value) {
  return number(value).toFixed(2)
}

function number(value) {
  const result = Number(value)
  return Number.isFinite(result) ? result : 0
}

function metricRows(rows) {
  return Array.isArray(rows) ? rows : []
}

function emptyGraphic(show, text = '暂无数据') {
  return show ? {
    type: 'text',
    left: 'center',
    top: 'middle',
    style: { text, fill: '#68736e', fontSize: 14 }
  } : null
}

function initChart(ref) {
  return ref.value ? echarts.init(ref.value) : null
}

function renderCharts() {
  charts.forEach(chart => chart.dispose())
  charts = []

  renderSalesTrend()
  renderCategoryRevenue()
  renderUserSegments()
  renderFunnel()
  renderEvents()
}

function renderSalesTrend() {
  const rows = metricRows(data.value.salesTrend)
  const chart = initChart(salesChartRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 48, right: 24, top: 28, bottom: 38 },
    xAxis: { type: 'category', data: rows.map(item => item.label), boundaryGap: false },
    yAxis: { type: 'value', name: '销售额' },
    series: [{
      name: '销售额',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.12 },
      data: rows.map(item => number(item.value)),
      color: '#2f6f5e'
    }],
    graphic: emptyGraphic(rows.length === 0)
  })
  charts.push(chart)
}

function renderCategoryRevenue() {
  const rows = metricRows(data.value.revenueByCategory)
  const chart = initChart(categoryChartRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: value => `￥${money(value)}` },
    grid: { left: 52, right: 20, top: 24, bottom: 48 },
    xAxis: { type: 'category', data: rows.map(item => item.label), axisLabel: { interval: 0, rotate: rows.length > 5 ? 25 : 0 } },
    yAxis: { type: 'value', name: '金额' },
    series: [{ name: '收入', type: 'bar', barMaxWidth: 34, data: rows.map(item => number(item.value)), color: '#c47a28' }],
    graphic: emptyGraphic(rows.length === 0)
  })
  charts.push(chart)
}

function renderUserSegments() {
  const rows = metricRows(data.value.userSegments)
  const chart = initChart(segmentChartRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      name: '用户数',
      type: 'pie',
      radius: ['38%', '64%'],
      center: ['50%', '44%'],
      data: rows.map(item => ({ name: item.label, value: number(item.value) }))
    }],
    graphic: emptyGraphic(rows.length === 0)
  })
  charts.push(chart)
}

function renderFunnel() {
  const rows = metricRows(data.value.conversionFunnel)
  const chart = initChart(funnelChartRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}' },
    series: [{
      name: '转化漏斗',
      type: 'funnel',
      left: '10%',
      top: 20,
      bottom: 20,
      width: '80%',
      minSize: '20%',
      maxSize: '92%',
      sort: 'none',
      label: { formatter: '{b}: {c}' },
      data: rows.map(item => ({ name: item.label, value: number(item.value) }))
    }],
    graphic: emptyGraphic(rows.length === 0)
  })
  charts.push(chart)
}

function renderEvents() {
  const rows = metricRows(data.value.eventMetrics)
  const chart = initChart(eventChartRef)
  if (!chart) return
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      name: '事件数',
      type: 'pie',
      radius: '62%',
      center: ['50%', '42%'],
      data: rows.map(item => ({ name: eventName(item.label), value: number(item.value) }))
    }],
    graphic: emptyGraphic(rows.length === 0)
  })
  charts.push(chart)
}

function eventName(value) {
  return { PAGE_VIEW: '页面浏览', SEARCH: '搜索', VIEW_PRODUCT: '商品详情', ADD_CART: '加购', PURCHASE: '购买' }[value] || value
}

function resizeCharts() {
  charts.forEach(chart => chart.resize())
}

async function load() {
  data.value = await getAnalytics()
  await nextTick()
  renderCharts()
}

onMounted(async () => {
  await load()
  window.addEventListener('resize', resizeCharts)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeCharts)
  charts.forEach(chart => chart.dispose())
  charts = []
})
</script>
