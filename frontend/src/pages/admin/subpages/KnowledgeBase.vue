<template>
  <section class="section-title">
    <div>
      <h2>AI 服务配置</h2>
      <p class="muted">配置长期保存到数据库，用户端和商家端智能客服都会使用这里的 API、RAG、工具调用和语音识别设置。</p>
    </div>
    <div class="toolbar">
      <button type="button" @click="save">保存配置</button>
      <button class="secondary" type="button" @click="load">刷新</button>
      <button class="secondary" type="button" @click="test">测试连接</button>
    </div>
  </section>

  <section v-if="testResult" class="alert" :class="testResult.status === 'ok' ? 'success' : 'error'">
    {{ testResult.message || testResult.response || '测试完成' }}
  </section>

  <div class="ai-config-grid">
    <section class="panel">
      <h2>基础服务</h2>
      <p class="muted">兼容 OpenAI 协议的服务均可填写，API Key 不会写死在代码里。</p>
      <form class="checkout-form">
        <label class="form-row">API Key
          <input v-model="form.apiKey" type="password" autocomplete="off" placeholder="后台已保存会显示掩码，重新填写才会覆盖" />
        </label>
        <label class="form-row">Base URL
          <input v-model="form.baseUrl" placeholder="https://api.example.com/v1" />
        </label>
        <label class="form-row">对话模型 Chat Model
          <input v-model="form.chatModel" placeholder="gpt-4o-mini / deepseek-ai/DeepSeek-V3" />
        </label>
      </form>
    </section>

    <section class="panel">
      <h2>生成参数</h2>
      <p class="muted">控制客服回答风格和单次输出长度。</p>
      <div class="form-grid">
        <label class="form-row">Temperature
          <input v-model="form.temperature" type="number" min="0" max="2" step="0.1" />
        </label>
        <label class="form-row">Max Tokens
          <input v-model="form.maxTokens" type="number" min="64" step="1" />
        </label>
      </div>
      <label class="form-row">系统提示词
        <textarea v-model="form.systemPrompt" />
      </label>
    </section>

    <section class="panel">
      <h2>RAG 知识库</h2>
      <p class="muted">启用后客服会先检索宠物商城知识库，再把相关内容作为上下文提供给模型。</p>
      <div class="form-grid">
        <label class="form-row">RAG 检索
          <select v-model="form.ragEnabled">
            <option value="true">启用</option>
            <option value="false">禁用</option>
          </select>
        </label>
        <label class="form-row">Top K
          <input v-model="form.ragTopK" type="number" min="1" max="8" step="1" />
        </label>
      </div>
      <label class="form-row">Embedding Model
        <input v-model="form.embeddingModel" placeholder="BAAI/bge-large-zh-v1.5，可留空使用关键词检索" />
      </label>
    </section>

    <section class="panel">
      <h2>工具调用</h2>
      <p class="muted">启用后模型可按需调用后端工具查询商品和知识库，再组织最终回答。</p>
      <label class="form-row">Tool Call
        <select v-model="form.toolCallEnabled">
          <option value="true">启用</option>
          <option value="false">禁用</option>
        </select>
      </label>
      <div class="tool-list">
        <span class="tag-chip primary">search_products 商品搜索</span>
        <span class="tag-chip success">search_knowledge 知识库检索</span>
      </div>
    </section>

    <section class="panel full">
      <h2>语音识别 ASR</h2>
      <p class="muted">启用后，用户和商家客服浮窗可通过麦克风录音，识别文字会回填到输入框后继续发送。</p>
      <div class="form-grid">
        <label class="form-row">语音识别
          <select v-model="form.asrEnabled">
            <option value="false">禁用</option>
            <option value="true">启用</option>
          </select>
        </label>
        <label class="form-row">ASR Model
          <input v-model="form.asrModel" list="asr-model-options" placeholder="FunAudioLLM/SenseVoiceSmall" />
          <datalist id="asr-model-options">
            <option value="FunAudioLLM/SenseVoiceSmall" />
            <option value="whisper-1" />
            <option value="TeleAI/TeleSpeechASR" />
          </datalist>
        </label>
      </div>
    </section>
  </div>

  <section class="panel">
    <div class="section-title">
      <div>
        <h2>宠物商城知识库</h2>
        <p class="muted">RAG 与工具调用会使用这些知识条目回答订单、售后、商家经营和商品选择问题。</p>
      </div>
      <div class="toolbar">
        <span class="tag-chip">共 {{ knowledge.length }} 条</span>
        <button class="secondary" type="button" @click="resetKnowledgeForm">新增知识</button>
      </div>
    </div>

    <form class="knowledge-form" @submit.prevent="saveKnowledgeItem">
      <div class="form-grid">
        <label class="form-row">标题
          <input v-model="knowledgeForm.title" placeholder="例如：宠物食品选购建议" />
        </label>
        <label class="form-row">分类
          <select v-model="knowledgeForm.category">
            <option value="通用说明">通用说明</option>
            <option value="商品导购">商品导购</option>
            <option value="订单售后">订单售后</option>
            <option value="商家运营">商家运营</option>
            <option value="后台管理">后台管理</option>
          </select>
        </label>
      </div>
      <label class="form-row">内容
        <textarea v-model="knowledgeForm.content" placeholder="填写客服回答可参考的知识内容" />
      </label>
      <div class="toolbar">
        <label class="inline-check">
          <input v-model="knowledgeForm.enabled" type="checkbox" />
          启用
        </label>
        <button type="submit">{{ knowledgeForm.id ? '保存修改' : '新增知识' }}</button>
        <button class="secondary" type="button" @click="resetKnowledgeForm">清空</button>
      </div>
    </form>

    <table>
      <thead>
        <tr>
          <th>标题</th>
          <th>分类</th>
          <th>状态</th>
          <th>内容</th>
          <th class="knowledge-actions-col">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in knowledge" :key="row.id || row.title">
          <td>{{ row.title }}</td>
          <td>{{ categoryLabel(row.category) }}</td>
          <td><span class="tag-chip" :class="row.enabled ? 'success' : 'danger'">{{ row.enabled ? '启用' : '停用' }}</span></td>
          <td>{{ row.content }}</td>
          <td class="knowledge-actions-cell">
            <button class="secondary" type="button" @click="editKnowledge(row)">编辑</button>
            <button class="danger" type="button" @click="removeKnowledge(row)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteKnowledge, getAiConfig, saveAiConfig, saveKnowledge, testAiConfig } from '@/api/admin'

