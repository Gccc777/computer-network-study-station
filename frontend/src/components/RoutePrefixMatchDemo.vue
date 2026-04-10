<template>
  <div class="route-prefix-demo">
    <div class="demo-header">
      <h3>路由选择与最长前缀匹配</h3>
      <p>输入目标 IP 后，路由器会先找出所有可匹配前缀，再选择前缀长度最长的一条作为转发表项。</p>
    </div>

    <div class="control-panel">
      <el-input
        v-model="destinationIp"
        style="width: 220px"
        placeholder="例如 192.168.1.66"
      />
      <el-select v-model="quickIp" style="width: 220px" @change="applyQuickIp">
        <el-option label="示例1: 192.168.1.66" value="192.168.1.66" />
        <el-option label="示例2: 192.168.10.8" value="192.168.10.8" />
        <el-option label="示例3: 10.12.8.20" value="10.12.8.20" />
        <el-option label="示例4: 8.8.8.8" value="8.8.8.8" />
      </el-select>
      <el-button type="primary" @click="startMatch">开始匹配</el-button>
      <el-button @click="nextStep" :disabled="!canNext">下一步</el-button>
      <el-button @click="resetDemo">重置</el-button>
      <el-tag :type="bestRoute ? 'success' : 'info'">{{ statusText }}</el-tag>
    </div>

    <div class="topology-card">
      <svg width="100%" height="190" viewBox="0 0 860 190" preserveAspectRatio="xMidYMid meet">
        <defs>
          <marker id="arrowHead" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto">
            <path d="M0,0 L8,4 L0,8 Z" fill="#355070" />
          </marker>
        </defs>

        <rect x="26" y="54" width="140" height="82" rx="10" class="node host" />
        <text x="96" y="85" text-anchor="middle" class="node-title">主机</text>
        <text x="96" y="108" text-anchor="middle" class="node-sub">Dst={{ destinationIp }}</text>

        <rect x="328" y="44" width="180" height="102" rx="12" class="node router" />
        <text x="418" y="83" text-anchor="middle" class="node-title">路由器 R1</text>
        <text x="418" y="106" text-anchor="middle" class="node-sub">转发表查找</text>

        <rect x="668" y="20" width="158" height="44" rx="8" :class="['node', 'next-hop', bestRoute?.id === 'r1' ? 'active-hop' : '']" />
        <text x="747" y="47" text-anchor="middle" class="node-sub">NextHop-A</text>

        <rect x="668" y="76" width="158" height="44" rx="8" :class="['node', 'next-hop', bestRoute?.id === 'r2' ? 'active-hop' : '']" />
        <text x="747" y="103" text-anchor="middle" class="node-sub">NextHop-B</text>

        <rect x="668" y="132" width="158" height="44" rx="8" :class="['node', 'next-hop', bestRoute?.id === 'r3' ? 'active-hop' : '']" />
        <text x="747" y="159" text-anchor="middle" class="node-sub">Default</text>

        <line x1="166" y1="95" x2="328" y2="95" class="link" marker-end="url(#arrowHead)" />

        <line
          x1="508"
          y1="72"
          x2="668"
          y2="42"
          :class="['link', bestRoute?.id === 'r1' ? 'active-link' : '']"
          marker-end="url(#arrowHead)"
        />
        <line
          x1="508"
          y1="95"
          x2="668"
          y2="98"
          :class="['link', bestRoute?.id === 'r2' ? 'active-link' : '']"
          marker-end="url(#arrowHead)"
        />
        <line
          x1="508"
          y1="118"
          x2="668"
          y2="154"
          :class="['link', bestRoute?.id === 'r3' ? 'active-link' : '']"
          marker-end="url(#arrowHead)"
        />
      </svg>
    </div>

    <div class="step-card">
      <h4>匹配过程</h4>
      <ol>
        <li :class="{ active: stepIndex >= 0 }">读取目标地址并转为 32 位二进制</li>
        <li :class="{ active: stepIndex >= 1 }">遍历路由表，筛选可匹配前缀</li>
        <li :class="{ active: stepIndex >= 2 }">比较前缀长度，选择最长匹配项</li>
        <li :class="{ active: stepIndex >= 3 }">按选中路由转发到对应下一跳</li>
      </ol>
      <p class="step-message">{{ stepMessage }}</p>
    </div>

    <el-table :data="renderRoutes" border class="route-table">
      <el-table-column prop="prefix" label="目的网络前缀" min-width="180" />
      <el-table-column prop="nextHop" label="下一跳" min-width="130" />
      <el-table-column label="掩码长度" width="120">
        <template #default="scope">
          <el-tag size="small">/{{ scope.row.prefixLength }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="匹配结果" min-width="200">
        <template #default="scope">
          <el-tag v-if="scope.row.id === bestRoute?.id" type="success">最长前缀命中</el-tag>
          <el-tag v-else-if="matchedRouteIds.includes(scope.row.id)" type="warning">可匹配</el-tag>
          <span v-else>不匹配</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="binary-box" v-if="binaryTarget">
      <strong>目标IP二进制：</strong>
      <span>{{ binaryTarget }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'

const destinationIp = ref('192.168.1.66')
const quickIp = ref('192.168.1.66')
const stepIndex = ref(-1)
const binaryTarget = ref('')
const matchedRouteIds = ref([])
const bestRouteId = ref('')

const routes = ref([
  { id: 'r1', prefix: '192.168.1.0/24', nextHop: 'NextHop-A', prefixLength: 24 },
  { id: 'r2', prefix: '192.168.0.0/16', nextHop: 'NextHop-B', prefixLength: 16 },
  { id: 'r3', prefix: '0.0.0.0/0', nextHop: 'Default', prefixLength: 0 }
])

const bestRoute = computed(() => routes.value.find(r => r.id === bestRouteId.value) || null)

const renderRoutes = computed(() => routes.value)

const canNext = computed(() => stepIndex.value >= 0 && stepIndex.value < 3)

const statusText = computed(() => {
  if (!bestRoute.value) return '未完成匹配'
  return `已选择: ${bestRoute.value.prefix} -> ${bestRoute.value.nextHop}`
})

const stepMessage = computed(() => {
  if (stepIndex.value < 0) return '点击“开始匹配”，观察路由器如何执行最长前缀匹配。'
  if (stepIndex.value === 0) return '路由器读取 IP 目标地址，并准备和每条前缀进行按位比对。'
  if (stepIndex.value === 1) {
    if (!matchedRouteIds.value.length) return '没有匹配路由，后续将只能走默认路由。'
    const matched = routes.value.filter(r => matchedRouteIds.value.includes(r.id)).map(r => r.prefix).join('，')
    return `可匹配前缀: ${matched}`
  }
  if (stepIndex.value === 2) {
    if (!bestRoute.value) return '没有可选路由。'
    return `匹配中前缀最长的是 ${bestRoute.value.prefix}，因此优先选择该路由。`
  }
  if (!bestRoute.value) return '无匹配路由，无法转发。'
  return `数据报将从 R1 转发到 ${bestRoute.value.nextHop}。`
})

function applyQuickIp() {
  destinationIp.value = quickIp.value
}

function parseIpv4(ip) {
  const parts = ip.split('.')
  if (parts.length !== 4) return null

  const nums = parts.map(p => Number(p))
  if (nums.some(n => Number.isNaN(n) || n < 0 || n > 255)) return null

  return nums
}

function ipToInt(parts) {
  return (((parts[0] << 24) >>> 0) + ((parts[1] << 16) >>> 0) + ((parts[2] << 8) >>> 0) + (parts[3] >>> 0)) >>> 0
}

function intToBinary32(num) {
  const s = num.toString(2).padStart(32, '0')
  return `${s.slice(0, 8)}.${s.slice(8, 16)}.${s.slice(16, 24)}.${s.slice(24, 32)}`
}

function parsePrefix(prefix) {
  const [ipPart, lenPart] = prefix.split('/')
  const len = Number(lenPart)
  const ipParts = parseIpv4(ipPart)
  if (!ipParts || Number.isNaN(len) || len < 0 || len > 32) return null
  return { net: ipToInt(ipParts), len }
}

function maskByLength(len) {
  if (len === 0) return 0
  return (0xffffffff << (32 - len)) >>> 0
}

function isMatch(targetInt, routePrefix) {
  const parsed = parsePrefix(routePrefix)
  if (!parsed) return false
  const mask = maskByLength(parsed.len)
  return (targetInt & mask) >>> 0 === (parsed.net & mask) >>> 0
}

function startMatch() {
  const parts = parseIpv4(destinationIp.value.trim())
  if (!parts) {
    ElMessage.error('请输入合法 IPv4 地址，例如 192.168.1.66')
    return
  }

  const targetInt = ipToInt(parts)
  binaryTarget.value = intToBinary32(targetInt)

  matchedRouteIds.value = routes.value
    .filter(route => isMatch(targetInt, route.prefix))
    .map(route => route.id)

  const candidates = routes.value
    .filter(route => matchedRouteIds.value.includes(route.id))
    .sort((a, b) => b.prefixLength - a.prefixLength)

  bestRouteId.value = candidates[0]?.id || ''
  stepIndex.value = 0
}

function nextStep() {
  if (!canNext.value) return
  stepIndex.value += 1
}

function resetDemo() {
  stepIndex.value = -1
  matchedRouteIds.value = []
  bestRouteId.value = ''
  binaryTarget.value = ''
}
</script>

<style scoped lang="scss">
.route-prefix-demo {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.demo-header h3 {
  margin: 0;
  color: #243b53;
}

.demo-header p {
  margin: 6px 0 0;
  color: #486581;
  line-height: 1.7;
}

.control-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  padding: 10px;
  border: 1px solid #d9e2ec;
  border-radius: 10px;
  background: #f8fbff;
}

.topology-card {
  border: 1px solid #d9e2ec;
  border-radius: 12px;
  background: #fff;
  padding: 8px;
}

.node {
  stroke: #829ab1;
  stroke-width: 1.2;
}

.host {
  fill: #e3f2fd;
}

.router {
  fill: #fff3c4;
}

.next-hop {
  fill: #f4f7fb;
}

.active-hop {
  fill: #d9f7be;
  stroke: #52c41a;
}

.node-title {
  font-size: 14px;
  fill: #102a43;
  font-weight: 600;
}

.node-sub {
  font-size: 12px;
  fill: #334e68;
}

.link {
  stroke: #9fb3c8;
  stroke-width: 2;
}

.active-link {
  stroke: #2f855a;
  stroke-width: 3;
}

.step-card {
  border: 1px solid #d9e2ec;
  border-radius: 12px;
  padding: 12px 14px;
  background: #fff;
}

.step-card h4 {
  margin: 0 0 8px;
  color: #243b53;
}

.step-card ol {
  margin: 0;
  padding-left: 20px;
}

.step-card li {
  color: #7b8794;
  margin-bottom: 5px;
}

.step-card li.active {
  color: #0b7285;
  font-weight: 600;
}

.step-message {
  margin: 10px 0 0;
  color: #334e68;
}

.route-table {
  width: 100%;
}

.binary-box {
  border: 1px dashed #bcccdc;
  border-radius: 10px;
  background: #f7fafc;
  padding: 10px 12px;
  color: #243b53;
  word-break: break-all;
}
</style>
