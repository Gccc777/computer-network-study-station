<template>
  <div class="tcp-demo">
    <div class="demo-header">
      <h3>TCP 连接建立与释放演示</h3>
      <p>可在“三次握手”和“四次挥手”之间切换，观察报文方向、序号确认号、以及客户端/服务端状态变化。</p>
    </div>

    <div class="control-row">
      <el-radio-group v-model="mode" size="small" @change="switchMode">
        <el-radio-button label="handshake">三次握手</el-radio-button>
        <el-radio-button label="teardown">四次挥手</el-radio-button>
      </el-radio-group>

      <el-button size="small" type="primary" @click="startAuto" :disabled="isPlaying">全流程自动</el-button>
      <el-button size="small" @click="togglePlay" :disabled="stepIndex < 0">{{ isPlaying ? '暂停' : '继续' }}</el-button>
      <el-button size="small" @click="prevStep" :disabled="stepIndex <= 0">上一步</el-button>
      <el-button size="small" @click="nextStep" :disabled="stepIndex >= activeFlow.length - 1">下一步</el-button>
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-tag type="info">Step {{ Math.max(stepIndex + 1, 0) }} / {{ activeFlow.length }}</el-tag>
    </div>

    <div class="topology-card">
      <svg width="100%" height="260" viewBox="0 0 860 260" preserveAspectRatio="xMidYMid meet">
        <defs>
          <marker id="tcpArrow" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto">
            <path d="M0,0 L8,4 L0,8 Z" fill="#0f766e" />
          </marker>
        </defs>

        <rect x="90" y="65" width="180" height="130" rx="12" class="host-box client" />
        <text x="180" y="100" text-anchor="middle" class="host-title">客户端 Client</text>
        <text x="180" y="128" text-anchor="middle" class="host-state">{{ clientState }}</text>

        <rect x="590" y="65" width="180" height="130" rx="12" class="host-box server" />
        <text x="680" y="100" text-anchor="middle" class="host-title">服务端 Server</text>
        <text x="680" y="128" text-anchor="middle" class="host-state">{{ serverState }}</text>

        <line x1="270" y1="130" x2="590" y2="130" class="base-link" />

        <line
          v-if="currentPacket"
          :x1="currentPacket.direction === 'c2s' ? 290 : 570"
          :y1="packetY"
          :x2="currentPacket.direction === 'c2s' ? 570 : 290"
          :y2="packetY"
          class="active-link"
          marker-end="url(#tcpArrow)"
        />

        <rect
          v-if="currentPacket"
          :x="currentPacket.direction === 'c2s' ? 350 : 380"
          :y="packetY - 32"
          width="130"
          height="26"
          rx="8"
          class="packet-pill"
        />
        <text v-if="currentPacket" x="415" :y="packetY - 14" text-anchor="middle" class="packet-text">
          {{ currentPacket.label }}
        </text>
      </svg>
    </div>

    <el-row :gutter="12" class="state-row">
      <el-col :xs="24" :md="12">
        <el-card shadow="never" class="state-card">
          <template #header>
            <div class="card-title">当前报文详情</div>
          </template>
          <div v-if="currentPacket" class="packet-detail">
            <div><strong>方向：</strong>{{ currentPacket.direction === 'c2s' ? 'Client -> Server' : 'Server -> Client' }}</div>
            <div><strong>标志位：</strong>{{ currentPacket.flags }}</div>
            <div><strong>Seq：</strong>{{ currentPacket.seq }}</div>
            <div><strong>Ack：</strong>{{ currentPacket.ack }}</div>
            <div><strong>说明：</strong>{{ currentPacket.note }}</div>
          </div>
          <p v-else class="placeholder">点击“全流程自动”或“下一步”开始。</p>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card shadow="never" class="state-card">
          <template #header>
            <div class="card-title">关键理解点</div>
          </template>
          <ul class="tips-list">
            <li v-for="(tip, idx) in activeTips" :key="idx">{{ tip }}</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>

    <div class="timeline-card">
      <h4>{{ mode === 'handshake' ? '三次握手时间线' : '四次挥手时间线' }}</h4>
      <ol>
        <li
          v-for="(item, idx) in activeFlow"
          :key="item.id"
          :class="{ done: idx < stepIndex, active: idx === stepIndex }"
        >
          {{ item.title }}
        </li>
      </ol>
    </div>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'

