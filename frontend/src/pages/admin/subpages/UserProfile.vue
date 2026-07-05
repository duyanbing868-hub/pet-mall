<template>
  <section class="panel">
    <div class="section-title">
      <div>
        <h2>用户画像系统</h2>
        <p class="muted">参考智能营销系统的画像维度，展示消费频次、消费能力、偏好品类、活跃时间和 RFM 分层。</p>
      </div>
      <button type="button" @click="load">刷新画像</button>
    </div>

    <section class="metrics profile-metrics">
      <div class="metric"><span>画像用户</span><strong>{{ profiles.length }}</strong></div>
      <div class="metric"><span>重要价值用户</span><strong>{{ highValueCount }}</strong></div>
      <div class="metric"><span>平均消费</span><strong>￥{{ money(avgAmount) }}</strong></div>
      <div class="metric"><span>热门偏好</span><strong>{{ topCategory }}</strong></div>
    </section>

    <div class="toolbar">
      <label>用户关键词 <input v-model="keyword" placeholder="用户名 / 分类 / 分层" /></label>
      <label>RFM 分层
        <select v-model="clusterFilter">
          <option value="">全部</option>
          <option v-for="item in clusters" :key="item" :value="item">{{ item }}</option>
        </select>
      </label>
    </div>
  </section>

  <section class="panel">
    <h2>用户标签</h2>
    <table>
      <thead>
        <tr>
          <th>用户</th>
          <th>标签</th>
          <th>消费频次</th>
          <th>消费能力</th>
          <th>偏好品类</th>
          <th>活跃时间</th>
          <th>最近活跃</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in filteredProfiles" :key="row.customerId || row.customerName">
          <td>
            <strong>{{ row.customerName }}</strong>
            <p class="muted">ID: {{ row.customerId }}</p>
          </td>
          <td>
            <span class="tag-chip warning">频率: {{ frequencyLabel(row) }}</span>
            <span class="tag-chip danger">消费: {{ row.spendingLevel || '-' }}</span>
            <span class="tag-chip success">时段: {{ activeTimeLabel(row) }}</span>
            <span class="tag-chip">偏好: {{ row.favoriteCategory || '-' }}</span>
            <span class="tag-chip primary">分层: {{ row.rfmCluster || row.segmentName || '-' }}</span>
          </td>
          <td>{{ frequencyLabel(row) }}</td>
          <td>￥{{ money(row.totalAmount) }} / {{ row.spendingLevel || '-' }}</td>
          <td>{{ row.favoriteCategory || '-' }}</td>
          <td>{{ activeTimeLabel(row) }}</td>
          <td>{{ formatDate(row.lastActiveAt) }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="panel">
    <h2>RFM 分析</h2>
    <table>
      <thead>
        <tr>
          <th>用户</th>
          <th>最近消费 R</th>
          <th>消费频率 F</th>
          <th>消费金额 M</th>
          <th>RFM 分层</th>
          <th>RFM 对比</th>
          <th>行为概览</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in filteredProfiles" :key="`rfm-${row.customerId || row.customerName}`">
          <td>{{ row.customerName }}</td>
          <td>{{ rfmValue(row, 'R') }}</td>
          <td>{{ rfmValue(row, 'F') }}</td>
          <td>{{ rfmValue(row, 'M') }}</td>
          <td><span class="tag-chip primary">{{ row.rfmCluster || row.segmentName || '-' }}</span></td>
          <td>
            <div class="rfm-bars">
              <div class="rfm-bar-row"><span>R</span><i><b :style="{ width: rfmPercent(row, 'R') + '%' }"></b></i><em>{{ rfmValue(row, 'R') }}</em></div>
              <div class="rfm-bar-row"><span>F</span><i><b :style="{ width: rfmPercent(row, 'F') + '%' }"></b></i><em>{{ rfmValue(row, 'F') }}</em></div>
              <div class="rfm-bar-row"><span>M</span><i><b :style="{ width: rfmPercent(row, 'M') + '%' }"></b></i><em>{{ rfmValue(row, 'M') }}</em></div>
            </div>
          </td>
          <td>浏览 {{ row.browseCount || 0 }} 次 / 加购 {{ row.cartCount || 0 }} 次 / 下单 {{ row.orderCount || 0 }} 单</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAnalytics } from '@/api/admin'

