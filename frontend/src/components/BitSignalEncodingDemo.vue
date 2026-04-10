<template>
  <div class="bit-encoding-demo">
    <div class="demo-header">
      <h3>比特到信号编码演示</h3>
      <p>输入比特串后，观察不同线路编码（NRZ-L / Manchester / Differential Manchester）的波形差异。</p>
    </div>

    <div class="control-row">
      <el-input
        v-model="bitInput"
        maxlength="16"
        placeholder="请输入0/1比特串，例如 10110010"
        @input="sanitizeBits"
        style="width: 280px"
      />

      <el-select v-model="encodingType" style="width: 230px">
        <el-option label="NRZ-L 编码" value="nrz" />
        <el-option label="Manchester 编码" value="manchester" />
        <el-option label="差分 Manchester 编码" value="diff-manchester" />
      </el-select>

      <el-button size="small" @click="togglePlay">{{ isPlaying ? '暂停' : '播放' }}</el-button>
      <el-button size="small" @click="prevBit" :disabled="currentBitIndex === 0">上一步</el-button>
      <el-button size="small" type="primary" @click="nextBit" :disabled="currentBitIndex >= bitCount - 1">下一步</el-button>
      <el-button size="small" @click="resetDemo">重置</el-button>
      <el-tag type="info">Bit {{ currentBitIndex + 1 }} / {{ bitCount }}</el-tag>
    </div>

    <div class="wave-panel">
      <svg :width="svgWidth" :height="svgHeight" class="wave-svg">
        <line :x1="leftPad" :y1="highY" :x2="svgWidth - rightPad" :y2="highY" class="guide-line" />
        <line :x1="leftPad" :y1="lowY" :x2="svgWidth - rightPad" :y2="lowY" class="guide-line" />
        <line :x1="leftPad" :y1="midY" :x2="svgWidth - rightPad" :y2="midY" class="axis-line" />

        <line
          v-for="(x, idx) in bitBoundaries"
          :key="`boundary-${idx}`"
          :x1="x"
          :y1="topPad"
          :x2="x"
          :y2="svgHeight - bottomPad"
          class="bit-boundary"
        />

        <rect
          :x="highlightX"
          :y="topPad"
          :width="cellWidth"
          :height="svgHeight - topPad - bottomPad"
          class="highlight-rect"
        />

        <polyline :points="wavePoints" class="signal-wave" />

        <text v-for="(bit, idx) in bits" :key="`bit-${idx}`" :x="leftPad + idx * cellWidth + cellWidth / 2" :y="svgHeight - 12" class="bit-label">
          {{ bit }}
        </text>

        <text :x="10" :y="highY + 4" class="level-label">高电平</text>
        <text :x="10" :y="lowY + 4" class="level-label">低电平</text>
      </svg>
    </div>

    <div class="explain-box">
      <h4>{{ encodingTitle }}</h4>
      <p>{{ encodingDescription }}</p>
      <ul>
        <li v-for="(tip, idx) in encodingTips" :key="idx">{{ tip }}</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch } from 'vue'

const bitInput = ref('10110010')
const encodingType = ref('nrz')
const currentBitIndex = ref(0)
const isPlaying = ref(false)
let timer = null

const leftPad = 60
const rightPad = 20
const topPad = 20
const bottomPad = 40
const cellWidth = 58
const svgHeight = 260

const bits = computed(() => bitInput.value.split(''))
const bitCount = computed(() => bits.value.length || 1)
const svgWidth = computed(() => leftPad + rightPad + bitCount.value * cellWidth)

const highY = 70
const lowY = 170
const midY = (highY + lowY) / 2

const bitBoundaries = computed(() => {
  const arr = []
  for (let i = 0; i <= bitCount.value; i++) {
    arr.push(leftPad + i * cellWidth)
  }
  return arr
})

const highlightX = computed(() => leftPad + currentBitIndex.value * cellWidth)

function sanitizeBits() {
  let sanitized = (bitInput.value || '').replace(/[^01]/g, '')
  if (!sanitized) sanitized = '10110010'
  bitInput.value = sanitized
  if (currentBitIndex.value >= sanitized.length) {
    currentBitIndex.value = sanitized.length - 1
  }
}

function togglePlay() {
  isPlaying.value = !isPlaying.value
  if (isPlaying.value) startPlay()
  else stopPlay()
}

function startPlay() {
  if (timer) return
  timer = setInterval(() => {
    if (currentBitIndex.value < bitCount.value - 1) {
      currentBitIndex.value += 1
    } else {
      stopPlay()
      isPlaying.value = false
    }
  }, 900)
}

function stopPlay() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function nextBit() {
  if (currentBitIndex.value < bitCount.value - 1) currentBitIndex.value += 1
}

function prevBit() {
  if (currentBitIndex.value > 0) currentBitIndex.value -= 1
}

function resetDemo() {
  currentBitIndex.value = 0
  stopPlay()
  isPlaying.value = false
}

function levelY(level) {
  return level === 'H' ? highY : lowY
}

