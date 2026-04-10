<template>
  <div class="ipsec-demo">
    <div class="demo-header">
      <h3>IPSec 动图演示（第8章）</h3>
      <p>覆盖 AH/ESP 保护范围、传输模式与隧道模式差异、IKEv2 建立 SA 到 ESP 数据传输全流程。</p>
    </div>

    <el-tabs v-model="activePanel" class="panel-tabs">
      <el-tab-pane label="AH vs ESP 封装" name="encap">
        <div class="toolbar">
          <el-radio-group v-model="packetMode" size="small">
            <el-radio-button label="ah">AH 完整性保护</el-radio-button>
            <el-radio-button label="esp">ESP 机密性+完整性</el-radio-button>
          </el-radio-group>
          <el-tag type="info">IPSec Header</el-tag>
          <el-tag type="success">认证范围: {{ authScopeText }}</el-tag>
        </div>

        <div class="packet-stage">
          <div class="packet-row">
            <div class="field ip-header">外层 IP 头</div>
            <div v-if="packetMode === 'ah'" class="field ah-header">AH</div>
            <div v-if="packetMode === 'esp'" class="field esp-header">ESP Header</div>
            <div class="field payload">上层载荷 (TCP/UDP/ICMP)</div>
            <div v-if="packetMode === 'esp'" class="field esp-tail">ESP Trailer + ICV</div>
          </div>

          <div class="shield-overlay" :class="packetMode">
            <div class="auth-zone" />
            <div v-if="packetMode === 'esp'" class="enc-zone" />
          </div>

          <div class="legend-grid">
            <div class="legend-item"><span class="dot auth" />认证保护区（ICV）</div>
            <div class="legend-item"><span class="dot enc" />加密保护区（ESP）</div>
            <div class="legend-item"><span class="dot plain" />明文可见区</div>
          </div>

          <el-alert
            class="scope-alert"
            :title="scopeSummaryTitle"
            :description="scopeSummaryDesc"
            type="info"
            :closable="false"
            show-icon
          />

          <div class="scope-matrix">
            <div class="scope-head">
              <span>字段</span>
              <span>认证完整性</span>
              <span>加密机密性</span>
              <span>说明</span>
            </div>
            <div v-for="row in selectedCoverageRows" :key="row.field" class="scope-row">
              <span class="field-name">{{ row.field }}</span>
              <span :class="['status-chip', row.auth ? 'yes' : 'no']">{{ row.auth ? '是' : '否' }}</span>
              <span :class="['status-chip', row.enc ? 'yes' : 'no']">{{ row.enc ? '是' : '否' }}</span>
              <span class="row-note">{{ row.note }}</span>
            </div>
          </div>

          <div class="exam-tips">
            <h4>答题提示</h4>
            <p>{{ examTipPrimary }}</p>
            <p>{{ examTipSecondary }}</p>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="传输 vs 隧道" name="mode">
        <div class="toolbar">
          <el-radio-group v-model="modeType" size="small" @change="resetModeFlow">
            <el-radio-button label="transport">传输模式</el-radio-button>
            <el-radio-button label="tunnel">隧道模式</el-radio-button>
          </el-radio-group>
          <el-button size="small" type="primary" @click="startModeFlow" :disabled="modePlaying">播放链路</el-button>
          <el-button size="small" @click="resetModeFlow">重置</el-button>
        </div>

        <div class="mode-stage">
          <svg viewBox="0 0 980 280" class="mode-svg">
            <line x1="130" y1="140" x2="850" y2="140" class="base-link" />
            <rect x="40" y="96" width="110" height="88" rx="10" class="node host" />
            <text x="95" y="130" class="node-title">Host A</text>
            <text x="95" y="152" class="node-sub">10.1.1.10</text>

            <rect x="300" y="96" width="120" height="88" rx="10" class="node gw" />
            <text x="360" y="130" class="node-title">GW-A</text>
            <text x="360" y="152" class="node-sub">公网边界</text>

            <rect x="560" y="96" width="120" height="88" rx="10" class="node gw" />
            <text x="620" y="130" class="node-title">GW-B</text>
            <text x="620" y="152" class="node-sub">公网边界</text>

            <rect x="830" y="96" width="110" height="88" rx="10" class="node host" />
            <text x="885" y="130" class="node-title">Host B</text>
            <text x="885" y="152" class="node-sub">10.2.2.20</text>

            <rect
              v-if="modeType === 'tunnel'"
              x="280"
              y="68"
              width="420"
              height="144"
              rx="16"
              class="tunnel-zone"
            />
            <text v-if="modeType === 'tunnel'" x="490" y="92" class="tunnel-label">IPSec Tunnel (new outer IP header)</text>

            <g v-if="showFlowPacket">
              <rect :x="packetX" y="122" width="106" height="36" rx="8" class="flow-packet" />
              <text :x="packetX + 53" y="145" class="flow-label">{{ packetLabel }}</text>
            </g>
          </svg>

          <el-alert
            :title="modeHintTitle"
            :description="modeHintDesc"
            type="success"
            :closable="false"
            show-icon
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="IKEv2 + SA 生命周期" name="ike">
        <div class="toolbar">
          <el-button size="small" type="primary" @click="startIkeAuto" :disabled="ikePlaying">全流程自动</el-button>
          <el-button size="small" @click="toggleIkePlay" :disabled="ikeStep < 0">{{ ikePlaying ? '暂停' : '继续' }}</el-button>
          <el-button size="small" @click="prevIkeStep" :disabled="ikeStep <= 0">上一步</el-button>
          <el-button size="small" @click="nextIkeStep" :disabled="ikeStep >= ikeSteps.length - 1">下一步</el-button>
          <el-button size="small" @click="resetIke">重置</el-button>
          <el-tag type="warning">Step {{ Math.max(ikeStep + 1, 0) }} / {{ ikeSteps.length }}</el-tag>
        </div>

        <div class="ike-stage">
          <div class="peer-col" :class="{ active: peerFocus.includes('init') }">
            <h4>Initiator</h4>
            <p>企业网关 A</p>
            <div class="sa-box" :class="ikeSaState">IKE SA: {{ ikeSaText }}</div>
            <div class="sa-box" :class="childSaState">CHILD SA: {{ childSaText }}</div>
          </div>

          <div class="flow-col">
            <div v-for="(s, idx) in ikeSteps" :key="s.key" :class="['flow-item', { done: idx < ikeStep, active: idx === ikeStep }]">
              <span class="flow-index">{{ idx + 1 }}</span>
              <div>
                <div class="flow-title">{{ s.title }}</div>
                <div class="flow-sub">{{ s.packet }}</div>
              </div>
            </div>
          </div>

          <div class="peer-col" :class="{ active: peerFocus.includes('resp') }">
            <h4>Responder</h4>
            <p>企业网关 B</p>
            <div class="sa-box" :class="ikeSaState">IKE SA: {{ ikeSaText }}</div>
            <div class="sa-box" :class="childSaState">CHILD SA: {{ childSaText }}</div>
          </div>
        </div>

        <el-card shadow="never" class="detail-card">
          <template #header>
            <div class="card-title">当前阶段说明</div>
          </template>
          <p class="detail-title">{{ ikeCurrentTitle }}</p>
          <p class="detail-desc">{{ ikeCurrentDesc }}</p>
          <div class="chip-row">
            <el-tag :type="pfsEnabled ? 'success' : 'info'">PFS: {{ pfsEnabled ? 'Enabled (DH)' : 'Pending' }}</el-tag>
            <el-tag type="info">加密套件: AES-GCM + SHA2 + DH14</el-tag>
            <el-tag :type="espActive ? 'success' : 'warning'">ESP 流量: {{ espActive ? 'Protected' : 'Not Ready' }}</el-tag>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'

