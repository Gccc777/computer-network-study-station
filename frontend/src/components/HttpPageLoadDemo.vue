<template>
  <div class="http-demo">
    <div class="demo-header">
      <h3>HTTP 请求过程演示</h3>
      <p>聚焦应用层请求链路：构造请求报文、服务端响应、重定向与缓存协商（304）等典型场景。</p>
    </div>

    <div class="toolbar">
      <el-select v-model="scenario" size="small" style="width: 250px" @change="resetDemo">
        <el-option label="场景A：首次访问（200 OK）" value="fresh-200" />
        <el-option label="场景B：缓存协商（304 Not Modified）" value="cache-304" />
        <el-option label="场景C：跳转流程（302 -> 200）" value="redirect-302" />
      </el-select>

      <el-radio-group v-model="mode" size="small" @change="onModeChange">
        <el-radio-button label="auto">全流程</el-radio-button>
        <el-radio-button label="step">逐步</el-radio-button>
      </el-radio-group>

      <el-button size="small" @click="togglePlay" :disabled="mode === 'step'">{{ playing ? '暂停' : '播放' }}</el-button>
      <el-button size="small" @click="prevStep" :disabled="currentStep <= 0">上一步</el-button>
      <el-button size="small" type="primary" @click="nextStep" :disabled="currentStep >= activeSteps.length - 1">下一步</el-button>
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-tag type="info">步骤 {{ currentStep + 1 }} / {{ activeSteps.length }}</el-tag>
    </div>

    <div class="canvas-wrap" @click="mode === 'step' && nextStep()">
      <svg :viewBox="`0 0 ${vw} ${vh}`" class="canvas">
        <defs>
          <marker id="httpArrow" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto">
            <path d="M0,0 L8,4 L0,8 Z" fill="#0f766e" />
          </marker>
        </defs>

        <line
          v-for="l in links"
          :key="l.key"
          :x1="l.x1"
          :y1="l.y1"
          :x2="l.x2"
          :y2="l.y2"
          :class="['link', { active: activeLinks.includes(l.key) }]"
        />

        <g v-for="n in nodes" :key="n.id">
          <rect :x="n.x" :y="n.y" :width="n.w" :height="n.h" rx="12" :class="['node', n.type, { active: activeNodes.includes(n.id) }]" />
          <text :x="n.x + n.w / 2" :y="n.y + 30" class="node-title">{{ n.title }}</text>
          <text :x="n.x + n.w / 2" :y="n.y + 52" class="node-sub">{{ n.sub }}</text>
        </g>

        <g v-for="pkt in packets" :key="pkt.id">
          <line :x1="pkt.x1" :y1="pkt.y1" :x2="pkt.x2" :y2="pkt.y2" class="packet-line" marker-end="url(#httpArrow)" />
          <rect :x="pkt.tagX" :y="pkt.tagY" width="124" height="24" rx="8" class="packet-tag" />
          <text :x="pkt.tagX + 62" :y="pkt.tagY + 16" class="packet-label">{{ pkt.label }}</text>
        </g>
      </svg>
    </div>

    <div class="detail-grid">
      <el-card shadow="never" class="detail-card">
        <template #header>
          <div class="card-title">请求报文（示例）</div>
        </template>
        <pre class="msg-box">{{ activeSteps[currentStep].request }}</pre>
      </el-card>

      <el-card shadow="never" class="detail-card">
        <template #header>
          <div class="card-title">响应报文（示例）</div>
        </template>
        <pre class="msg-box">{{ activeSteps[currentStep].response }}</pre>
      </el-card>
    </div>

    <div class="explain">
      <el-alert :title="activeSteps[currentStep].title" :description="activeSteps[currentStep].desc" :closable="false" type="success" show-icon />
      <div class="tips">
        <strong>关键点：</strong>
        <span>{{ activeSteps[currentStep].tip }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'

const vw = 1060
const vh = 330

const nodes = [
  { id: 'browser', title: '浏览器', sub: 'User-Agent', x: 40, y: 120, w: 190, h: 92, type: 'client' },
  { id: 'gateway', title: '网关/CDN', sub: '可缓存/转发', x: 430, y: 44, w: 210, h: 92, type: 'gateway' },
  { id: 'server', title: '应用服务器', sub: 'HTTP Handler', x: 430, y: 210, w: 210, h: 92, type: 'server' },
  { id: 'browser-cache', title: '浏览器缓存', sub: 'ETag/Last-Modified', x: 790, y: 120, w: 220, h: 92, type: 'cache' }
]

const links = [
  mkLink('browser', 'gateway', 'browser-gateway'),
  mkLink('gateway', 'server', 'gateway-server'),
  mkLink('browser', 'browser-cache', 'browser-cache')
]

function mkLink(a, b, key) {
  const na = nodes.find((n) => n.id === a)
  const nb = nodes.find((n) => n.id === b)
  return {
    key,
    x1: na.x + na.w,
    y1: na.y + na.h / 2,
    x2: nb.x,
    y2: nb.y + nb.h / 2
  }
}

const scenario = ref('fresh-200')
const mode = ref('auto')
const playing = ref(true)
const currentStep = ref(0)
const activeNodes = ref([])
const activeLinks = ref([])
const packets = ref([])
let timer = null

const scenarioSteps = {
  'fresh-200': [
    {
      title: '1. 组装 HTTP 请求',
      desc: '浏览器构造请求行和请求头，准备发起 GET /index.html。',
      tip: '典型关键头部有 Host、Accept、User-Agent。',
      request: 'GET /index.html HTTP/1.1\nHost: course.example.com\nAccept: text/html\nUser-Agent: Browser/1.0',
      response: '(等待服务端响应...)',
      visual: { nodes: ['browser'], links: [], packets: [] }
    },
    {
      title: '2. 请求发送到服务端',
      desc: '请求经网关转发到应用服务器。',
      tip: '网关可能做负载均衡、WAF 或缓存判定。',
      request: 'GET /index.html HTTP/1.1\nHost: course.example.com',
      response: '(处理中...)',
      visual: {
        nodes: ['browser', 'gateway', 'server'],
        links: ['browser-gateway', 'gateway-server'],
        packets: [mkPacket('GET /index.html', 'browser', 'gateway'), mkPacket('Forward GET', 'gateway', 'server')]
      }
    },
    {
      title: '3. 返回 200 OK + 实体内容',
      desc: '服务端返回状态码、响应头和 HTML 正文。',
      tip: '200 代表请求成功，浏览器将开始解析内容。',
      request: 'GET /index.html HTTP/1.1\nHost: course.example.com',
      response: 'HTTP/1.1 200 OK\nContent-Type: text/html\nCache-Control: no-cache\nETag: "v21-html"\n\n<!doctype html>...',
      visual: {
        nodes: ['browser', 'gateway', 'server', 'browser-cache'],
        links: ['browser-gateway', 'gateway-server', 'browser-cache'],
        packets: [mkPacket('200 OK + HTML', 'server', 'gateway'), mkPacket('200 OK', 'gateway', 'browser')]
      }
    },
    {
      title: '4. 写入缓存供后续协商',
      desc: '浏览器保存 ETag/Last-Modified 以便下次条件请求。',
      tip: '缓存不等于直接复用，no-cache 表示“可存储但使用前需协商”。',
      request: '浏览器缓存记录:\nETag: "v21-html"',
      response: '下一次请求可携带 If-None-Match 进行验证。',
      visual: {
        nodes: ['browser', 'browser-cache'],
        links: ['browser-cache'],
        packets: [mkPacket('Store ETag', 'browser', 'browser-cache')]
      }
    }
  ],
  'cache-304': [
    {
      title: '1. 发起条件请求',
      desc: '浏览器带上 If-None-Match 询问资源是否变化。',
      tip: '这是 HTTP 缓存协商的核心步骤。',
      request: 'GET /index.html HTTP/1.1\nHost: course.example.com\nIf-None-Match: "v21-html"',
      response: '(等待验证结果...)',
      visual: {
        nodes: ['browser', 'gateway', 'server', 'browser-cache'],
        links: ['browser-gateway', 'gateway-server', 'browser-cache'],
        packets: [mkPacket('If-None-Match', 'browser', 'gateway'), mkPacket('Conditional GET', 'gateway', 'server')]
      }
    },
    {
      title: '2. 服务端判定内容未变化',
      desc: '服务端对比 ETag 一致，返回 304 Not Modified。',
      tip: '304 响应通常没有实体正文，显著减少传输体积。',
      request: 'If-None-Match: "v21-html"',
      response: 'HTTP/1.1 304 Not Modified\nETag: "v21-html"\nCache-Control: no-cache',
      visual: {
        nodes: ['browser', 'gateway', 'server'],
        links: ['browser-gateway', 'gateway-server'],
        packets: [mkPacket('304 Not Modified', 'server', 'gateway'), mkPacket('304', 'gateway', 'browser')]
      }
    },
    {
      title: '3. 浏览器复用本地缓存',
      desc: '浏览器收到 304 后使用缓存内容完成页面展示。',
      tip: '这类流程在回访场景下很常见，速度明显快于重新下载。',
      request: '本地缓存命中：index.html(v21)',
      response: '无需重新下载 HTML 正文。',
      visual: {
        nodes: ['browser', 'browser-cache'],
        links: ['browser-cache'],
        packets: [mkPacket('Use Cached Body', 'browser-cache', 'browser')]
      }
    }
  ],
  'redirect-302': [
    {
      title: '1. 请求旧地址',
      desc: '浏览器访问旧 URL，服务端准备重定向。',
      tip: '常见于 HTTP->HTTPS 或路径迁移。',
      request: 'GET /old-path HTTP/1.1\nHost: course.example.com',
      response: '(等待响应...)',
      visual: {
        nodes: ['browser', 'gateway', 'server'],
        links: ['browser-gateway', 'gateway-server'],
        packets: [mkPacket('GET /old-path', 'browser', 'server')]
      }
    },
    {
      title: '2. 服务端返回 302 + Location',
      desc: '服务端告知新地址，浏览器需再次发起请求。',
      tip: 'Location 头决定跳转目标。',
      request: 'GET /old-path HTTP/1.1',
      response: 'HTTP/1.1 302 Found\nLocation: /new-path',
      visual: {
        nodes: ['browser', 'server'],
        links: ['browser-gateway', 'gateway-server'],
        packets: [mkPacket('302 + Location', 'server', 'browser')]
      }
    },
    {
      title: '3. 浏览器请求新地址并拿到 200',
      desc: '浏览器自动跟随跳转，对新 URL 发起 GET，最终获得 200 内容。',
      tip: '重定向会增加一次 RTT，过多重定向会拖慢页面。',
      request: 'GET /new-path HTTP/1.1\nHost: course.example.com',
      response: 'HTTP/1.1 200 OK\nContent-Type: text/html\n\n<!doctype html>...',
      visual: {
        nodes: ['browser', 'gateway', 'server'],
        links: ['browser-gateway', 'gateway-server'],
        packets: [mkPacket('GET /new-path', 'browser', 'server'), mkPacket('200 OK', 'server', 'browser')]
      }
    }
  ]
}

const activeSteps = computed(() => scenarioSteps[scenario.value])

function mkPacket(label, from, to) {
  const n1 = nodes.find((n) => n.id === from)
  const n2 = nodes.find((n) => n.id === to)
  const x1 = n1.x + n1.w / 2
  const y1 = n1.y + n1.h / 2
  const x2 = n2.x + n2.w / 2
  const y2 = n2.y + n2.h / 2
  const cx = x1 + (x2 - x1) * 0.48
  const cy = y1 + (y2 - y1) * 0.48
  return {
    id: `${label}-${from}-${to}`,
    label,
    x1,
    y1,
    x2,
    y2,
    tagX: cx - 62,
    tagY: cy - 26
  }
}

function setVisualByStep(stepIdx) {
  const step = activeSteps.value[stepIdx]
  activeNodes.value = step.visual.nodes
  activeLinks.value = step.visual.links
  packets.value = step.visual.packets
}

function tick() {
  if (currentStep.value < activeSteps.value.length - 1) {
    currentStep.value += 1
    setVisualByStep(currentStep.value)
  } else {
    stopPlay()
    playing.value = false
  }
}

function startPlay() {
  if (timer) return
  timer = setInterval(tick, 1700)
}

function stopPlay() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function togglePlay() {
  if (mode.value === 'step') return
  playing.value = !playing.value
  if (playing.value) startPlay()
  else stopPlay()
}

function nextStep() {
  if (currentStep.value < activeSteps.value.length - 1) {
    currentStep.value += 1
    setVisualByStep(currentStep.value)
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value -= 1
    setVisualByStep(currentStep.value)
  }
}

function resetDemo() {
  currentStep.value = 0
  setVisualByStep(0)
  if (mode.value === 'auto') {
    playing.value = true
    stopPlay()
    startPlay()
  } else {
    playing.value = false
    stopPlay()
  }
}

function onModeChange(v) {
  if (v === 'step') {
    stopPlay()
    playing.value = false
  } else {
    playing.value = true
    stopPlay()
    startPlay()
  }
}

setVisualByStep(0)
startPlay()
</script>

<style scoped lang="scss">
.http-demo {
  background: #fff;
  border-radius: 12px;
  padding: 18px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.demo-header h3 {
  margin: 0 0 8px;
  color: #1f2d3d;
}

.demo-header p {
  margin: 0;
  color: #5f6b7a;
  font-size: 14px;
}

.toolbar {
  margin-top: 14px;
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.canvas-wrap {
  margin-top: 16px;
  border: 1px solid #e5edf7;
  border-radius: 10px;
  background: linear-gradient(180deg, #fbfdff, #f6faff);
  overflow-x: auto;
}

.canvas {
  width: 1060px;
  height: 330px;
  display: block;
}

.link {
  stroke: #c7d8ee;
  stroke-width: 3;
  stroke-dasharray: 7 6;
}

.link.active {
  stroke: #0f766e;
  stroke-width: 4;
  stroke-dasharray: 0;
}

.node {
  stroke: #d0deef;
  stroke-width: 1.5;
  fill: #fff;
}

.node.client {
  fill: #f1f9ff;
}

.node.server {
  fill: #f4fff5;
}

.node.gateway {
  fill: #fff9f1;
}

.node.cache {
  fill: #f8f5ff;
}

.node.active {
  stroke: #0f766e;
  stroke-width: 2.5;
}

.node-title {
  text-anchor: middle;
  font-size: 15px;
  font-weight: 700;
  fill: #334155;
}

.node-sub {
  text-anchor: middle;
  font-size: 12px;
  fill: #64748b;
}

.packet-line {
  stroke: #0f766e;
  stroke-width: 2.6;
  stroke-dasharray: 7 4;
}

.packet-tag {
  fill: #ecfeff;
  stroke: #2dd4bf;
}

.packet-label {
  text-anchor: middle;
  fill: #115e59;
  font-size: 11px;
  font-weight: 700;
}

.detail-grid {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.detail-card {
  border-radius: 10px;
}

.card-title {
  font-weight: 700;
  color: #334155;
}

.msg-box {
  margin: 0;
  font-size: 12px;
  line-height: 1.55;
  color: #334155;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: Consolas, 'Courier New', monospace;
}

.explain {
  margin-top: 12px;
}

.tips {
  margin-top: 10px;
  padding: 10px 12px;
  border: 1px solid #deebff;
  border-radius: 8px;
  background: #f8fbff;
  color: #355070;
  font-size: 13px;
}

@media (max-width: 900px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
