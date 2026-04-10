<template>
  <div class="ospf-demo">
    <div class="demo-header">
      <h3>OSPF 收敛过程演示（增强版）</h3>
      <p>参考常见教学图的表达方式：加入邻居状态机、报文类型、LSDB 序列号同步与 SPF 路径切换，让收敛过程更完整。</p>
    </div>

    <div class="control-row">
      <el-button size="small" type="primary" @click="startAuto" :disabled="isPlaying">全流程自动</el-button>
      <el-button size="small" @click="togglePlay" :disabled="stepIndex < 0">{{ isPlaying ? '暂停' : '继续' }}</el-button>
      <el-button size="small" @click="prevStep" :disabled="stepIndex <= 0">上一步</el-button>
      <el-button size="small" @click="nextStep" :disabled="stepIndex >= steps.length - 1">下一步</el-button>
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-select v-model="playInterval" size="small" style="width: 135px">
        <el-option :value="700" label="速度: 快" />
        <el-option :value="1100" label="速度: 中" />
        <el-option :value="1500" label="速度: 慢" />
      </el-select>
      <el-tag type="info">Area 0.0.0.0</el-tag>
      <el-tag type="warning">Hello 10s / Dead 40s</el-tag>
      <el-tag type="info">Step {{ Math.max(stepIndex + 1, 0) }} / {{ steps.length }}</el-tag>
    </div>

    <div class="topology-card">
      <svg width="100%" height="360" viewBox="0 0 760 360" preserveAspectRatio="xMidYMid meet">
        <g>
          <line
            v-for="link in links"
            :key="link.id"
            :x1="nodeMap[link.a].x"
            :y1="nodeMap[link.a].y"
            :x2="nodeMap[link.b].x"
            :y2="nodeMap[link.b].y"
            :class="linkClass(link.id)"
          />

          <g v-if="stepIndex >= 4">
            <line
              v-for="route in activeRoutes"
              :key="route.id"
              :x1="nodeMap[route.from].x"
              :y1="nodeMap[route.from].y"
              :x2="nodeMap[route.to].x"
              :y2="nodeMap[route.to].y"
              class="route-line"
              marker-end="url(#routeArrow)"
            />
          </g>

          <g
            v-for="node in nodes"
            :key="node.id"
            :transform="`translate(${node.x}, ${node.y})`"
          >
            <circle :class="['router-node', stepRouters.includes(node.id) ? 'router-focus' : '']" r="27" />
            <text text-anchor="middle" dy="5" class="router-label">{{ node.id }}</text>
          </g>
        </g>

        <defs>
          <marker id="routeArrow" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto">
            <path d="M0,0 L8,4 L0,8 Z" fill="#0284c7" />
          </marker>
        </defs>
      </svg>
    </div>

    <el-card class="packet-card" shadow="never">
      <template #header>
        <div class="card-title">当前激活报文类型</div>
      </template>
      <div class="packet-list">
        <span
          v-for="pkt in packetTypes"
          :key="pkt"
          :class="['packet-chip', activePackets.includes(pkt) ? 'active' : '']"
        >
          {{ pkt }}
        </span>
      </div>
    </el-card>

    <div class="state-panel">
      <el-row :gutter="12">
        <el-col :xs="24" :md="12">
          <el-card shadow="never" class="state-card">
            <template #header>
              <div class="card-title">当前阶段</div>
            </template>
            <div class="state-main">{{ currentStepTitle }}</div>
            <p class="state-desc">{{ currentStepDescription }}</p>
            <p class="state-meta">LSA Seq: {{ currentLsaSeq }}</p>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="12">
          <el-card shadow="never" class="state-card">
            <template #header>
              <div class="card-title">邻居状态机（R2-R4）</div>
            </template>
            <div class="neighbor-state-list">
              <span
                v-for="(state, idx) in neighborStates"
                :key="state"
                :class="['neighbor-state-chip', idx <= currentNeighborStateIndex ? 'passed' : '']"
              >
                {{ state }}
              </span>
            </div>
            <p class="state-meta">当前邻接状态: {{ currentNeighborState }}</p>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="12" style="margin-top: 10px;">
        <el-col :xs="24" :md="12">
          <el-card shadow="never" class="state-card">
            <template #header>
              <div class="card-title">R1 路由变化</div>
            </template>
            <div class="route-list">
              <div v-for="row in currentR1Routes" :key="row.dest" class="route-row">
                <span>{{ row.dest }}</span>
                <span>{{ row.nextHop }}</span>
                <span>Cost={{ row.cost }}</span>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="12">
          <el-card shadow="never" class="state-card">
            <template #header>
              <div class="card-title">LSDB 同步视图（简化）</div>
            </template>
            <div class="lsdb-list">
              <div v-for="row in lsdbRows" :key="row.router" class="lsdb-row">
                <span>{{ row.router }}</span>
                <span>{{ row.dbVersion }}</span>
                <el-tag :type="row.synced ? 'success' : 'warning'" size="small">
                  {{ row.synced ? '已同步' : '同步中' }}
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="timeline-card">
      <h4>收敛时间线</h4>
      <ul>
        <li
          v-for="(step, idx) in steps"
          :key="step.key"
          :class="{ done: idx < stepIndex, active: idx === stepIndex }"
        >
          <strong>{{ idx + 1 }}.</strong> {{ step.title }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'

const nodes = [
  { id: 'R1', x: 100, y: 176 },
  { id: 'R2', x: 250, y: 90 },
  { id: 'R3', x: 250, y: 260 },
  { id: 'R4', x: 470, y: 90 },
  { id: 'R5', x: 470, y: 260 },
  { id: 'R6', x: 650, y: 176 }
]

const nodeMap = nodes.reduce((acc, n) => {
  acc[n.id] = n
  return acc
}, {})

const links = [
  { id: 'r1-r2', a: 'R1', b: 'R2' },
  { id: 'r1-r3', a: 'R1', b: 'R3' },
  { id: 'r2-r4', a: 'R2', b: 'R4' },
  { id: 'r3-r5', a: 'R3', b: 'R5' },
  { id: 'r2-r3', a: 'R2', b: 'R3' },
  { id: 'r4-r6', a: 'R4', b: 'R6' },
  { id: 'r5-r6', a: 'R5', b: 'R6' },
  { id: 'r4-r5', a: 'R4', b: 'R5' }
]

const packetTypes = ['Hello', 'DBD', 'LSR', 'LSU', 'LSAck']
const neighborStates = ['Down', 'Init', '2-Way', 'ExStart', 'Exchange', 'Loading', 'Full']

const steps = [
  {
    key: 'hello',
    title: '邻居保活阶段',
    description: '全网周期性交换 Hello 报文，R2-R4 邻接稳定在 Full。',
    activePackets: ['Hello'],
    neighborState: 'Full',
    failedLinks: [],
    floodingLinks: [],
    stepRouters: ['R2', 'R4'],
    lsaSeq: '0x80000021',
    lsdbVersion: 'v21',
    lsdbSynced: true,
    routes: [
      { id: 'a', from: 'R1', to: 'R2' },
      { id: 'b', from: 'R2', to: 'R4' },
      { id: 'c', from: 'R4', to: 'R6' }
    ],
    r1Routes: [
      { dest: 'R4', nextHop: 'R2', cost: 2 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R2', cost: 3 }
    ]
  },
  {
    key: 'failure-detect',
    title: '故障检测（Dead Timer 到期）',
    description: 'R2 在 Dead Interval 内未收到 R4 的 Hello，判定 r2-r4 邻接失效。',
    activePackets: ['Hello'],
    neighborState: 'Down',
    failedLinks: ['r2-r4'],
    floodingLinks: [],
    stepRouters: ['R2', 'R4'],
    lsaSeq: '0x80000022',
    lsdbVersion: 'v22*',
    lsdbSynced: false,
    routes: [],
    r1Routes: [
      { dest: 'R4', nextHop: 'R2', cost: 2 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R2', cost: 3 }
    ]
  },
  {
    key: 'db-sync',
    title: '数据库重新协商',
    description: '邻居开始 DBD/LSR 交换，触发受影响路由器的 LSDB 差异同步。',
    activePackets: ['DBD', 'LSR'],
    neighborState: 'Exchange',
    failedLinks: ['r2-r4'],
    floodingLinks: ['r1-r2', 'r2-r3', 'r3-r5', 'r4-r5'],
    stepRouters: ['R1', 'R2', 'R3', 'R4', 'R5'],
    lsaSeq: '0x80000022',
    lsdbVersion: 'v22*',
    lsdbSynced: false,
    routes: [],
    r1Routes: [
      { dest: 'R4', nextHop: 'R2', cost: 2 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R2', cost: 3 }
    ]
  },
  {
    key: 'lsa-flood',
    title: 'LSA 泛洪 + 确认',
    description: 'R2 发送 LSU，邻居回送 LSAck，链路状态变更在 Area 0 范围内传播。',
    activePackets: ['LSU', 'LSAck'],
    neighborState: 'Loading',
    failedLinks: ['r2-r4'],
    floodingLinks: ['r1-r2', 'r2-r3', 'r3-r5', 'r4-r5', 'r4-r6', 'r5-r6'],
    stepRouters: ['R1', 'R2', 'R3', 'R4', 'R5', 'R6'],
    lsaSeq: '0x80000022',
    lsdbVersion: 'v22*',
    lsdbSynced: false,
    routes: [],
    r1Routes: [
      { dest: 'R4', nextHop: 'R2', cost: 2 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R2', cost: 3 }
    ]
  },
  {
    key: 'spf-recalc',
    title: 'SPF 重算（Dijkstra）',
    description: 'R1 基于新 LSDB 重算最短路径树，改走 R1-R3-R5-R4，并联通 R6。',
    activePackets: ['LSAck'],
    neighborState: 'Full',
    failedLinks: ['r2-r4'],
    floodingLinks: [],
    stepRouters: ['R1', 'R3', 'R5'],
    lsaSeq: '0x80000022',
    lsdbVersion: 'v22',
    lsdbSynced: true,
    routes: [
      { id: 'd', from: 'R1', to: 'R3' },
      { id: 'e', from: 'R3', to: 'R5' },
      { id: 'f', from: 'R5', to: 'R4' },
      { id: 'g', from: 'R5', to: 'R6' }
    ],
    r1Routes: [
      { dest: 'R4', nextHop: 'R3', cost: 3 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R3', cost: 3 }
    ]
  },
  {
    key: 'converged',
    title: '网络收敛完成',
    description: '邻接恢复稳定、LSDB 全网一致、FIB 已更新，后续仅保留 Hello 保活。',
    activePackets: ['Hello'],
    neighborState: 'Full',
    failedLinks: ['r2-r4'],
    floodingLinks: [],
    stepRouters: ['R1', 'R2', 'R3', 'R4', 'R5', 'R6'],
    lsaSeq: '0x80000022',
    lsdbVersion: 'v22',
    lsdbSynced: true,
    routes: [
      { id: 'd', from: 'R1', to: 'R3' },
      { id: 'e', from: 'R3', to: 'R5' },
      { id: 'f', from: 'R5', to: 'R4' },
      { id: 'g', from: 'R5', to: 'R6' }
    ],
    r1Routes: [
      { dest: 'R4', nextHop: 'R3', cost: 3 },
      { dest: 'R5', nextHop: 'R3', cost: 2 },
      { dest: 'R6', nextHop: 'R3', cost: 3 }
    ]
  }
]

const stepIndex = ref(-1)
const isPlaying = ref(false)
const playInterval = ref(1100)
let timer = null

const currentStep = computed(() => (stepIndex.value < 0 ? null : steps[stepIndex.value]))

const currentStepTitle = computed(() => currentStep.value?.title || '尚未开始')
const currentStepDescription = computed(() => currentStep.value?.description || '点击“全流程自动”或“下一步”，开始观察 OSPF 收敛。')
const activePackets = computed(() => currentStep.value?.activePackets || [])
const activeRoutes = computed(() => currentStep.value?.routes || [])
const failedLinkIds = computed(() => currentStep.value?.failedLinks || [])
const floodingLinks = computed(() => currentStep.value?.floodingLinks || [])
const stepRouters = computed(() => currentStep.value?.stepRouters || [])
const currentLsaSeq = computed(() => currentStep.value?.lsaSeq || '-')
const currentNeighborState = computed(() => currentStep.value?.neighborState || 'Down')
const currentNeighborStateIndex = computed(() => Math.max(neighborStates.indexOf(currentNeighborState.value), 0))

const currentR1Routes = computed(() => currentStep.value?.r1Routes || [
  { dest: 'R4', nextHop: '-', cost: '-' },
  { dest: 'R5', nextHop: '-', cost: '-' },
  { dest: 'R6', nextHop: '-', cost: '-' }
])

const lsdbRows = computed(() => {
  const version = currentStep.value?.lsdbVersion || 'v21'
  const synced = currentStep.value?.lsdbSynced ?? true
  return nodes.map((n) => ({
    router: n.id,
    dbVersion: version,
    synced
  }))
})

function linkClass(linkId) {
  if (failedLinkIds.value.includes(linkId)) return 'topology-link failed-link'
  if (floodingLinks.value.includes(linkId)) return 'topology-link flooding-link'
  return 'topology-link'
}

function nextStep() {
  if (stepIndex.value < steps.length - 1) {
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
    if (stepIndex.value < steps.length - 1) {
      stepIndex.value += 1
    } else {
      stopPlay()
    }
  }, playInterval.value)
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

watch(playInterval, () => {
  if (isPlaying.value) {
    stopPlay()
    startPlay()
  }
})

onUnmounted(() => stopPlay())
</script>

<style scoped lang="scss">
.ospf-demo {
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
  line-height: 1.7;
  color: #475569;
}

.control-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 10px;
  border: 1px solid #d8e2f0;
  border-radius: 10px;
  background: linear-gradient(180deg, #f8fbff 0%, #f2f7ff 100%);
}

.topology-card {
  border: 1px solid #d8e2f0;
  border-radius: 12px;
  background: #ffffff;
  padding: 8px;
}

.topology-link {
  stroke: #9fb3c8;
  stroke-width: 2.5;
}

.flooding-link {
  stroke: #f59e0b;
  stroke-width: 3;
  stroke-dasharray: 6 5;
}

.failed-link {
  stroke: #ef4444;
  stroke-dasharray: 8 6;
}

.route-line {
  stroke: #0284c7;
  stroke-width: 3;
  stroke-dasharray: 7 4;
}

.router-node {
  fill: #edf4ff;
  stroke: #3b82f6;
  stroke-width: 1.8;
}

.router-focus {
  fill: #fff3c4;
  stroke: #d97706;
  stroke-width: 2.2;
}

.router-label {
  font-size: 13px;
  fill: #1f2937;
  font-weight: 700;
}

.packet-card {
  border-radius: 12px;
}

.card-title {
  font-weight: 700;
  color: #334155;
}

.packet-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.packet-chip {
  padding: 5px 10px;
  border: 1px solid #cbd5e1;
  border-radius: 999px;
  background: #f8fafc;
  color: #475569;
  font-size: 12px;
}

.packet-chip.active {
  background: #dbeafe;
  border-color: #60a5fa;
  color: #1d4ed8;
  font-weight: 700;
}

.state-card {
  border-radius: 12px;
}

.state-main {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
  margin-bottom: 8px;
}

.state-desc {
  margin: 0;
  color: #475569;
  line-height: 1.7;
}

.state-meta {
  margin: 10px 0 0;
  color: #0f766e;
  font-size: 13px;
  font-weight: 600;
}

.neighbor-state-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.neighbor-state-chip {
  padding: 4px 8px;
  border-radius: 8px;
  font-size: 12px;
  color: #64748b;
  background: #f1f5f9;
}

.neighbor-state-chip.passed {
  background: #e0f2fe;
  color: #0369a1;
  font-weight: 700;
}

.route-list,
.lsdb-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.route-row,
.lsdb-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 8px;
  padding: 7px 8px;
  border-radius: 8px;
  background: #f8fafc;
  color: #334155;
  font-size: 13px;
  align-items: center;
}

.timeline-card {
  border: 1px solid #d8e2f0;
  border-radius: 12px;
  padding: 12px 14px;
  background: #fff;
}

.timeline-card h4 {
  margin: 0 0 8px;
  color: #0f172a;
}

.timeline-card ul {
  margin: 0;
  padding-left: 20px;
}

.timeline-card li {
  color: #64748b;
  margin-bottom: 5px;
}

.timeline-card li.active {
  color: #0284c7;
  font-weight: 700;
}

.timeline-card li.done {
  color: #16a34a;
}
</style>
