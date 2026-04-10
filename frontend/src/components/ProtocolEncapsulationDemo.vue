<template>
  <div class="encapsulation-demo">
    <div class="demo-header">
      <h3>五层协议封装与拆解演示</h3>
      <p>展示数据从发送端逐层封装，经网络传输后在接收端逐层拆解的完整过程。</p>
    </div>

    <div class="controls">
      <el-radio-group v-model="demoMode" size="small" @change="handleModeChange">
        <el-radio-button label="auto">全流程演示</el-radio-button>
        <el-radio-button label="step">逐步演示</el-radio-button>
      </el-radio-group>

      <el-button size="small" @click="togglePlay" :disabled="demoMode === 'step'">
        {{ isPlaying ? '暂停' : '播放' }}
      </el-button>
      <el-button size="small" @click="prevStep" :disabled="currentStep === 0">上一步</el-button>
      <el-button size="small" type="primary" @click="nextStep" :disabled="currentStep === steps.length - 1">下一步</el-button>
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-tag type="info">步骤 {{ currentStep + 1 }} / {{ steps.length }}</el-tag>
    </div>

    <div class="scene" @click="handleSceneClick">
      <div class="endpoint sender">
        <h4>发送端</h4>
        <div
          class="layer"
          :class="{ active: currentStepInfo.side === 'sender' && currentStepInfo.layer === idx }"
          v-for="(name, idx) in layers"
          :key="`s-${name}`"
        >
          <span class="layer-index">{{ idx + 1 }}</span>
          <span>{{ name }}</span>
        </div>
      </div>

      <div class="network-cloud">
        <div class="cloud-title">网络传输</div>
      </div>

      <div class="endpoint receiver">
        <h4>接收端</h4>
        <div
          class="layer"
          :class="{ active: currentStepInfo.side === 'receiver' && currentStepInfo.layer === idx }"
          v-for="(name, idx) in layers"
          :key="`r-${name}`"
        >
          <span class="layer-index">{{ idx + 1 }}</span>
          <span>{{ name }}</span>
        </div>
      </div>

      <div
        class="packet"
        :style="packetStyle"
      >
        {{ currentPacketLabel }}
      </div>
    </div>

    <div class="packet-structure">
      <div class="structure-header">
        <h4>本步报文结构（从左到右）</h4>
        <el-tag type="success">{{ operationText }}</el-tag>
      </div>

      <div class="structure-track">
        <div
          class="segment"
          v-for="seg in currentStructure"
          :key="seg.key"
          :class="[`seg-${seg.key}`]"
        >
          <div class="seg-title">{{ seg.title }}</div>
          <div class="seg-type">{{ seg.type }}</div>
        </div>
      </div>

      <div class="changes-row">
        <div class="change-item">
          <strong>本步新增：</strong>
          <span v-if="addedUnits.length === 0">无</span>
          <el-tag v-for="item in addedUnits" :key="`add-${item.key}`" size="small" type="success">{{ item.title }}</el-tag>
        </div>
        <div class="change-item">
          <strong>本步移除：</strong>
          <span v-if="removedUnits.length === 0">无</span>
          <el-tag v-for="item in removedUnits" :key="`remove-${item.key}`" size="small" type="danger">{{ item.title }}</el-tag>
        </div>
      </div>

      <el-table :data="activeFieldRows" stripe border size="small" class="fields-table">
        <el-table-column prop="owner" label="所属层/段" width="130" />
        <el-table-column prop="field" label="字段" width="170" />
        <el-table-column prop="meaning" label="作用" />
      </el-table>
    </div>

    <div class="step-info">
      <el-alert :title="currentStepInfo.title" :description="currentStepInfo.description" type="success" :closable="false" show-icon />
      <div class="step-details">
        <h4>关键观察点</h4>
        <ul>
          <li v-for="(tip, idx) in currentStepInfo.tips" :key="idx">{{ tip }}</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const layers = ['应用层', '传输层', '网络层', '数据链路层', '物理层']

