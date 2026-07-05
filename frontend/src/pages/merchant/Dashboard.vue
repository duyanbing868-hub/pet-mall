<template>
  <TabBar />
  <main class="page">
    <div class="toolbar">
      <router-link class="button secondary" to="/home">返回首页</router-link>
      <span class="brand-text">商家后台</span>
      <button type="button" @click="resetForm">上架商品</button>
    </div>

    <section class="panel">
      <h2>入驻状态</h2>
      <p>当前状态：<strong>{{ reviewStatus || '待完善' }}</strong></p>
      <p class="muted">通过审核后可管理商品和处理订单。</p>
    </section>

    <section class="panel">
      <h2>{{ form.id ? '编辑商品' : '上架商品' }}</h2>
      <form class="checkout-form" @submit.prevent="save">
        <div class="form-grid">
          <label class="form-row">名称<input v-model="form.name" /></label>
          <label class="form-row">分类
            <select v-model="form.category">
              <option>宠物食品</option>
              <option>清洁用品</option>
              <option>户外用品</option>
              <option>衣饰用品</option>
              <option>智能用品</option>
            </select>
          </label>
          <label class="form-row">价格<input v-model.number="form.price" type="number" min="0" step="0.01" /></label>
          <label class="form-row">库存<input v-model.number="form.stock" type="number" min="1" /></label>
          <label class="form-row full">商品图片
            <input type="file" accept="image/*" @change="uploadImage" />
            <span class="muted">点击“选择文件”从本机上传商品图片；不选择则使用当前图片或默认图。</span>
          </label>
          <input v-model="form.imageUrl" type="hidden" />
          <div class="form-row full" v-if="previewImage">
            <span>当前图片</span>
            <img class="image-preview" :src="previewImage" alt="当前商品图" />
          </div>
          <label class="form-row full">描述<textarea v-model="form.description" /></label>
        </div>
        <div class="toolbar">
          <button type="submit">{{ form.id ? '保存修改' : '提交上架' }}</button>
          <span v-if="uploading" class="muted">图片上传中...</span>
        </div>
      </form>
    </section>

    <section class="panel">
      <h2>我的商品</h2>
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>分类</th>
            <th>价格</th>
            <th>库存</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in products" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.category }}</td>
            <td>￥{{ money(row.price) }}</td>
            <td>{{ row.stock }}</td>
            <td>{{ statusText(row.status) }}</td>
            <td>
              <button class="secondary" type="button" @click="edit(row)">编辑</button>
              <button class="warning" type="button" @click="setStatus(row)">{{ row.status === 'ON_SALE' ? '下架' : '上架' }}</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="panel">
      <h2>商品订单</h2>
      <table>
        <thead>
          <tr>
            <th>订单号</th>
            <th>客户</th>
            <th>商品</th>
            <th>金额</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in orders" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.customerName }}</td>
            <td>{{ row.productName }}</td>
            <td>￥{{ money(row.totalAmount) }}</td>
            <td>{{ orderStatus(row.status) }}</td>
            <td><button v-if="row.status === 'CREATED'" type="button" @click="ship(row)">发货</button></td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantDashboard, saveMerchantProduct, shipOrder, updateProductStatus, uploadMerchantProductImage } from '@/api/merchant'
import TabBar from '@/components/home/TabBar.vue'

const products = ref([])
const orders = ref([])
const reviewStatus = ref('')
const uploading = ref(false)
const localPreviewUrl = ref('')
const form = reactive({ id: '', name: '', category: '宠物食品', price: 99, stock: 20, imageUrl: '/images/pet-default.svg', description: '适合宠物日常使用的优选商品。' })
const previewImage = computed(() => localPreviewUrl.value || form.imageUrl)

function money(value) {
  return Number(value || 0).toFixed(2)
}

function statusText(status) {
  return { ON_SALE: '上架', OFF_SALE: '下架' }[status] || status
}

function orderStatus(status) {
  return { CREATED: '待发货', SHIPPED: '已发货', CANCELLED: '已取消' }[status] || status
}

async function load() {
  const data = await getMerchantDashboard()
  products.value = data.products || []
  orders.value = data.orders || []
  reviewStatus.value = data.reviewStatus
}

function edit(row) {
  clearLocalPreview()
  Object.assign(form, row)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function resetForm() {
  clearLocalPreview()
  Object.assign(form, { id: '', name: '', category: '宠物食品', price: 99, stock: 20, imageUrl: '/images/pet-default.svg', description: '适合宠物日常使用的优选商品。' })
}

async function uploadImage(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    event.target.value = ''
    return
  }
  setLocalPreview(file)
  uploading.value = true
  try {
    const data = await uploadMerchantProductImage(file)
    form.imageUrl = data.imageUrl
    clearLocalPreview()
    ElMessage.success('图片上传成功')
  } finally {
    uploading.value = false
    event.target.value = ''
  }
}

function setLocalPreview(file) {
  clearLocalPreview()
  localPreviewUrl.value = URL.createObjectURL(file)
}

function clearLocalPreview() {
  if (localPreviewUrl.value) {
    URL.revokeObjectURL(localPreviewUrl.value)
    localPreviewUrl.value = ''
  }
}

async function save() {
  if (uploading.value) {
    ElMessage.warning('图片还在上传，请稍后保存')
    return
  }
  const payload = { ...form }
  if (!payload.id) delete payload.id
  await saveMerchantProduct(payload)
  ElMessage.success('保存成功')
  resetForm()
  await load()
}

async function setStatus(row) {
  await updateProductStatus({ id: row.id, status: row.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE' })
  await load()
}

async function ship(row) {
  await shipOrder({ id: row.id })
  ElMessage.success('订单已发货')
  await load()
}

onMounted(load)
</script>