const profiles = ref([])
const keyword = ref('')
const clusterFilter = ref('')

const filteredProfiles = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  return profiles.value.filter(row => {
    const cluster = row.rfmCluster || row.segmentName || ''
    const text = [row.customerName, row.favoriteCategory, row.spendingLevel, row.consumptionFrequency, row.timePreference, cluster]
      .filter(Boolean)
      .join(' ')
      .toLowerCase()
    return (!key || text.includes(key)) && (!clusterFilter.value || cluster === clusterFilter.value)
  })
})

const clusters = computed(() => Array.from(new Set(profiles.value.map(row => row.rfmCluster || row.segmentName).filter(Boolean))))
const highValueCount = computed(() => profiles.value.filter(row => (row.rfmCluster || row.segmentName) === '重要价值用户').length)
const avgAmount = computed(() => {
  if (!profiles.value.length) return 0
  return profiles.value.reduce((sum, row) => sum + Number(row.totalAmount || 0), 0) / profiles.value.length
})
const topCategory = computed(() => {
  const counts = new Map()
  profiles.value.forEach(row => {
    const key = row.favoriteCategory || '未知'
    counts.set(key, (counts.get(key) || 0) + 1)
  })
  return Array.from(counts.entries()).sort((a, b) => b[1] - a[1])[0]?.[0] || '-'
})

function money(value) {
  return Number(value || 0).toFixed(2)
}

function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

function frequencyLabel(row) {
  const count = Number(row.orderCount || 0)
  return `${row.consumptionFrequency || '暂无消费'}（累计 ${count} 单）`
}

function activeTimeLabel(row) {
  const preference = row.timePreference || '暂无行为'
  const count = Number(row.activeTimeCount || 0)
  const hour = Number(row.activeHour)
  const range = timeRange(preference, Number.isNaN(hour) ? null : hour)
  return `${preference}${range ? `（${range}，${count}次）` : `（${count}次）`}`
}

function timeRange(preference, hour) {
  if (preference === '上午活跃') return '06:00-11:59'
  if (preference === '下午活跃') return '12:00-17:59'
  if (preference === '夜间活跃') return '18:00-23:59'
  if (preference === '凌晨活跃') return '00:00-05:59'
  if (hour !== null && hour !== undefined) return `${String(hour).padStart(2, '0')}:00-${String(hour).padStart(2, '0')}:59`
  return ''
}

function rfmValue(row, field) {
  if (field === 'R') return row.recencyDays >= 999 ? '暂无消费' : `${row.recencyDays || 0}天`
  if (field === 'F') return `${row.orderCount || 0}次`
  return `￥${money(row.totalAmount)}`
}

const rfmRange = computed(() => {
  const list = filteredProfiles.value.length ? filteredProfiles.value : profiles.value
  const values = {
    R: list.map(row => Number(row.recencyDays || 999)).filter(value => value < 999),
    F: list.map(row => Number(row.orderCount || 0)),
    M: list.map(row => Number(row.totalAmount || 0))
  }
  return Object.fromEntries(Object.entries(values).map(([key, arr]) => {
    if (!arr.length) return [key, { min: 0, max: 0 }]
    return [key, { min: Math.min(...arr), max: Math.max(...arr) }]
  }))
})

function rfmPercent(row, field) {
  const range = rfmRange.value[field] || { min: 0, max: 0 }
  const max = Number(range.max || 0)
  const min = Number(range.min || 0)
  const raw = field === 'R'
    ? Number(row.recencyDays || 999)
    : field === 'F'
      ? Number(row.orderCount || 0)
      : Number(row.totalAmount || 0)
  if (field === 'R' && raw >= 999) return 0
  if (max === min) return raw > 0 && raw < 999 ? 100 : 0
  const percent = field === 'R'
    ? ((max - raw) / (max - min)) * 100
    : ((raw - min) / (max - min)) * 100
  return Math.max(0, Math.min(100, Math.round(percent)))
}

async function load() {
  profiles.value = (await getAnalytics()).profiles || []
}

onMounted(load)
</script>