const wavePoints = computed(() => {
  const arr = []

  if (encodingType.value === 'nrz') {
    bits.value.forEach((bit, i) => {
      const y = bit === '1' ? highY : lowY
      const x0 = leftPad + i * cellWidth
      const x1 = x0 + cellWidth

      if (i === 0) {
        arr.push(`${x0},${y}`)
      } else {
        const prevY = bits.value[i - 1] === '1' ? highY : lowY
        if (prevY !== y) {
          arr.push(`${x0},${prevY}`)
          arr.push(`${x0},${y}`)
        }
      }

      arr.push(`${x1},${y}`)
    })

    return arr.join(' ')
  }

  if (encodingType.value === 'manchester') {
    bits.value.forEach((bit, i) => {
      const x0 = leftPad + i * cellWidth
      const xm = x0 + cellWidth / 2
      const x1 = x0 + cellWidth
      const startLevel = bit === '1' ? 'H' : 'L'
      const endLevel = bit === '1' ? 'L' : 'H'
      const yStart = levelY(startLevel)
      const yEnd = levelY(endLevel)

      if (i === 0) {
        arr.push(`${x0},${yStart}`)
      } else {
        const prevBit = bits.value[i - 1]
        const prevEndLevel = prevBit === '1' ? 'L' : 'H'
        const prevY = levelY(prevEndLevel)
        if (prevY !== yStart) {
          arr.push(`${x0},${prevY}`)
          arr.push(`${x0},${yStart}`)
        }
      }

      arr.push(`${xm},${yStart}`)
      arr.push(`${xm},${yEnd}`)
      arr.push(`${x1},${yEnd}`)
    })

    return arr.join(' ')
  }

  // differential manchester
  let level = 'H'
  bits.value.forEach((bit, i) => {
    const x0 = leftPad + i * cellWidth
    const xm = x0 + cellWidth / 2
    const x1 = x0 + cellWidth

    // bit=0: bit boundary transition, bit=1: no transition at boundary
    if (bit === '0') {
      level = level === 'H' ? 'L' : 'H'
    }

    const yStart = levelY(level)
    const midLevel = level === 'H' ? 'L' : 'H'
    const yMid = levelY(midLevel)

    if (i === 0) {
      arr.push(`${x0},${yStart}`)
    } else {
      const prevY = parseFloat(arr[arr.length - 1].split(',')[1])
      if (prevY !== yStart) {
        arr.push(`${x0},${prevY}`)
        arr.push(`${x0},${yStart}`)
      }
    }

    arr.push(`${xm},${yStart}`)
    arr.push(`${xm},${yMid}`)
    arr.push(`${x1},${yMid}`)

    level = midLevel
  })

  return arr.join(' ')
})

const encodingTitle = computed(() => {
  if (encodingType.value === 'nrz') return 'NRZ-L 编码说明'
  if (encodingType.value === 'manchester') return 'Manchester 编码说明'
  return '差分 Manchester 编码说明'
})

const encodingDescription = computed(() => {
  if (encodingType.value === 'nrz') {
    return 'NRZ-L（Non-Return-to-Zero Level）用固定高/低电平表示1和0。实现简单、带宽利用率高，但长时间不翻转会带来时钟同步困难。'
  }
  if (encodingType.value === 'manchester') {
    return 'Manchester编码在每个比特中间一定发生一次电平翻转，既携带数据又携带时钟信息，抗同步问题能力强，但频谱开销较大。'
  }
  return '差分Manchester编码在比特中间总有翻转；是否在比特起始翻转表示数据值。它对电平极性反转更不敏感，常用于可靠传输场景。'
})

const encodingTips = computed(() => {
  if (encodingType.value === 'nrz') {
    return [
      '映射示例：1=高电平，0=低电平（本演示约定）',
      '优点：编码规则直观、硬件实现简单',
      '缺点：连续相同比特会缺少边沿，接收端时钟恢复困难'
    ]
  }

  if (encodingType.value === 'manchester') {
    return [
      '每个bit中点必有跳变，天然携带时钟信息',
      '常见约定：1表示高到低，0表示低到高',
      '代价是等效码元变化增多，所需带宽更高'
    ]
  }

  return [
    '中点跳变固定存在；起始是否跳变用于区分0/1',
    '相比普通Manchester，更强调“跳变关系”而非绝对电平',
    '对线路极性倒置更鲁棒，工程上较实用'
  ]
})

watch(bitInput, sanitizeBits)

onMounted(() => {
  sanitizeBits()
})

onUnmounted(() => {
  stopPlay()
})
</script>

<style scoped lang="scss">
.bit-encoding-demo {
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

.control-row {
  margin-top: 14px;
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.wave-panel {
  margin-top: 16px;
  padding: 10px;
  border: 1px solid #e5edf7;
  border-radius: 10px;
  background: linear-gradient(180deg, #fbfdff, #f6faff);
  overflow-x: auto;
}

.wave-svg {
  display: block;
}

.guide-line {
  stroke: #d7e2f0;
  stroke-width: 1;
  stroke-dasharray: 5 4;
}

.axis-line {
  stroke: #9ab2cc;
  stroke-width: 1;
}

.bit-boundary {
  stroke: #edf2f8;
  stroke-width: 1;
}

.highlight-rect {
  fill: rgba(24, 144, 255, 0.12);
  transition: x 0.35s ease;
}

.signal-wave {
  fill: none;
  stroke: #ff6b35;
  stroke-width: 3;
  stroke-linejoin: round;
  stroke-linecap: round;
}

.bit-label {
  text-anchor: middle;
  fill: #334155;
  font-size: 13px;
  font-weight: 600;
}

.level-label {
  fill: #64748b;
  font-size: 12px;
}

.explain-box {
  margin-top: 14px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8fbff;
  border: 1px solid #deebff;

  h4 {
    margin: 0 0 8px;
    color: #1d4f91;
  }

  p {
    margin: 0 0 8px;
    color: #425466;
    line-height: 1.7;
  }

  ul {
    margin: 0;
    padding-left: 18px;
    color: #4b5563;
    line-height: 1.7;
  }
}
</style>