const activePanel = ref('encap')

const packetMode = ref('esp')
const authScopeText = computed(() => (
  packetMode.value === 'ah'
    ? '认证覆盖几乎整个 IP 包（可变字段除外）'
    : '认证覆盖 ESP Header + 密文载荷，不覆盖外层 IP 头'
))

const scopeSummaryTitle = computed(() => (
  packetMode.value === 'ah'
    ? 'AH 强调“完整性与源认证”，不提供数据加密'
    : 'ESP 同时提供“机密性 + 完整性 + 抗重放”'
))

const scopeSummaryDesc = computed(() => (
  packetMode.value === 'ah'
    ? 'AH 会对外层 IP 头中的不可变字段和上层数据做认证，但对 TTL 等中途会变化的字段不做认证。'
    : 'ESP 对载荷进行加密并对 ESP 相关字段做完整性校验；外层 IP 头保持明文以支持路由转发。'
))

const selectedCoverageRows = computed(() => (
  packetMode.value === 'ah'
    ? [
      {
        field: '外层 IP 头(不可变字段)',
        auth: true,
        enc: false,
        note: '如源/目的地址等字段进入 ICV 计算。'
      },
      {
        field: '外层 IP 头(可变字段)',
        auth: false,
        enc: false,
        note: '如 TTL、Header Checksum，会在转发中改变。'
      },
      {
        field: 'AH 头',
        auth: true,
        enc: false,
        note: '包含 SPI、序列号与 ICV 等完整性信息。'
      },
      {
        field: '上层载荷',
        auth: true,
        enc: false,
        note: '可防篡改，但明文可见。'
      }
    ]
    : [
      {
        field: '外层 IP 头',
        auth: false,
        enc: false,
        note: '路由设备需读取该头进行转发。'
      },
      {
        field: 'ESP Header',
        auth: true,
        enc: false,
        note: '通常不加密，但参与认证。'
      },
      {
        field: '上层载荷',
        auth: true,
        enc: true,
        note: '核心机密数据区域。'
      },
      {
        field: 'ESP Trailer + ICV',
        auth: true,
        enc: true,
        note: 'Trailer 加密，ICV 用于完整性校验。'
      }
    ]
))