const steps = [
  {
    title: '1. 应用层生成数据',
    description: '应用层根据业务需求生成原始数据，例如HTTP请求、DNS查询或聊天消息。此时数据只关心“业务语义”，还没有网络传输需要的地址、端口和链路信息。',
    tips: ['关键词：原始业务数据 Data', '这一层主要回答“我要传什么内容”', '常见协议：HTTP、DNS、SMTP、FTP'],
    side: 'sender',
    layer: 0,
    label: 'Data'
  },
  {
    title: '2. 传输层封装',
    description: '传输层给数据加上TCP/UDP头部，形成Segment。TCP会引入端口号、序号、确认号、窗口等控制字段，用于可靠传输和流量控制；UDP则更轻量，强调低开销。',
    tips: ['关键词：端口号、可靠性、复用分用', 'TCP重可靠，UDP重实时', '这一层回答“交给哪个进程”'],
    side: 'sender',
    layer: 1,
    label: 'Segment'
  },
  {
    title: '3. 网络层封装',
    description: '网络层继续封装IP头部，形成Packet。IP头携带源/目的IP地址，使数据能够跨网络路由。路由器主要工作在该层，按照目标IP选择下一跳。',
    tips: ['关键词：IP地址、路由、下一跳', '这一层回答“要发到哪台主机”', '常见协议：IPv4、IPv6、ICMP'],
    side: 'sender',
    layer: 2,
    label: 'Packet'
  },
  {
    title: '4. 数据链路层封装',
    description: '数据链路层将Packet封装成Frame，添加帧头/帧尾（如MAC地址、FCS校验）。它负责“同一链路上的节点间传输”，并通过差错检测提升链路可靠性。',
    tips: ['关键词：MAC地址、帧、CRC/FCS', '这一层回答“在当前链路怎么送”', '交换机主要关注该层地址'],
    side: 'sender',
    layer: 3,
    label: 'Frame'
  },
  {
    title: '5. 物理层发送',
    description: '物理层把Frame转换成电信号/光信号/无线电波，以比特流形式在介质上传输。此阶段不理解“帧内容”，只负责比特的编码、调制与传输。',
    tips: ['关键词：比特流、编码、调制', '这一层回答“如何把0和1送出去”', '常见介质：双绞线、光纤、无线'],
    side: 'sender',
    layer: 4,
    label: 'Bits'
  },
  {
    title: '6. 网络中传输',
    description: '比特流在物理介质中传播，经过中间设备逐跳转发。每一跳都可能发生“链路层重新封装”，但网络层目标IP通常保持不变（除NAT等特殊场景）。',
    tips: ['关键词：逐跳转发', '链路层头部可能每一跳都会变化', '网络层地址决定全局路径'],
    side: 'network',
    layer: 4,
    label: 'Bits'
  },
  {
    title: '7. 接收方物理层接收',
    description: '接收端物理层接收信号并还原为比特流，再交给数据链路层继续处理。到这里为止，系统还不知道应用数据内容，只完成“信号到比特”的恢复。',
    tips: ['关键词：解调、还原、比特同步', '这是拆解流程的起点', '先恢复形式，再恢复语义'],
    side: 'receiver',
    layer: 4,
    label: 'Bits'
  },
  {
    title: '8. 数据链路层拆解',
    description: '接收方数据链路层检查帧完整性（如FCS），去掉链路层头尾后得到Packet。若校验失败可能丢弃或触发重传机制（依赖上层协议策略）。',
    tips: ['关键词：帧校验、去头去尾', '先验完整性，再上交', '恢复到网络层可识别的Packet'],
    side: 'receiver',
    layer: 3,
    label: 'Packet'
  },
  {
    title: '9. 网络层拆解',
    description: '网络层验证目的IP与本机匹配后，去掉IP头并把Segment交给传输层。若目的IP不匹配，本机通常不会继续上交到应用层。',
    tips: ['关键词：目的IP检查', '这一层决定“是不是发给我”', '去掉IP头后交付传输层'],
    side: 'receiver',
    layer: 2,
    label: 'Segment'
  },
  {
    title: '10. 传输层拆解',
    description: '传输层根据端口号把数据交给正确应用进程；TCP还会进行有序重组、去重、确认等处理。最终去掉传输层头部，恢复出应用数据Data。',
    tips: ['关键词：端口分用、重组、确认', '这一层决定“交给哪个应用”', '可靠性控制主要发生在TCP场景'],
    side: 'receiver',
    layer: 1,
    label: 'Data'
  },
  {
    title: '11. 应用层还原',
    description: '应用层拿到原始业务数据并按协议语义解析，例如浏览器解析HTTP响应、邮件客户端解析SMTP/IMAP内容。至此，端到端通信完成闭环。',
    tips: ['关键词：语义解析、业务处理', '封装是“自上而下”，拆解是“自下而上”', '记忆口诀：发时加头，收时拆头'],
    side: 'receiver',
    layer: 0,
    label: 'Data'
  }
]

const currentStep = ref(0)
const isPlaying = ref(true)
const demoMode = ref('auto')
let timer = null

