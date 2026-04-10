<template>
  <div class="switch-demo">
    <div class="demo-header">
      <h3>三交换机 MAC 学习与转发演示</h3>
      <p>拓扑：A/B 接入 S1，C/D 接入 S2，E/F/G/H 接入 S3，三台交换机通过上联构成链式网络。点击“下一步”后，报文沿连线运动，展示复杂网络中的学习、泛洪与单播。</p>
    </div>

    <div class="toolbar">
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-button size="small" @click="prevStep" :disabled="currentIndex < 0">上一步</el-button>
      <el-button size="small" type="primary" @click="nextStep" :disabled="currentIndex >= transmissions.length - 1">下一步</el-button>
      <el-tag type="info">步骤 {{ Math.max(currentIndex + 1, 0) }} / {{ transmissions.length }}</el-tag>
    </div>

    <div class="network-area">
      <div class="topology-canvas">
        <svg class="topology-lines" :viewBox="`0 0 ${canvasWidth} ${canvasHeight}`" preserveAspectRatio="none">
          <line
            v-for="line in topologyLines"
            :key="line.key"
            :x1="line.x1"
            :y1="line.y1"
            :x2="line.x2"
            :y2="line.y2"
            :class="['link-line', { active: activeLinks.includes(line.key) }]"
          />
        </svg>

        <div
          v-for="packet in packets"
          :key="packet.id"
          class="packet"
          :style="{ left: packet.x + 'px', top: packet.y + 'px' }"
        >
          {{ packet.label }}
        </div>

        <div class="host node" :class="nodeClass('A')" :style="nodeStyle('A')">
          <div class="node-title">主机 A</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0A</div>
          <div class="node-meta">S1-Port1</div>
        </div>

        <div class="host node" :class="nodeClass('B')" :style="nodeStyle('B')">
          <div class="node-title">主机 B</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0B</div>
          <div class="node-meta">S1-Port2</div>
        </div>

        <div class="switch node" :class="nodeClass('S1')" :style="nodeStyle('S1')">
          <div class="node-title">交换机 S1</div>
          <div class="node-meta">Port1/2 + Port24上联</div>
        </div>

        <div class="host node" :class="nodeClass('C')" :style="nodeStyle('C')">
          <div class="node-title">主机 C</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0C</div>
          <div class="node-meta">S2-Port1</div>
        </div>

        <div class="host node" :class="nodeClass('D')" :style="nodeStyle('D')">
          <div class="node-title">主机 D</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0D</div>
          <div class="node-meta">S2-Port2</div>
        </div>

        <div class="switch node" :class="nodeClass('S2')" :style="nodeStyle('S2')">
          <div class="node-title">交换机 S2</div>
          <div class="node-meta">Port1/2 + Port23/24</div>
        </div>

        <div class="switch node" :class="nodeClass('S3')" :style="nodeStyle('S3')">
          <div class="node-title">交换机 S3</div>
          <div class="node-meta">Port1-4 + Port23上联</div>
        </div>

        <div class="host node" :class="nodeClass('E')" :style="nodeStyle('E')">
          <div class="node-title">主机 E</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0E</div>
          <div class="node-meta">S3-Port1</div>
        </div>

        <div class="host node" :class="nodeClass('F')" :style="nodeStyle('F')">
          <div class="node-title">主机 F</div>
          <div class="node-meta">MAC: 00:00:00:00:00:0F</div>
          <div class="node-meta">S3-Port2</div>
        </div>

        <div class="host node" :class="nodeClass('G')" :style="nodeStyle('G')">
          <div class="node-title">主机 G</div>
          <div class="node-meta">MAC: 00:00:00:00:00:10</div>
          <div class="node-meta">S3-Port3</div>
        </div>

        <div class="host node" :class="nodeClass('H')" :style="nodeStyle('H')">
          <div class="node-title">主机 H</div>
          <div class="node-meta">MAC: 00:00:00:00:00:11</div>
          <div class="node-meta">S3-Port4</div>
        </div>
      </div>

      <div class="flow-card" v-if="currentFrame">
        <div><strong>当前帧：</strong>{{ currentFrame.src }} -> {{ currentFrame.dst }}</div>
        <div><strong>源 MAC：</strong>{{ currentFrame.srcMac }}</div>
        <div><strong>目的 MAC：</strong>{{ currentFrame.dstMac }}</div>
        <div><strong>处理说明：</strong>{{ currentAction }}</div>
      </div>
      <div class="flow-card" v-else>
        已设计 8 条报文，覆盖“未知泛洪 -> 学习收敛 -> 跨交换机单播”全过程，点击“下一步”开始。
      </div>
    </div>

    <div class="tables-grid">
      <el-card shadow="never">
        <template #header>
          <strong>S1 MAC 地址表</strong>
        </template>
        <el-table :data="tableRowsS1" size="small" border empty-text="S1 表为空">
          <el-table-column prop="mac" label="MAC 地址" min-width="180" />
          <el-table-column prop="port" label="端口" width="90" />
          <el-table-column prop="note" label="说明" min-width="140" />
        </el-table>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <strong>S2 MAC 地址表</strong>
        </template>
        <el-table :data="tableRowsS2" size="small" border empty-text="S2 表为空">
          <el-table-column prop="mac" label="MAC 地址" min-width="180" />
          <el-table-column prop="port" label="端口" width="90" />
          <el-table-column prop="note" label="说明" min-width="140" />
        </el-table>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <strong>S3 MAC 地址表</strong>
        </template>
        <el-table :data="tableRowsS3" size="small" border empty-text="S3 表为空">
          <el-table-column prop="mac" label="MAC 地址" min-width="180" />
          <el-table-column prop="port" label="端口" width="90" />
          <el-table-column prop="note" label="说明" min-width="140" />
        </el-table>
      </el-card>
    </div>

    <el-card class="log-card" shadow="never">
      <template #header>
        <strong>步骤日志（8条报文设计）</strong>
      </template>
      <div class="log-list">
        <div v-for="item in logs" :key="item.step" class="log-item">
          <div class="log-step">Step {{ item.step }}</div>
          <div class="log-text">{{ item.text }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'

const canvasWidth = 1260
const canvasHeight = 500
const nodeW = 170
const nodeH = 78

const hostMacMap = {
  A: '00:00:00:00:00:0A',
  B: '00:00:00:00:00:0B',
  C: '00:00:00:00:00:0C',
  D: '00:00:00:00:00:0D',
  E: '00:00:00:00:00:0E',
  F: '00:00:00:00:00:0F',
  G: '00:00:00:00:00:10',
  H: '00:00:00:00:00:11'
}

const hostAttach = {
  A: { sw: 'S1', port: 1 },
  B: { sw: 'S1', port: 2 },
  C: { sw: 'S2', port: 1 },
  D: { sw: 'S2', port: 2 },
  E: { sw: 'S3', port: 1 },
  F: { sw: 'S3', port: 2 },
  G: { sw: 'S3', port: 3 },
  H: { sw: 'S3', port: 4 }
}

const switchPortMap = {
  S1: { 1: 'A', 2: 'B', 24: 'S2' },
  S2: { 1: 'C', 2: 'D', 23: 'S1', 24: 'S3' },
  S3: { 1: 'E', 2: 'F', 3: 'G', 4: 'H', 23: 'S2' }
}

const nodePos = {
  A: { x: 30, y: 70 },
  B: { x: 30, y: 300 },
  S1: { x: 220, y: 185 },

  C: { x: 420, y: 20 },
  D: { x: 420, y: 350 },
  S2: { x: 520, y: 185 },

  S3: { x: 790, y: 185 },
  E: { x: 1010, y: 20 },
  F: { x: 1010, y: 140 },
  G: { x: 1010, y: 260 },
  H: { x: 1010, y: 380 }
}

const transmissions = [
  { src: 'A', dst: 'H', desc: 'A 首次发给 H：跨三交换机未知单播泛洪。' },
  { src: 'H', dst: 'A', desc: 'H 回包给 A：路径已学习，跨交换机定向单播。' },
  { src: 'B', dst: 'F', desc: 'B 发给 F：验证 S1->S2->S3 的目的未知传播。' },
  { src: 'F', dst: 'B', desc: 'F 回包给 B：学习后单播回传。' },
  { src: 'C', dst: 'E', desc: '中间交换机接入主机 C 发给 S3 侧 E。' },
  { src: 'E', dst: 'C', desc: 'E 回包给 C，验证 S3->S2 单播。' },
  { src: 'D', dst: 'G', desc: 'D 发给 G，继续丰富表项与路径。' },
  { src: 'G', dst: 'D', desc: '最终回包，三交换机多表项下稳定单播。' }
]

const currentIndex = ref(-1)
const macTables = ref({ S1: {}, S2: {}, S3: {} })
const logs = ref([])
const currentAction = ref('')
const currentFrame = ref(null)
const activeNodes = ref([])
const activeLinks = ref([])
const packets = ref([])
let timers = []

const tableRowsS1 = computed(() => toTableRows('S1'))
const tableRowsS2 = computed(() => toTableRows('S2'))
const tableRowsS3 = computed(() => toTableRows('S3'))

const topologyLines = computed(() => {
  const links = [
    ['A', 'S1'], ['B', 'S1'], ['S1', 'S2'],
    ['C', 'S2'], ['D', 'S2'], ['S2', 'S3'],
    ['E', 'S3'], ['F', 'S3'], ['G', 'S3'], ['H', 'S3']
  ]

  return links.map(([a, b]) => {
    const c1 = nodeCenter(a)
    const c2 = nodeCenter(b)
    return {
      key: linkKey(a, b),
      x1: c1.x,
      y1: c1.y,
      x2: c2.x,
      y2: c2.y
    }
  })
})

function getIngressPort(targetSwitch, fromNode) {
  const ports = switchPortMap[targetSwitch]
  const found = Object.entries(ports).find(([, target]) => target === fromNode)
  return found ? Number(found[0]) : null
}

function toTableRows(sw) {
  return Object.entries(macTables.value[sw])
    .sort((a, b) => a[0].localeCompare(b[0]))
    .map(([mac, port]) => ({
      mac,
      port: `Port ${port}`,
      note: [23, 24].includes(port) ? '经上联学习' : `经接入口 ${port} 学习`
    }))
}

function nodeStyle(name) {
  return {
    left: `${nodePos[name].x}px`,
    top: `${nodePos[name].y}px`
  }
}

function nodeCenter(name) {
  return {
    x: nodePos[name].x + nodeW / 2,
    y: nodePos[name].y + nodeH / 2
  }
}

function nodeClass(name) {
  return { active: activeNodes.value.includes(name) }
}

function linkKey(a, b) {
  return [a, b].sort().join('-')
}

function clearTimers() {
  timers.forEach(t => clearTimeout(t))
  timers = []
}

function resetRuntimeView() {
  activeNodes.value = []
  activeLinks.value = []
  packets.value = []
}

function schedule(fn, delay) {
  const t = setTimeout(fn, delay)
  timers.push(t)
}

function animateHops(hops) {
  clearTimers()
  resetRuntimeView()

  const groups = {}
  hops.forEach(h => {
    if (!groups[h.stage]) groups[h.stage] = []
    groups[h.stage].push(h)
  })

  const stages = Object.keys(groups).map(Number).sort((a, b) => a - b)

  stages.forEach((stageNo, idx) => {
    schedule(() => {
      const group = groups[stageNo]
      const list = group.map((hop, i) => ({
        id: `pkt-${Date.now()}-${stageNo}-${i}`,
        label: hop.label,
        x: nodeCenter(hop.from).x,
        y: nodeCenter(hop.from).y,
        toX: nodeCenter(hop.to).x,
        toY: nodeCenter(hop.to).y,
        from: hop.from,
        to: hop.to
      }))

      packets.value = list
      activeLinks.value = [...new Set(group.map(h => linkKey(h.from, h.to)))]
      activeNodes.value = [...new Set(group.flatMap(h => [h.from, h.to]))]

      nextTick(() => {
        list.forEach(p => {
          p.x = p.toX
          p.y = p.toY
        })
        packets.value = [...list]
      })
    }, idx * 900)
  })

  schedule(() => {
    packets.value = []
  }, stages.length * 900 + 700)
}

function getFloodPorts(sw, ingressPort) {
  return Object.keys(switchPortMap[sw])
    .map(Number)
    .filter(p => p !== ingressPort)
}

function getEgress(sw, ingressPort, dstMac, tables) {
  const known = tables[sw][dstMac]
  if (known && known !== ingressPort) {
    return { mode: 'unicast', ports: [known] }
  }
  return { mode: 'flood', ports: getFloodPorts(sw, ingressPort) }
}

function processOneTransmission(tx, tables) {
  const srcInfo = hostAttach[tx.src]
  const srcMac = hostMacMap[tx.src]
  const dstMac = hostMacMap[tx.dst]

  const hops = []
  const actionParts = []

  // 主机 -> 接入交换机
  hops.push({ stage: 1, from: tx.src, to: srcInfo.sw, label: `${tx.src}->${srcInfo.sw}` })

  // BFS 队列：交换机处理事件
  const queue = [{ sw: srcInfo.sw, ingressPort: srcInfo.port, stage: 2 }]
  const visited = new Set()

  while (queue.length > 0) {
    const event = queue.shift()
    const { sw, ingressPort, stage } = event

    if (ingressPort === null || ingressPort === undefined) continue
    const visitKey = `${sw}-${ingressPort}`
    if (visited.has(visitKey)) continue
    visited.add(visitKey)

    // 学习源 MAC
    tables[sw][srcMac] = ingressPort
    actionParts.push(`${sw} 学习 ${tx.src}(${srcMac}) 在 Port ${ingressPort}`)

    const egress = getEgress(sw, ingressPort, dstMac, tables)
    actionParts.push(
      egress.mode === 'unicast'
        ? `${sw} 目的已知，单播 Port ${egress.ports[0]}`
        : `${sw} 目的未知，泛洪 ${egress.ports.map(p => `Port ${p}`).join(' / ')}`
    )

    egress.ports.forEach((port) => {
      const target = switchPortMap[sw][port]
      hops.push({ stage, from: sw, to: target, label: `${sw}->${target}` })

      if (target && target.startsWith('S')) {
        const targetIngress = getIngressPort(target, sw)
        queue.push({ sw: target, ingressPort: targetIngress, stage: stage + 1 })
      }
    })
  }

  return {
    hops,
    action: actionParts.join('；') + '。'
  }
}

function recomputeState(targetIndex) {
  clearTimers()
  resetRuntimeView()

  macTables.value = { S1: {}, S2: {}, S3: {} }
  logs.value = []
  currentAction.value = ''
  currentFrame.value = null

  if (targetIndex < 0) return

  for (let i = 0; i <= targetIndex; i++) {
    const tx = transmissions[i]
    const result = processOneTransmission(tx, macTables.value)

    logs.value.push({
      step: i + 1,
      text: `${tx.src} -> ${tx.dst}：${result.action}`
    })

    if (i === targetIndex) {
      currentFrame.value = {
        src: tx.src,
        dst: tx.dst,
        srcMac: hostMacMap[tx.src],
        dstMac: hostMacMap[tx.dst]
      }
      currentAction.value = result.action
      animateHops(result.hops)
    }
  }
}

function nextStep() {
  if (currentIndex.value < transmissions.length - 1) {
    currentIndex.value += 1
    recomputeState(currentIndex.value)
  }
}

function prevStep() {
  if (currentIndex.value >= 0) {
    currentIndex.value -= 1
    recomputeState(currentIndex.value)
  }
}

function resetDemo() {
  currentIndex.value = -1
  recomputeState(-1)
}
</script>

<style scoped lang="scss">
.switch-demo {
  background: #fff;
  border-radius: 12px;
  padding: 18px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.demo-header {
  h3 {
    margin: 0 0 8px;
    color: #1f2d3d;
  }

  p {
    margin: 0;
    color: #5f6b7a;
    font-size: 14px;
    line-height: 1.7;
  }
}

.toolbar {
  margin-top: 14px;
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.network-area {
  margin-top: 16px;
  border: 1px solid #e6eef8;
  border-radius: 10px;
  background: linear-gradient(180deg, #fbfdff, #f5f9ff);
  padding: 16px;
  overflow-x: auto;
}

.topology-canvas {
  position: relative;
  width: 1260px;
  height: 500px;
  margin: 0 auto;
}

.topology-lines {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.link-line {
  stroke: #bfd5ee;
  stroke-width: 3;
  stroke-dasharray: 7 6;
  transition: all 0.25s ease;
}

.link-line.active {
  stroke: #1890ff;
  stroke-width: 4;
  stroke-dasharray: 0;
}

.node {
  position: absolute;
  width: 170px;
  height: 78px;
  border-radius: 10px;
  padding: 9px 11px;
  box-sizing: border-box;
}

.host {
  border: 1px solid #cddcf0;
  background: #fff;
  transition: all 0.25s ease;
}

.host.active {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.15);
}

.switch {
  border: 2px solid transparent;
  background: linear-gradient(135deg, #1f2937, #374151);
  color: #fff;
  text-align: center;
}

.switch.active {
  border-color: #22d3ee;
}

.node-title {
  font-weight: 700;
  color: inherit;
}

.host .node-title {
  color: #334155;
}

.node-meta {
  margin-top: 4px;
  font-size: 12px;
  color: #64748b;
}

.switch .node-meta {
  color: rgba(255, 255, 255, 0.85);
}

.packet {
  position: absolute;
  transform: translate(-50%, -50%);
  min-width: 92px;
  height: 28px;
  border-radius: 14px;
  background: linear-gradient(90deg, #36cfc9, #1890ff);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 16px rgba(24, 144, 255, 0.28);
  transition: left 0.72s ease, top 0.72s ease;
  z-index: 8;
}

.flow-card {
  margin-top: 14px;
  border: 1px solid #dceafe;
  background: #f8fbff;
  border-radius: 8px;
  padding: 10px 12px;
  color: #334155;
  line-height: 1.75;
}

.tables-grid {
  margin-top: 14px;
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px;
}

.log-card {
  margin-top: 12px;
}

.log-list {
  max-height: 230px;
  overflow-y: auto;
}

.log-item {
  border-left: 3px solid #93c5fd;
  background: #f8fbff;
  padding: 8px 10px;
  margin-bottom: 8px;
  border-radius: 0 8px 8px 0;
}

.log-step {
  font-size: 12px;
  color: #1d4ed8;
  font-weight: 700;
  margin-bottom: 4px;
}

.log-text {
  font-size: 13px;
  color: #334155;
  line-height: 1.6;
}

@media (max-width: 1200px) {
  .tables-grid {
    grid-template-columns: 1fr;
  }
}
</style>