const examTipPrimary = computed(() => (
  packetMode.value === 'ah'
    ? '若题目要求“只做完整性认证、不做保密”，优先考虑 AH（注意 NAT 环境兼容性较差）。'
    : '若题目要求“机密性 + 完整性 + VPN 常用方案”，优先写 ESP（实际部署最常见）。'
))

const examTipSecondary = computed(() => (
  packetMode.value === 'ah'
    ? '判断点: AH 不加密载荷，抓包仍能看到上层明文内容。'
    : '判断点: ESP 在传输模式下不隐藏外层 IP 头，在隧道模式下可隐藏原始内网地址。'
))

const modeType = ref('transport')
const showFlowPacket = ref(false)
const modePlaying = ref(false)
const packetX = ref(64)
let modeTimer = null

const packetLabel = computed(() => (modeType.value === 'transport' ? 'ESP(原IP)' : 'ESP(内IP)'))
const modeHintTitle = computed(() => (
  modeType.value === 'transport'
    ? '传输模式: 端到端主机通信，原始 IP 头保留'
    : '隧道模式: 网关到网关，新增外层 IP 头并隐藏内网地址'
))
const modeHintDesc = computed(() => (
  modeType.value === 'transport'
    ? '适合主机到主机场景，协议开销较低，但内网源/目的地址可见。'
    : '适合站点到站点 VPN，原始内层 IP 被封装在隧道内，地址隐藏能力更强。'
))

function startModeFlow() {
  resetModeFlow()
  showFlowPacket.value = true
  modePlaying.value = true
  modeTimer = setInterval(() => {
    if (packetX.value >= 830) {
      stopModeFlow()
      return
    }
    packetX.value += 9
  }, 28)
}

function stopModeFlow() {
  if (modeTimer) {
    clearInterval(modeTimer)
    modeTimer = null
  }
  modePlaying.value = false
}

function resetModeFlow() {
  stopModeFlow()
  packetX.value = 64
  showFlowPacket.value = false
}