const form = reactive({
  apiKey: '',
  baseUrl: '',
  chatModel: '',
  systemPrompt: '',
  temperature: '0.7',
  maxTokens: '800',
  embeddingModel: '',
  asrModel: 'FunAudioLLM/SenseVoiceSmall',
  toolCallEnabled: 'true',
  ragEnabled: 'true',
  ragTopK: '4',
  asrEnabled: 'false'
})
const knowledge = ref([])
const testResult = ref(null)
const knowledgeForm = reactive({ id: null, title: '', category: '通用说明', content: '', enabled: true })

async function load() {
  const data = await getAiConfig()
  const config = data.config || {}
  Object.assign(form, {
    apiKey: config.api_key || '',
    baseUrl: config.base_url || '',
    chatModel: config.chat_model || '',
    systemPrompt: config.system_prompt || '',
    temperature: config.temperature || '0.7',
    maxTokens: config.max_tokens || '800',
    embeddingModel: config.embedding_model || '',
    asrModel: normalizeAsrModel(config.asr_model),
    toolCallEnabled: config.tool_call_enabled || 'true',
    ragEnabled: config.rag_enabled || 'true',
    ragTopK: config.rag_top_k || '4',
    asrEnabled: config.asr_enabled || 'false'
  })
  knowledge.value = data.knowledgeList || []
}

async function save() {
  const payload = { ...form }
  if (payload.apiKey && payload.apiKey.includes('*')) {
    delete payload.apiKey
  }
  await saveAiConfig(payload)
  ElMessage.success('AI 配置已保存')
  await load()
}

async function test() {
  testResult.value = await testAiConfig()
  if (testResult.value.status === 'ok') {
    ElMessage.success('AI 连接测试成功')
  } else {
    ElMessage.error('AI 连接测试失败')
  }
}

async function saveKnowledgeItem() {
  await saveKnowledge({
    id: knowledgeForm.id,
    title: knowledgeForm.title,
    category: knowledgeForm.category,
    content: knowledgeForm.content,
    enabled: knowledgeForm.enabled
  })
  ElMessage.success('知识库内容已保存')
  resetKnowledgeForm()
  await load()
}

function editKnowledge(row) {
  Object.assign(knowledgeForm, {
    id: row.id,
    title: row.title || '',
    category: normalizeCategory(row.category),
    content: row.content || '',
    enabled: row.enabled !== false
  })
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function removeKnowledge(row) {
  if (!window.confirm(`确定删除“${row.title}”吗？删除后不会再参与 RAG 检索。`)) {
    return
  }
  await deleteKnowledge({ id: row.id })
  ElMessage.success('知识库内容已删除')
  if (knowledgeForm.id === row.id) {
    resetKnowledgeForm()
  }
  await load()
}

function resetKnowledgeForm() {
  Object.assign(knowledgeForm, { id: null, title: '', category: '通用说明', content: '', enabled: true })
}

function categoryLabel(category) {
  return normalizeCategory(category)
}

function normalizeCategory(category) {
  const map = {
    general: '通用说明',
    product: '商品导购',
    order: '订单售后',
    service: '订单售后',
    merchant: '商家运营',
    admin: '后台管理'
  }
  return map[category] || category || '通用说明'
}

function normalizeAsrModel(model) {
  return model || 'FunAudioLLM/SenseVoiceSmall'
}

onMounted(load)
</script>
