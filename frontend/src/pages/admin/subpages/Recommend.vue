<template>
  <section class="panel">
    <div class="section-title">
      <div>
        <h2>智能推荐算法</h2>
        <p class="muted">参考智能营销系统的推荐管理，支持综合推荐和多策略对比，便于观察不同算法召回结果。</p>
      </div>
      <button type="button" @click="loadAll">生成推荐</button>
    </div>
    <div class="toolbar">
      <label>用户 ID <input v-model.number="customerId" type="number" min="1" /></label>
      <label>推荐数量 <input v-model.number="topN" type="number" min="1" max="20" /></label>
      <button class="secondary" type="button" @click="loadStrategies">对比各策略</button>
    </div>
  </section>

  <section class="panel">
    <h2>综合推荐结果</h2>
    <table>
      <thead>
        <tr>
          <th>商品</th>
          <th>分类</th>
          <th>价格</th>
          <th>策略</th>
          <th>推荐指数</th>
          <th>推荐原因</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in mixedRows" :key="row.id || row.name">
          <td>{{ row.name }}</td>
          <td>{{ row.category }}</td>
          <td>￥{{ money(row.price) }}</td>
          <td><span class="tag-chip primary">{{ row.strategyName || '综合推荐' }}</span></td>
          <td>{{ score(row) }}</td>
          <td>{{ row.recommendReason || row.reason }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="strategy-grid">
    <div v-for="strategy in strategyCards" :key="strategy.key" class="panel strategy-panel">
      <div class="strategy-head">
        <h2>{{ strategy.label }}</h2>
        <span class="tag-chip">{{ strategy.weight }}</span>
      </div>
      <p class="muted">{{ strategy.description }}</p>
      <div v-if="!strategy.items.length" class="alert">暂无推荐结果</div>
      <table v-else>
        <thead>
          <tr>
            <th>商品</th>
            <th>指数</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in strategy.items" :key="`${strategy.key}-${item.id}`">
            <td>
              <strong>{{ item.name }}</strong>
              <p class="muted">{{ item.category }} / ￥{{ money(item.price) }}</p>
              <p class="muted">{{ item.recommendReason || item.reason }}</p>
            </td>
            <td>{{ score(item) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAnalytics, getRecommendStrategies } from '@/api/admin'

const customerId = ref(1)
const topN = ref(8)
const mixedRows = ref([])
const strategies = ref({})

const strategyMeta = [
  { key: 'mixed', label: '综合推荐', weight: '动态加权', description: '综合用户画像、行为强度、销量热度和新品时间，作为最终推荐结果。' },
  { key: 'profile', label: '画像偏好策略', weight: '偏好品类', description: '优先推荐命中用户偏好品类的商品，适合画像较完整的用户。' },
  { key: 'behavior', label: '行为协同策略', weight: '浏览/加购/购买', description: '根据用户近期浏览、加购、购买行为，推荐相同商品或相近品类商品。' },
  { key: 'hot', label: '热门兜底策略', weight: '销量+互动', description: '根据平台销量和行为热度推荐，适合冷启动或画像不足用户。' }
]

const strategyCards = computed(() => strategyMeta.map(meta => ({
  ...meta,
  items: Array.isArray(strategies.value[meta.key]) ? strategies.value[meta.key] : []
})))

function money(value) {
  return Number(value || 0).toFixed(2)
}

function score(row) {
  return Number(row.recommendScore || row.score || 0).toFixed(1)
}

async function loadMixed() {
  const data = await getAnalytics({ recommendCustomerId: customerId.value })
  mixedRows.value = (data.recommendations || []).slice(0, topN.value)
}

async function loadStrategies() {
  strategies.value = await getRecommendStrategies({ customerId: customerId.value, topN: topN.value })
  if (!mixedRows.value.length && Array.isArray(strategies.value.mixed)) {
    mixedRows.value = strategies.value.mixed
  }
}

async function loadAll() {
  await loadMixed()
  await loadStrategies()
}

onMounted(loadAll)
</script>