const segmentCatalog = {
  data: {
    key: 'data',
    title: '应用数据',
    type: 'Payload',
    fields: [
      { owner: '应用数据', field: 'Content/Data', meaning: '真正要传输的业务内容，如HTTP请求体、聊天消息、DNS查询。' }
    ]
  },
  tcp: {
    key: 'tcp',
    title: 'TCP头',
    type: 'Header',
    fields: [
      { owner: '传输层', field: 'Src Port / Dst Port', meaning: '标识源进程和目标进程，实现复用与分用。' },
      { owner: '传输层', field: 'Seq / Ack', meaning: '保证有序传输、确认应答和重传机制。' },
      { owner: '传输层', field: 'Flags(SYN/ACK/FIN)', meaning: '控制连接建立、确认和释放。' },
      { owner: '传输层', field: 'Window', meaning: '流量控制，防止接收方缓存被压垮。' }
    ]
  },
  ip: {
    key: 'ip',
    title: 'IP头',
    type: 'Header',
    fields: [
      { owner: '网络层', field: 'Src IP / Dst IP', meaning: '标识源主机与目标主机，支撑跨网路由。' },
      { owner: '网络层', field: 'TTL / Hop Limit', meaning: '限制报文生存跳数，避免路由环路无限转发。' },
      { owner: '网络层', field: 'Protocol', meaning: '指示上层协议类型，如TCP=6、UDP=17。' }
    ]
  },
  mac: {
    key: 'mac',
    title: 'MAC头',
    type: 'Header',
    fields: [
      { owner: '数据链路层', field: 'Dst MAC / Src MAC', meaning: '同一链路内定位下一跳网卡地址。' },
      { owner: '数据链路层', field: 'EtherType', meaning: '标识上层封装协议，常见如IPv4/IPv6。' }
    ]
  },
  fcs: {
    key: 'fcs',
    title: 'FCS尾',
    type: 'Trailer',
    fields: [
      { owner: '数据链路层', field: 'FCS/CRC', meaning: '帧级差错检测，接收端可据此校验完整性。' }
    ]
  },
  bits: {
    key: 'bits',
    title: '比特流',
    type: 'Signal',
    fields: [
      { owner: '物理层', field: 'Bit Encoding', meaning: '将0/1编码为电压、光脉冲或无线信号。' },
      { owner: '物理层', field: 'Clock Sync', meaning: '接收端依据时钟恢复比特边界。' }
    ]
  }
}

const structureByStep = [
  ['data'],
  ['tcp', 'data'],
  ['ip', 'tcp', 'data'],
  ['mac', 'ip', 'tcp', 'data', 'fcs'],
  ['bits'],
  ['bits'],
  ['bits'],
  ['ip', 'tcp', 'data'],
  ['tcp', 'data'],
  ['data'],
  ['data']
]

const currentStepInfo = computed(() => steps[currentStep.value])
const currentPacketLabel = computed(() => steps[currentStep.value].label)
const currentStructure = computed(() => structureByStep[currentStep.value].map((key) => segmentCatalog[key]))
const previousStructure = computed(() => {
  if (currentStep.value === 0) return []
  return structureByStep[currentStep.value - 1].map((key) => segmentCatalog[key])
})

const addedUnits = computed(() => {
  const prevKeys = new Set(previousStructure.value.map((x) => x.key))
  return currentStructure.value.filter((x) => !prevKeys.has(x.key))
})

const removedUnits = computed(() => {
  const nowKeys = new Set(currentStructure.value.map((x) => x.key))
  return previousStructure.value.filter((x) => !nowKeys.has(x.key))
})

const activeFieldRows = computed(() => {
  return currentStructure.value.flatMap((seg) => seg.fields)
})

const operationText = computed(() => {
  if (currentStep.value === 0) return '生成原始业务数据'
  if (currentStep.value >= 1 && currentStep.value <= 4) return '逐层封装：持续添加头/尾字段'
  if (currentStep.value === 5 || currentStep.value === 6) return '链路中传输：以比特流形态传播'
  if (currentStep.value >= 7 && currentStep.value <= 9) return '逐层拆封：持续去除头/尾字段'
  return '应用层还原业务数据'
})

const layerTopMap = ['13%', '28%', '43%', '58%', '73%']

const packetStyle = computed(() => {
  const step = steps[currentStep.value]
  let left = '15%'
  if (step.side === 'network') left = '50%'
  if (step.side === 'receiver') left = '85%'

  return {
    left,
    top: layerTopMap[step.layer]
  }
})

function play() {
  if (timer) return
  timer = setInterval(() => {
    if (currentStep.value < steps.length - 1) {
      currentStep.value += 1
    } else {
      pause()
      isPlaying.value = false
    }
  }, 1800)
}

function pause() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function togglePlay() {
  if (demoMode.value === 'step') return
  isPlaying.value = !isPlaying.value
  if (isPlaying.value) play()
  else pause()
}

