<template>
  <button class="chat-fab" type="button" @click="toggle">智能客服</button>
  <section v-if="open" class="chat-panel">
    <header class="chat-head">
      <strong>宠物商城智能客服</strong>
      <button class="secondary" type="button" @click="closePanel">关闭</button>
    </header>
    <div ref="bodyRef" class="chat-body">
      <div v-for="(item, index) in messages" :key="index" class="chat-msg" :class="item.role">
        {{ item.content }}
        <small v-if="item.source">来源：{{ item.source }}</small>
      </div>
    </div>
    <div class="toolbar chat-quick">
      <button class="secondary" type="button" @click="send('猫砂怎么选？')">猫砂怎么选？</button>
      <button class="secondary" type="button" @click="send('订单可以取消吗？')">订单取消</button>
    </div>
    <form class="chat-input" @submit.prevent="send(input)">
      <input v-model="input" placeholder="输入问题" />
      <button class="secondary" :class="{ recording }" type="button" :disabled="asrLoading" @click="toggleRecording">
        {{ recording ? '停止录音' : (asrLoading ? '识别中' : '麦克风') }}
      </button>
      <button type="submit">发送</button>
    </form>
  </section>
</template>

<script setup>
import { nextTick, ref } from 'vue'
import { chatAsr, chatLatest, chatSend } from '@/api'

const open = ref(false)
const input = ref('')
const sessionId = ref(null)
const messages = ref([])
const bodyRef = ref(null)
const asrLoading = ref(false)
const recording = ref(false)
let recordStream = null
let audioContext = null
let audioSource = null
let audioProcessor = null
let voiceSamples = []
let inputSampleRate = 44100
let recognizeOnStop = true

async function toggle() {
  if (open.value) {
    closePanel()
    return
  }
  open.value = true
  if (open.value && messages.value.length === 0) {
    try {
      const data = await chatLatest()
      sessionId.value = data.session?.id || null
      messages.value = data.messages?.map(item => ({
        role: item.role === 'assistant' ? 'assistant' : 'user',
        content: item.content
      })) || []
    } catch (error) {
      messages.value = []
    }
    if (messages.value.length === 0) {
      messages.value.push({ role: 'assistant', content: '您好，我可以帮您解答商品、订单、商家上架和平台规则问题。' })
    }
  }
}

async function closePanel() {
  if (recording.value) {
    await stopRecording(false)
  }
  await cleanupAudioRecorder()
  open.value = false
}

async function send(text) {
  const value = (text || '').trim()
  if (!value) return
  input.value = ''
  messages.value.push({ role: 'user', content: value })
  messages.value.push({ role: 'assistant', content: '正在思考，请稍候...' })
  await scrollBottom()
  try {
    const data = await chatSend({ sessionId: sessionId.value, message: value })
    sessionId.value = data.sessionId || sessionId.value
    messages.value.pop()
    messages.value.push({ role: 'assistant', content: data.reply || '暂时没有回复。', source: data.source })
  } catch (error) {
    messages.value.pop()
    messages.value.push({ role: 'assistant', content: error.message })
  }
  await scrollBottom()
}

async function scrollBottom() {
  await nextTick()
  if (bodyRef.value) bodyRef.value.scrollTop = bodyRef.value.scrollHeight
}

async function toggleRecording() {
  if (recording.value) {
    await stopRecording()
    return
  }
  await startRecording()
}

async function startRecording() {
  if (!navigator.mediaDevices?.getUserMedia || !getAudioContextClass()) {
    messages.value.push({ role: 'assistant', content: '当前浏览器不支持麦克风录音，请使用新版 Chrome、Edge 或 Firefox。' })
    await scrollBottom()
    return
  }
  try {
    const AudioContextClass = getAudioContextClass()
    recordStream = await navigator.mediaDevices.getUserMedia({
      audio: {
        channelCount: 1,
        echoCancellation: true,
        noiseSuppression: true
      }
    })
    audioContext = new AudioContextClass()
    inputSampleRate = audioContext.sampleRate
    voiceSamples = []
    recognizeOnStop = true
    audioSource = audioContext.createMediaStreamSource(recordStream)
    audioProcessor = audioContext.createScriptProcessor(4096, 1, 1)
    audioProcessor.onaudioprocess = event => {
      const inputData = event.inputBuffer.getChannelData(0)
      voiceSamples.push(new Float32Array(inputData))

      // Keep the processor connected without playing microphone audio back.
      const outputData = event.outputBuffer.getChannelData(0)
      outputData.fill(0)
    }
    audioSource.connect(audioProcessor)
    audioProcessor.connect(audioContext.destination)
    recording.value = true
  } catch (error) {
    cleanupAudioRecorder()
    messages.value.push({ role: 'assistant', content: '未获得麦克风权限，或当前设备没有可用麦克风。' })
    await scrollBottom()
  }
}