const ikeSteps = [
  {
    key: 'ike-sa-init-req',
    title: 'IKE_SA_INIT 请求',
    packet: 'SAi1, KEi, Ni',
    desc: '发起端发送算法提议、DH 公钥与随机数，建立密钥协商基础。',
    focus: ['init', 'resp'],
    ikeSa: 'negotiating',
    childSa: 'none',
    pfs: false,
    esp: false
  },
  {
    key: 'ike-sa-init-resp',
    title: 'IKE_SA_INIT 响应',
    packet: 'SAr1, KEr, Nr',
    desc: '响应端回送参数并完成 DH 共享密钥计算，双方得到 IKE 密钥材料。',
    focus: ['init', 'resp'],
    ikeSa: 'established',
    childSa: 'none',
    pfs: true,
    esp: false
  },
  {
    key: 'ike-auth-req',
    title: 'IKE_AUTH 请求',
    packet: 'IDi, AUTH, SAi2, TSi/TSr',
    desc: '发起端进行身份认证，并发出 CHILD SA 与流量选择器提议。',
    focus: ['init'],
    ikeSa: 'established',
    childSa: 'negotiating',
    pfs: true,
    esp: false
  },
  {
    key: 'ike-auth-resp',
    title: 'IKE_AUTH 响应',
    packet: 'IDr, AUTH, SAr2, TSi/TSr',
    desc: '响应端完成认证并确认 CHILD SA 参数，双向 ESP SA 建立完成。',
    focus: ['resp'],
    ikeSa: 'established',
    childSa: 'established',
    pfs: true,
    esp: true
  },
  {
    key: 'esp-data',
    title: 'ESP 数据阶段',
    packet: 'ESP(seq, payload, ICV)',
    desc: '业务数据进入 ESP 封装，基于序列号与滑动窗口实现抗重放。',
    focus: ['init', 'resp'],
    ikeSa: 'established',
    childSa: 'established',
    pfs: true,
    esp: true
  },
  {
    key: 'rekey',
    title: 'CREATE_CHILD_SA 重协商',
    packet: 'CREATE_CHILD_SA / REKEY',
    desc: '到达生存期阈值后轮换密钥，旧 SA 平滑退场，维持长期会话安全。',
    focus: ['init', 'resp'],
    ikeSa: 'established',
    childSa: 'rekeying',
    pfs: true,
    esp: true
  }
]

const ikeStep = ref(-1)
const ikePlaying = ref(false)
let ikeTimer = null

const ikeCurrent = computed(() => (ikeStep.value < 0 ? null : ikeSteps[ikeStep.value]))
const peerFocus = computed(() => ikeCurrent.value?.focus || [])
const ikeSaState = computed(() => ikeCurrent.value?.ikeSa || 'none')
const childSaState = computed(() => ikeCurrent.value?.childSa || 'none')
const pfsEnabled = computed(() => ikeCurrent.value?.pfs || false)
const espActive = computed(() => ikeCurrent.value?.esp || false)

const ikeSaText = computed(() => {
  if (ikeSaState.value === 'established') return 'ESTABLISHED'
  if (ikeSaState.value === 'negotiating') return 'NEGOTIATING'
  return 'NOT CREATED'
})

const childSaText = computed(() => {
  if (childSaState.value === 'established') return 'ESTABLISHED'
  if (childSaState.value === 'negotiating') return 'NEGOTIATING'
  if (childSaState.value === 'rekeying') return 'REKEYING'
  return 'NOT CREATED'
})

const ikeCurrentTitle = computed(() => ikeCurrent.value?.title || '尚未开始')
const ikeCurrentDesc = computed(() => ikeCurrent.value?.desc || '点击“全流程自动”或“下一步”观察 IKEv2 到 ESP 的完整建链过程。')

function nextIkeStep() {
  if (ikeStep.value < ikeSteps.length - 1) {
    ikeStep.value += 1
  } else {
    stopIkeAuto()
  }
}

function prevIkeStep() {
  if (ikeStep.value > 0) ikeStep.value -= 1
}

function startIkeAuto() {
  resetIke()
  ikeStep.value = 0
  ikePlaying.value = true
  ikeTimer = setInterval(() => {
    if (ikeStep.value < ikeSteps.length - 1) {
      ikeStep.value += 1
    } else {
      stopIkeAuto()
    }
  }, 1300)
}

function stopIkeAuto() {
  if (ikeTimer) {
    clearInterval(ikeTimer)
    ikeTimer = null
  }
  ikePlaying.value = false
}