const mode = ref('handshake')
const stepIndex = ref(-1)
const isPlaying = ref(false)
let timer = null

const handshakeFlow = [
  {
    id: 'hs1',
    title: '第1步：Client 发送 SYN，发起连接',
    packet: {
      label: 'SYN',
      direction: 'c2s',
      flags: 'SYN=1',
      seq: 1000,
      ack: '-',
      note: '客户端进入 SYN-SENT，告知服务器初始序号。'
    },
    clientState: 'SYN-SENT',
    serverState: 'LISTEN'
  },
  {
    id: 'hs2',
    title: '第2步：Server 回复 SYN+ACK',
    packet: {
      label: 'SYN+ACK',
      direction: 's2c',
      flags: 'SYN=1, ACK=1',
      seq: 5000,
      ack: 1001,
      note: '服务端进入 SYN-RECEIVED，同时确认客户端序号。'
    },
    clientState: 'SYN-SENT',
    serverState: 'SYN-RECEIVED'
  },
  {
    id: 'hs3',
    title: '第3步：Client 回复 ACK，连接建立',
    packet: {
      label: 'ACK',
      direction: 'c2s',
      flags: 'ACK=1',
      seq: 1001,
      ack: 5001,
      note: '客户端与服务端都进入 ESTABLISHED。'
    },
    clientState: 'ESTABLISHED',
    serverState: 'ESTABLISHED'
  }
]

const teardownFlow = [
  {
    id: 'tw1',
    title: '第1步：Client 发送 FIN，主动关闭发送通道',
    packet: {
      label: 'FIN',
      direction: 'c2s',
      flags: 'FIN=1, ACK=1',
      seq: 2100,
      ack: 7300,
      note: '客户端进入 FIN-WAIT-1。'
    },
    clientState: 'FIN-WAIT-1',
    serverState: 'ESTABLISHED'
  },
  {
    id: 'tw2',
    title: '第2步：Server 回复 ACK',
    packet: {
      label: 'ACK',
      direction: 's2c',
      flags: 'ACK=1',
      seq: 7300,
      ack: 2101,
      note: '服务端进入 CLOSE-WAIT，客户端进入 FIN-WAIT-2。'
    },
    clientState: 'FIN-WAIT-2',
    serverState: 'CLOSE-WAIT'
  },
  {
    id: 'tw3',
    title: '第3步：Server 发送 FIN',
    packet: {
      label: 'FIN',
      direction: 's2c',
      flags: 'FIN=1, ACK=1',
      seq: 7400,
      ack: 2101,
      note: '服务端进入 LAST-ACK。'
    },
    clientState: 'FIN-WAIT-2',
    serverState: 'LAST-ACK'
  },
  {
    id: 'tw4',
    title: '第4步：Client 回复 ACK 并进入 TIME-WAIT',
    packet: {
      label: 'ACK',
      direction: 'c2s',
      flags: 'ACK=1',
      seq: 2101,
      ack: 7401,
      note: '客户端进入 TIME-WAIT，等待 2MSL 后 CLOSED；服务端收到后 CLOSED。'
    },
    clientState: 'TIME-WAIT',
    serverState: 'CLOSED'
  }
]

const activeFlow = computed(() => (mode.value === 'handshake' ? handshakeFlow : teardownFlow))

const currentStep = computed(() => {
  if (stepIndex.value < 0) return null
  return activeFlow.value[stepIndex.value]
})

const currentPacket = computed(() => currentStep.value?.packet || null)
const clientState = computed(() => currentStep.value?.clientState || (mode.value === 'handshake' ? 'CLOSED' : 'ESTABLISHED'))
const serverState = computed(() => currentStep.value?.serverState || (mode.value === 'handshake' ? 'LISTEN' : 'ESTABLISHED'))