async function stopRecording(shouldRecognize = true) {
  if (!recording.value && !audioContext) return
  recognizeOnStop = shouldRecognize
  recording.value = false
  await finishRecording(shouldRecognize)
}

async function finishRecording(shouldRecognize) {
  const samples = voiceSamples
  const sampleRate = inputSampleRate
  voiceSamples = []
  await cleanupAudioRecorder()
  if (!shouldRecognize) return
  if (!samples.length) {
    messages.value.push({ role: 'assistant', content: '没有录到有效音频，请重新录音。' })
    await scrollBottom()
    return
  }
  const wavBlob = encodeWav(samples, sampleRate, 16000)
  await recognizeAudio(wavBlob, 'wav', 'audio/wav')
}

async function recognizeAudio(blob, extension = 'wav', mimeType = 'audio/wav') {
  asrLoading.value = true
  try {
    const file = new File([blob], `voice-${Date.now()}.${extension}`, { type: mimeType })
    const data = new FormData()
    data.append('file', file)
    const result = await chatAsr(data)
    input.value = result.text || ''
  } catch (error) {
    messages.value.push({ role: 'assistant', content: error.message || '语音识别失败，请检查后台 ASR 配置。' })
    await scrollBottom()
  } finally {
    asrLoading.value = false
  }
}

function getAudioContextClass() {
  return window.AudioContext || window.webkitAudioContext
}

function encodeWav(sampleChunks, sourceSampleRate, targetSampleRate) {
  const merged = mergeSamples(sampleChunks)
  const samples = padSamples(downsampleSamples(merged, sourceSampleRate, targetSampleRate), targetSampleRate * 2)
  const buffer = new ArrayBuffer(44 + samples.length * 2)
  const view = new DataView(buffer)

  writeAscii(view, 0, 'RIFF')
  view.setUint32(4, 36 + samples.length * 2, true)
  writeAscii(view, 8, 'WAVE')
  writeAscii(view, 12, 'fmt ')
  view.setUint32(16, 16, true)
  view.setUint16(20, 1, true)
  view.setUint16(22, 1, true)
  view.setUint32(24, targetSampleRate, true)
  view.setUint32(28, targetSampleRate * 2, true)
  view.setUint16(32, 2, true)
  view.setUint16(34, 16, true)
  writeAscii(view, 36, 'data')
  view.setUint32(40, samples.length * 2, true)

  let offset = 44
  for (let i = 0; i < samples.length; i++) {
    const value = Math.max(-1, Math.min(1, samples[i]))
    view.setInt16(offset, value < 0 ? value * 0x8000 : value * 0x7fff, true)
    offset += 2
  }

  return new Blob([view], { type: 'audio/wav' })
}

function mergeSamples(chunks) {
  const totalLength = chunks.reduce((sum, chunk) => sum + chunk.length, 0)
  const result = new Float32Array(totalLength)
  let offset = 0
  chunks.forEach(chunk => {
    result.set(chunk, offset)
    offset += chunk.length
  })
  return result
}

function downsampleSamples(samples, sourceSampleRate, targetSampleRate) {
  if (targetSampleRate >= sourceSampleRate) {
    return samples
  }
  const ratio = sourceSampleRate / targetSampleRate
  const newLength = Math.round(samples.length / ratio)
  const result = new Float32Array(newLength)
  let offsetResult = 0
  let offsetSource = 0
  while (offsetResult < result.length) {
    const nextOffsetSource = Math.round((offsetResult + 1) * ratio)
    let sum = 0
    let count = 0
    for (let i = offsetSource; i < nextOffsetSource && i < samples.length; i++) {
      sum += samples[i]
      count++
    }
    result[offsetResult] = count ? sum / count : 0
    offsetResult++
    offsetSource = nextOffsetSource
  }
  return result
}

function padSamples(samples, minLength) {
  if (samples.length >= minLength) {
    return samples
  }
  const result = new Float32Array(minLength)
  result.set(samples)
  return result
}

function writeAscii(view, offset, text) {
  for (let i = 0; i < text.length; i++) {
    view.setUint8(offset + i, text.charCodeAt(i))
  }
}

async function cleanupAudioRecorder() {
  if (audioProcessor) {
    audioProcessor.disconnect()
    audioProcessor.onaudioprocess = null
    audioProcessor = null
  }
  if (audioSource) {
    audioSource.disconnect()
    audioSource = null
  }
  if (audioContext) {
    const context = audioContext
    audioContext = null
    if (context.state !== 'closed') {
      await context.close()
    }
  }
  if (recordStream) {
    recordStream.getTracks().forEach(track => track.stop())
    recordStream = null
  }
}
</script>