function resetDemo() {
  currentStep.value = 0
  if (demoMode.value === 'auto' && isPlaying.value) {
    pause()
    play()
  }
}

function nextStep() {
  if (currentStep.value < steps.length - 1) {
    currentStep.value += 1
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value -= 1
  }
}

function handleSceneClick() {
  if (demoMode.value === 'step') {
    nextStep()
  }
}

function handleModeChange(mode) {
  if (mode === 'step') {
    pause()
    isPlaying.value = false
  } else {
    if (!isPlaying.value) {
      isPlaying.value = true
    }
    play()
  }
}

onMounted(() => {
  play()
})

onUnmounted(() => {
  pause()
})
</script>

<style scoped lang="scss">
.encapsulation-demo {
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
  }
}

.controls {
  margin-top: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.scene {
  margin-top: 16px;
  position: relative;
  min-height: 380px;
  display: grid;
  grid-template-columns: 1fr 180px 1fr;
  gap: 16px;
  align-items: stretch;
}

.endpoint {
  border: 1px solid #dfe6ee;
  border-radius: 10px;
  padding: 12px;
  background: #f9fbfe;

  h4 {
    margin: 0 0 10px;
    color: #334155;
  }

  .layer {
    height: 52px;
    border: 1px dashed #b7c7db;
    border-radius: 8px;
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 0 10px;
    margin-bottom: 10px;
    background: #ffffff;

    .layer-index {
      width: 22px;
      height: 22px;
      border-radius: 50%;
      background: #409eff;
      color: #fff;
      font-size: 12px;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
    }
  }

  .layer.active {
    border-color: #4ea0ff;
    background: #eef6ff;
  }

  .layer:last-child {
    margin-bottom: 0;
  }
}

.packet-structure {
  margin-top: 14px;
  border: 1px solid #e1edff;
  border-radius: 10px;
  background: #f8fbff;
  padding: 12px;
}

.structure-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;

  h4 {
    margin: 0;
    color: #274c77;
    font-size: 14px;
  }
}

.structure-track {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.segment {
  min-width: 118px;
  padding: 8px 10px;
  border-radius: 8px;
  border: 1px solid #c4d7ef;
  background: #ffffff;

  .seg-title {
    font-weight: 700;
    color: #1f3b57;
    font-size: 13px;
  }

  .seg-type {
    margin-top: 3px;
    font-size: 12px;
    color: #5f6b7a;
  }
}

.seg-data {
  border-color: #a5d8ff;
  background: #eef7ff;
}

.seg-tcp {
  border-color: #91e6db;
  background: #ecfffb;
}

.seg-ip {
  border-color: #ffd591;
  background: #fff8ec;
}

.seg-mac,
.seg-fcs {
  border-color: #d3adf7;
  background: #faf2ff;
}

.seg-bits {
  border-color: #ffc9c9;
  background: #fff1f0;
}

.changes-row {
  margin-top: 10px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.change-item {
  border: 1px dashed #cbdcf5;
  border-radius: 8px;
  padding: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  font-size: 13px;
  color: #385170;
}

.fields-table {
  margin-top: 10px;
}

.network-cloud {
  align-self: center;
  justify-self: center;
  width: 160px;
  height: 110px;
  border-radius: 50px;
  background: radial-gradient(circle at 35% 30%, #e8f3ff, #cde5ff);
  border: 1px solid #9ec7f7;
  display: flex;
  align-items: center;
  justify-content: center;

  .cloud-title {
    color: #2d6aa6;
    font-weight: 600;
  }
}

.packet {
  position: absolute;
  transform: translate(-50%, -50%);
  min-width: 92px;
  height: 36px;
  border-radius: 18px;
  background: linear-gradient(90deg, #36cfc9, #1890ff);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 6px 16px rgba(24, 144, 255, 0.28);
  transition: left 0.8s ease, top 0.8s ease;
  z-index: 5;
}

.step-info {
  margin-top: 16px;
}

.step-details {
  margin-top: 10px;
  background: #f8fbff;
  border: 1px solid #e1edff;
  border-radius: 8px;
  padding: 10px 12px;

  h4 {
    margin: 0 0 6px;
    font-size: 14px;
    color: #274c77;
  }

  ul {
    margin: 0;
    padding-left: 18px;
    color: #4b5563;
    line-height: 1.6;
    font-size: 13px;
  }
}

@media (max-width: 980px) {
  .scene {
    grid-template-columns: 1fr;
    min-height: 620px;
  }

  .network-cloud {
    order: 2;
    margin: 4px auto;
  }

  .receiver {
    order: 3;
  }

  .packet {
    left: 50% !important;
  }

  .changes-row {
    grid-template-columns: 1fr;
  }
}
</style>