function toggleIkePlay() {
  if (ikePlaying.value) {
    stopIkeAuto()
    return
  }
  if (ikeStep.value < 0) ikeStep.value = 0
  ikePlaying.value = true
  ikeTimer = setInterval(() => {
    if (ikeStep.value < ikeSteps.length - 1) {
      ikeStep.value += 1
    } else {
      stopIkeAuto()
    }
  }, 1300)
}

function resetIke() {
  stopIkeAuto()
  ikeStep.value = -1
}

onUnmounted(() => {
  stopModeFlow()
  stopIkeAuto()
})
</script>

<style scoped lang="scss">
.ipsec-demo {
  background: linear-gradient(145deg, #f8fafc 0%, #ecfeff 45%, #eef2ff 100%);
  border: 1px solid #dbeafe;
  border-radius: 16px;
  padding: 16px;
}

.demo-header h3 {
  margin: 0;
  color: #0f172a;
}

.demo-header p {
  margin: 6px 0 10px;
  color: #334155;
  line-height: 1.7;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.packet-stage {
  position: relative;
  border: 1px dashed #94a3b8;
  border-radius: 14px;
  padding: 14px 12px 12px;
  background: rgba(255, 255, 255, 0.75);
  overflow: hidden;
}

.packet-row {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr 1.5fr 1.2fr;
  gap: 8px;
}

.field {
  border-radius: 10px;
  font-weight: 600;
  font-size: 13px;
  text-align: center;
  padding: 18px 8px;
  position: relative;
  z-index: 2;
}

.ip-header {
  background: #e2e8f0;
  color: #1e293b;
}

.ah-header {
  background: #fde68a;
  color: #713f12;
}

.esp-header {
  background: #bfdbfe;
  color: #1e3a8a;
}

.payload {
  background: #dcfce7;
  color: #14532d;
}

.esp-tail {
  background: #fecdd3;
  color: #881337;
}

.shield-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.auth-zone,
.enc-zone {
  position: absolute;
  top: 14px;
  height: 60px;
  border-radius: 10px;
  animation: pulse-zone 1.7s ease-in-out infinite;
}

.shield-overlay.ah .auth-zone {
  left: 18%;
  width: 79%;
  background: rgba(245, 158, 11, 0.22);
  border: 1px solid rgba(180, 83, 9, 0.45);
}

.shield-overlay.esp .auth-zone {
  left: 29%;
  width: 69%;
  background: rgba(14, 165, 233, 0.18);
  border: 1px solid rgba(2, 132, 199, 0.45);
}

.shield-overlay.esp .enc-zone {
  left: 42%;
  width: 56%;
  background: rgba(16, 185, 129, 0.18);
  border: 1px solid rgba(5, 150, 105, 0.45);
  animation-delay: 0.6s;
}

.legend-grid {
  margin-top: 14px;
  display: grid;
  grid-template-columns: repeat(3, minmax(120px, 1fr));
  gap: 8px;
}

.scope-alert {
  margin-top: 12px;
}

.scope-matrix {
  margin-top: 12px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  overflow: hidden;
  background: #ffffff;
}

.scope-head,
.scope-row {
  display: grid;
  grid-template-columns: 1.4fr 0.8fr 0.8fr 2fr;
  gap: 8px;
  padding: 9px 10px;
  align-items: center;
}

.scope-head {
  background: #f1f5f9;
  font-size: 12px;
  color: #334155;
  font-weight: 700;
}

.scope-row {
  border-top: 1px solid #e2e8f0;
  font-size: 12px;
  color: #1e293b;
}

.field-name {
  font-weight: 600;
}

.status-chip {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  border-radius: 999px;
  padding: 2px 8px;
  width: 34px;
  font-weight: 700;
}

.status-chip.yes {
  background: #dcfce7;
  color: #166534;
}

.status-chip.no {
  background: #fee2e2;
  color: #991b1b;
}

.row-note {
  color: #475569;
}

.exam-tips {
  margin-top: 12px;
  border-radius: 10px;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid #dbeafe;
}

.exam-tips h4 {
  margin: 0;
  color: #0f172a;
  font-size: 13px;
}

.exam-tips p {
  margin-top: 6px;
  font-size: 12px;
  color: #334155;
  line-height: 1.6;
}

.legend-item {
  font-size: 12px;
  color: #334155;
  display: flex;
  align-items: center;
  gap: 8px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.dot.auth { background: #f59e0b; }
.dot.enc { background: #10b981; }
.dot.plain { background: #94a3b8; }

.mode-stage {
  border: 1px solid #d1d5db;
  border-radius: 14px;
  background: #ffffff;
  padding: 10px;
}

.mode-svg {
  width: 100%;
  height: auto;
}

.base-link {
  stroke: #64748b;
  stroke-width: 4;
  stroke-dasharray: 6 4;
}

.node {
  stroke-width: 1.2;
}

.node.host {
  fill: #e0f2fe;
  stroke: #0ea5e9;
}

.node.gw {
  fill: #ede9fe;
  stroke: #7c3aed;
}

.node-title {
  font-size: 14px;
  font-weight: 700;
  fill: #0f172a;
  text-anchor: middle;
}

.node-sub {
  font-size: 12px;
  fill: #334155;
  text-anchor: middle;
}

.tunnel-zone {
  fill: rgba(30, 64, 175, 0.08);
  stroke: #1d4ed8;
  stroke-dasharray: 8 6;
  stroke-width: 2;
}

.tunnel-label {
  font-size: 12px;
  fill: #1d4ed8;
  text-anchor: middle;
  font-weight: 700;
}

.flow-packet {
  fill: #f97316;
  stroke: #9a3412;
  stroke-width: 1.2;
}

.flow-label {
  text-anchor: middle;
  fill: #fff;
  font-size: 12px;
  font-weight: 700;
}

.ike-stage {
  display: grid;
  grid-template-columns: minmax(180px, 1fr) 1.4fr minmax(180px, 1fr);
  gap: 12px;
}

.peer-col {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #ffffff;
  padding: 12px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.peer-col.active {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.18);
}

.peer-col h4 {
  margin: 0;
  color: #0f172a;
}

.peer-col p {
  margin: 4px 0 10px;
  font-size: 12px;
  color: #475569;
}

.sa-box {
  border-radius: 8px;
  font-size: 12px;
  padding: 8px 10px;
  margin-top: 8px;
  font-weight: 700;
  border: 1px solid #cbd5e1;
  background: #f8fafc;
}

.sa-box.negotiating { background: #fef3c7; color: #92400e; border-color: #f59e0b; }
.sa-box.established { background: #dcfce7; color: #166534; border-color: #22c55e; }
.sa-box.rekeying { background: #e0e7ff; color: #3730a3; border-color: #6366f1; }

.flow-col {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #ffffff;
  padding: 8px;
  max-height: 270px;
  overflow: auto;
}

.flow-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  border-radius: 8px;
  padding: 8px;
  border: 1px solid transparent;
}

.flow-item + .flow-item {
  margin-top: 6px;
}

.flow-item.done {
  background: #f1f5f9;
}

.flow-item.active {
  border-color: #0ea5e9;
  background: #ecfeff;
}

.flow-index {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  font-weight: 700;
  background: #0ea5e9;
  color: #fff;
  flex-shrink: 0;
}

.flow-title {
  font-size: 13px;
  color: #0f172a;
  font-weight: 700;
}

.flow-sub {
  font-size: 12px;
  color: #334155;
  margin-top: 2px;
}

.detail-card {
  margin-top: 12px;
}

.card-title {
  font-weight: 700;
  color: #0f172a;
}

.detail-title {
  color: #0f172a;
  font-weight: 700;
}

.detail-desc {
  margin-top: 6px;
  color: #334155;
  line-height: 1.7;
}

.chip-row {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

@keyframes pulse-zone {
  0% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.02); opacity: 0.9; }
  100% { transform: scale(1); opacity: 0.6; }
}

@media (max-width: 960px) {
  .packet-row {
    grid-template-columns: 1fr;
  }

  .scope-head,
  .scope-row {
    grid-template-columns: 1fr;
  }

  .legend-grid {
    grid-template-columns: 1fr;
  }

  .ike-stage {
    grid-template-columns: 1fr;
  }
}
</style>