const packetY = computed(() => {
  if (stepIndex.value < 0) return 130
  return 115 + (stepIndex.value % 3) * 18
})

const activeTips = computed(() => {
  if (mode.value === 'handshake') {
    return [
      '两端必须互相确认初始序号，因此最少 3 次报文交互。',
      '第 3 次 ACK 既是确认，也可携带首个应用数据。',
      'SYN 报文会消耗一个序号。'
    ]
  }

  return [
    'TCP 是全双工，两个方向关闭彼此独立，所以通常是 4 次挥手。',
    'TIME-WAIT 的核心作用是防止旧报文影响新连接，并确保最后 ACK 可重传。',
    'FIN 也会消耗一个序号。'
  ]
})

function nextStep() {
  if (stepIndex.value < activeFlow.value.length - 1) {
    stepIndex.value += 1
  } else {
    stopPlay()
  }
}

function prevStep() {
  if (stepIndex.value > 0) stepIndex.value -= 1
}

function startAuto() {
  stepIndex.value = 0
  startPlay()
}

function startPlay() {
  if (timer) return
  isPlaying.value = true
  timer = setInterval(() => {
    if (stepIndex.value < activeFlow.value.length - 1) {
      stepIndex.value += 1
    } else {
      stopPlay()
    }
  }, 1100)
}

function stopPlay() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
  isPlaying.value = false
}

function togglePlay() {
  if (isPlaying.value) stopPlay()
  else startPlay()
}

function resetDemo() {
  stopPlay()
  stepIndex.value = -1
}

function switchMode() {
  resetDemo()
}

onUnmounted(() => stopPlay())
</script>

<style scoped lang="scss">
.tcp-demo {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.demo-header h3 {
  margin: 0;
  color: #0f172a;
}

.demo-header p {
  margin: 6px 0 0;
  color: #475569;
  line-height: 1.7;
}

.control-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 10px;
  border-radius: 10px;
  border: 1px solid #d9e2ec;
  background: #f8fbff;
}

.topology-card {
  border: 1px solid #d9e2ec;
  border-radius: 12px;
  background: #fff;
  padding: 8px;
}

.host-box {
  stroke-width: 1.6;
}

.host-box.client {
  fill: #e0f2fe;
  stroke: #0284c7;
}

.host-box.server {
  fill: #dcfce7;
  stroke: #16a34a;
}

.host-title {
  font-size: 14px;
  font-weight: 700;
  fill: #1f2937;
}

.host-state {
  font-size: 13px;
  fill: #334155;
}

.base-link {
  stroke: #94a3b8;
  stroke-width: 2;
}

.active-link {
  stroke: #0f766e;
  stroke-width: 3;
  stroke-dasharray: 7 4;
}

.packet-pill {
  fill: #fff7ed;
  stroke: #fb923c;
}

.packet-text {
  fill: #9a3412;
  font-size: 12px;
  font-weight: 700;
}

.state-row {
  margin-top: 2px;
}

.state-card {
  border-radius: 12px;
}

.card-title {
  font-weight: 700;
  color: #334155;
}

.packet-detail {
  display: flex;
  flex-direction: column;
  gap: 7px;
  color: #334155;
  font-size: 14px;
}

.placeholder {
  margin: 0;
  color: #64748b;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
  color: #334155;
  line-height: 1.8;
}

.timeline-card {
  border: 1px solid #d9e2ec;
  border-radius: 12px;
  background: #fff;
  padding: 12px 14px;
}

.timeline-card h4 {
  margin: 0 0 8px;
  color: #0f172a;
}

.timeline-card ol {
  margin: 0;
  padding-left: 20px;
}

.timeline-card li {
  color: #64748b;
  margin-bottom: 6px;
}

.timeline-card li.active {
  color: #0f766e;
  font-weight: 700;
}

.timeline-card li.done {
  color: #16a34a;
}
</style>
