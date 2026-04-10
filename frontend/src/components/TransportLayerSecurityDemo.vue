<template>
  <div class="tls-demo">
    <div class="demo-header">
      <h3>传输层安全（TLS）动图演示（第9章）</h3>
      <p>围绕 TLS 握手建链、证书可信验证、记录层加密保护三个核心过程，帮助你把抓包字段和安全机制一一对应。</p>
    </div>

    <el-tabs v-model="activePanel" class="tls-tabs">
      <el-tab-pane label="TLS 握手时序" name="handshake">
        <div class="toolbar">
          <el-radio-group v-model="tlsVersion" size="small" @change="resetHandshake">
            <el-radio-button label="tls12">TLS 1.2</el-radio-button>
            <el-radio-button label="tls13">TLS 1.3</el-radio-button>
          </el-radio-group>
          <el-button size="small" type="primary" @click="startAutoHandshake" :disabled="hsPlaying">全流程自动</el-button>
          <el-button size="small" @click="toggleHandshake" :disabled="hsStep < 0">{{ hsPlaying ? '暂停' : '继续' }}</el-button>
          <el-button size="small" @click="prevHandshake" :disabled="hsStep <= 0">上一步</el-button>
          <el-button size="small" @click="nextHandshake" :disabled="hsStep >= handshakeSteps.length - 1">下一步</el-button>
          <el-button size="small" @click="resetHandshake">重置</el-button>
          <el-tag type="warning">Step {{ Math.max(hsStep + 1, 0) }} / {{ handshakeSteps.length }}</el-tag>
        </div>

        <div class="handshake-stage">
          <div class="endpoint client" :class="{ active: sideFocus.includes('client') }">
            <h4>Client</h4>
            <p>浏览器 / App</p>
            <div class="state-chip" :class="clientState.class">{{ clientState.text }}</div>
          </div>

          <div class="timeline-col">
            <div
              v-for="(s, idx) in handshakeSteps"
              :key="s.key"
              :class="['timeline-item', { done: idx < hsStep, active: idx === hsStep }]"
            >
              <span class="idx">{{ idx + 1 }}</span>
              <div>
                <div class="title">{{ s.title }}</div>
                <div class="pkt">{{ s.packet }}</div>
              </div>
            </div>
          </div>

          <div class="endpoint server" :class="{ active: sideFocus.includes('server') }">
            <h4>Server</h4>
            <p>HTTPS 站点</p>
            <div class="state-chip" :class="serverState.class">{{ serverState.text }}</div>
          </div>
        </div>

        <el-card shadow="never" class="explain-card">
          <template #header>
            <div class="card-title">当前步骤解析</div>
          </template>
          <p class="focus-title">{{ hsCurrentTitle }}</p>
          <p class="focus-desc">{{ hsCurrentDesc }}</p>
          <div class="chip-line">
            <el-tag :type="forwardSecrecy ? 'success' : 'info'">PFS: {{ forwardSecrecy ? 'Yes (ECDHE)' : 'Pending' }}</el-tag>
            <el-tag type="info">Cipher: {{ currentCipher }}</el-tag>
            <el-tag :type="appDataReady ? 'success' : 'warning'">应用数据: {{ appDataReady ? '可加密传输' : '尚未就绪' }}</el-tag>
          </div>
          <pre class="packet-snippet">{{ hsCurrentSnippet }}</pre>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="证书链与校验" name="cert">
        <div class="toolbar">
          <el-select v-model="certScenario" size="small" style="width: 220px" @change="applyCertScenario">
            <el-option label="场景A: 合法证书链" value="ok" />
            <el-option label="场景B: 域名不匹配" value="hostname" />
            <el-option label="场景C: 证书已过期" value="expired" />
            <el-option label="场景D: 吊销风险" value="revoked" />
          </el-select>
          <el-button size="small" type="primary" @click="runCertCheck" :disabled="certRunning">执行校验</el-button>
          <el-button size="small" @click="resetCertCheck">重置</el-button>
        </div>

        <div class="cert-stage">
          <div class="cert-chain">
            <div class="cert-box root">Root CA</div>
            <div class="cert-arrow">签发</div>
            <div class="cert-box inter">Intermediate CA</div>
            <div class="cert-arrow">签发</div>
            <div class="cert-box leaf">server.example.edu</div>
          </div>

          <div class="check-grid">
            <div v-for="(check, idx) in certChecks" :key="check.key" class="check-item">
              <div class="check-main">
                <span class="check-name">{{ idx + 1 }}. {{ check.name }}</span>
                <span :class="['check-result', check.status]">{{ statusLabel(check.status) }}</span>
              </div>
              <div class="check-note">{{ check.note }}</div>
            </div>
          </div>

          <el-alert
            :title="certConclusion.title"
            :description="certConclusion.desc"
            :type="certConclusion.type"
            :closable="false"
            show-icon
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="记录层保护" name="record">
        <div class="toolbar">
          <el-radio-group v-model="recordMode" size="small" @change="resetRecordDemo">
            <el-radio-button label="aead">AEAD (TLS 1.3)</el-radio-button>
            <el-radio-button label="legacy">CBC + HMAC (TLS 1.2)</el-radio-button>
          </el-radio-group>
          <el-button size="small" type="primary" @click="startRecordDemo" :disabled="recordPlaying">自动播放</el-button>
          <el-button size="small" @click="toggleRecordDemo" :disabled="recordStep < 0">{{ recordPlaying ? '暂停' : '继续' }}</el-button>
          <el-button size="small" @click="prevRecordStep" :disabled="recordStep <= 0">上一步</el-button>
          <el-button size="small" @click="nextRecordStep" :disabled="recordStep >= recordPipeline.length - 1">下一步</el-button>
          <el-button size="small" @click="resetRecordDemo">重置</el-button>
          <el-tag type="warning">Step {{ Math.max(recordStep + 1, 0) }} / {{ recordPipeline.length }}</el-tag>
        </div>

        <div class="record-stage">
          <div class="record-pipeline">
            <div v-for="(step, idx) in recordPipeline" :key="step.key" :class="['pipe-step', { active: idx <= recordStep }]">
              <div class="pipe-title">{{ step.title }}</div>
              <div class="pipe-desc">{{ step.desc }}</div>
            </div>
          </div>

          <div class="record-detail-grid">
            <el-card shadow="never" class="record-detail-card">
              <template #header>
                <div class="card-title">当前步骤在做什么</div>
              </template>
              <p class="record-detail-title">{{ recordCurrent.title }}</p>
              <p class="record-detail-desc">{{ recordCurrent.detail }}</p>
              <div class="record-io">
                <div>
                  <div class="record-io-label">输入</div>
                  <pre class="record-code">{{ recordCurrent.input }}</pre>
                </div>
                <div>
                  <div class="record-io-label">输出</div>
                  <pre class="record-code">{{ recordCurrent.output }}</pre>
                </div>
              </div>
            </el-card>

            <el-card shadow="never" class="record-detail-card">
              <template #header>
                <div class="card-title">字段保护视图</div>
              </template>
              <div class="record-matrix-head">
                <span>字段</span>
                <span>加密</span>
                <span>完整性认证</span>
                <span>说明</span>
              </div>
              <div v-for="row in recordFieldRows" :key="row.field" class="record-matrix-row">
                <span class="record-field-name">{{ row.field }}</span>
                <span :class="['matrix-chip', row.enc ? 'yes' : 'no']">{{ row.enc ? '是' : '否' }}</span>
                <span :class="['matrix-chip', row.auth ? 'yes' : 'no']">{{ row.auth ? '是' : '否' }}</span>
                <span class="record-field-note">{{ row.note }}</span>
              </div>
            </el-card>
          </div>

          <div class="record-frame" :class="recordMode">
            <div :class="['seg', 'header', { active: recordStep >= 1 }]">Record Header</div>
            <div :class="['seg', 'payload', { active: recordStep >= 2 }]">{{ recordMode === 'aead' ? 'Ciphertext Payload' : 'Encrypted Payload' }}</div>
            <div :class="['seg', 'tag', { active: recordStep >= 3 }]">{{ recordMode === 'aead' ? 'Auth Tag' : 'MAC' }}</div>
            <div :class="['seg', 'iv', { active: recordStep >= 3 }]" v-if="recordMode === 'legacy'">IV</div>
          </div>

          <el-alert
            :title="recordFlowSummary"
            :description="recordSecurityHint"
            type="success"
            :closable="false"
            show-icon
            style="margin-top: 12px;"
          />

          <div class="record-note">
            <h4>机制说明</h4>
            <p>{{ recordExplainPrimary }}</p>
            <p>{{ recordExplainSecondary }}</p>
            <p>{{ recordExamTip }}</p>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'

const activePanel = ref('handshake')

const tlsVersion = ref('tls13')
const hsStep = ref(-1)
const hsPlaying = ref(false)
let hsTimer = null

const handshakeMap = {
  tls13: [
    {
      key: 'ch',
      title: 'ClientHello',
      packet: 'supported_versions, cipher_suites, key_share',
      desc: '客户端给出支持版本、套件和 ECDHE 参数，发起安全协商。',
      focus: ['client', 'server'],
      cState: 'neg',
      sState: 'wait',
      pfs: false,
      appReady: false,
      cipher: 'TLS_AES_128_GCM_SHA256',
      snippet: 'ClientHello\n  Version: TLS 1.3\n  Cipher Suites: TLS_AES_128_GCM_SHA256...\n  KeyShare: x25519'
    },
    {
      key: 'sh-ee-cert',
      title: 'ServerHello + EncryptedExtensions + Certificate',
      packet: 'selected_version, key_share, cert_chain',
      desc: '服务端选择参数并下发证书链，后续握手消息进入加密态。',
      focus: ['server'],
      cState: 'verify',
      sState: 'neg',
      pfs: true,
      appReady: false,
      cipher: 'TLS_AES_128_GCM_SHA256',
      snippet: 'ServerHello\n  Version: TLS 1.3\n  KeyShare: x25519\nCertificate\n  CN=server.example.edu'
    },
    {
      key: 'cert-verify-finished',
      title: 'CertificateVerify + Finished',
      packet: 'signature + handshake transcript MAC',
      desc: '服务端证明私钥持有权并完成握手摘要校验，客户端可确认身份真实性。',
      focus: ['server', 'client'],
      cState: 'verify',
      sState: 'ready',
      pfs: true,
      appReady: false,
      cipher: 'TLS_AES_128_GCM_SHA256',
      snippet: 'CertificateVerify\n  Signature: rsa_pss_rsae_sha256\nFinished\n  verify_data: ...'
    },
    {
      key: 'client-finished',
      title: 'Client Finished',
      packet: 'Finished',
      desc: '客户端验证服务端证书链后发送 Finished，握手完成。',
      focus: ['client'],
      cState: 'ready',
      sState: 'ready',
      pfs: true,
      appReady: true,
      cipher: 'TLS_AES_128_GCM_SHA256',
      snippet: 'Finished\n  verify_data: ...\n[Handshake Complete]'
    },
    {
      key: 'appdata',
      title: 'Application Data',
      packet: 'TLSCiphertext(application_data)',
      desc: '应用数据在记录层中被加密并附带认证标签，实现机密性与完整性。',
      focus: ['client', 'server'],
      cState: 'ready',
      sState: 'ready',
      pfs: true,
      appReady: true,
      cipher: 'TLS_AES_128_GCM_SHA256',
      snippet: 'TLSCiphertext\n  opaque encrypted_record[...]\n  tag: 16 bytes'
    }
  ],
  tls12: [
    {
      key: 'ch12',
      title: 'ClientHello',
      packet: 'version, random, cipher_suites',
      desc: '客户端发送随机数和套件列表，准备协商。',
      focus: ['client', 'server'],
      cState: 'neg',
      sState: 'wait',
      pfs: false,
      appReady: false,
      cipher: 'TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256',
      snippet: 'ClientHello\n  Version: TLS 1.2\n  Random: ...'
    },
    {
      key: 'sh-cert12',
      title: 'ServerHello + Certificate + ServerKeyExchange',
      packet: 'selected_cipher, cert_chain, ECDHE params',
      desc: '服务端返回证书并发送密钥交换参数。',
      focus: ['server'],
      cState: 'verify',
      sState: 'neg',
      pfs: true,
      appReady: false,
      cipher: 'TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256',
      snippet: 'ServerHello\nCertificate\nServerKeyExchange\n  EC Diffie-Hellman params'
    },
    {
      key: 'cke-ccs-fin',
      title: 'ClientKeyExchange + ChangeCipherSpec + Finished',
      packet: 'premaster/material + verify_data',
      desc: '客户端生成主密钥并切换到加密通信。',
      focus: ['client'],
      cState: 'ready',
      sState: 'neg',
      pfs: true,
      appReady: false,
      cipher: 'TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256',
      snippet: 'ClientKeyExchange\nChangeCipherSpec\nFinished'
    },
    {
      key: 's-ccs-fin',
      title: 'Server ChangeCipherSpec + Finished',
      packet: 'verify_data',
      desc: '服务端确认握手摘要一致，双方进入会话密钥保护状态。',
      focus: ['server', 'client'],
      cState: 'ready',
      sState: 'ready',
      pfs: true,
      appReady: true,
      cipher: 'TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256',
      snippet: 'ChangeCipherSpec\nFinished\n[Handshake Complete]'
    },
    {
      key: 'app12',
      title: 'Application Data',
      packet: 'TLS Record',
      desc: '应用数据通过记录层安全传输。',
      focus: ['client', 'server'],
      cState: 'ready',
      sState: 'ready',
      pfs: true,
      appReady: true,
      cipher: 'TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256',
      snippet: 'TLS Record\n  type=application_data\n  encrypted_fragment[...]'
    }
  ]
}

const handshakeSteps = computed(() => handshakeMap[tlsVersion.value])
const hsCurrent = computed(() => (hsStep.value < 0 ? null : handshakeSteps.value[hsStep.value]))
const sideFocus = computed(() => hsCurrent.value?.focus || [])

const clientState = computed(() => {
  const s = hsCurrent.value?.cState || 'idle'
  if (s === 'neg') return { text: '协商中', class: 'neg' }
  if (s === 'verify') return { text: '验证证书中', class: 'verify' }
  if (s === 'ready') return { text: '握手完成', class: 'ready' }
  return { text: '未开始', class: 'idle' }
})

const serverState = computed(() => {
  const s = hsCurrent.value?.sState || 'idle'
  if (s === 'wait') return { text: '等待协商', class: 'neg' }
  if (s === 'neg') return { text: '协商中', class: 'neg' }
  if (s === 'ready') return { text: '握手完成', class: 'ready' }
  return { text: '未开始', class: 'idle' }
})

const hsCurrentTitle = computed(() => hsCurrent.value?.title || '尚未开始')
const hsCurrentDesc = computed(() => hsCurrent.value?.desc || '点击“全流程自动”或“下一步”查看 TLS 建链过程。')
const hsCurrentSnippet = computed(() => hsCurrent.value?.snippet || '等待握手步骤...')
const forwardSecrecy = computed(() => hsCurrent.value?.pfs || false)
const appDataReady = computed(() => hsCurrent.value?.appReady || false)
const currentCipher = computed(() => hsCurrent.value?.cipher || '-')

function startAutoHandshake() {
  resetHandshake()
  hsStep.value = 0
  hsPlaying.value = true
  hsTimer = setInterval(() => {
    if (hsStep.value < handshakeSteps.value.length - 1) {
      hsStep.value += 1
    } else {
      stopHandshake()
    }
  }, 1250)
}

function stopHandshake() {
  if (hsTimer) {
    clearInterval(hsTimer)
    hsTimer = null
  }
  hsPlaying.value = false
}

function toggleHandshake() {
  if (hsPlaying.value) {
    stopHandshake()
    return
  }
  if (hsStep.value < 0) hsStep.value = 0
  hsPlaying.value = true
  hsTimer = setInterval(() => {
    if (hsStep.value < handshakeSteps.value.length - 1) {
      hsStep.value += 1
    } else {
      stopHandshake()
    }
  }, 1250)
}

function nextHandshake() {
  if (hsStep.value < handshakeSteps.value.length - 1) hsStep.value += 1
}

function prevHandshake() {
  if (hsStep.value > 0) hsStep.value -= 1
}

function resetHandshake() {
  stopHandshake()
  hsStep.value = -1
}

const certScenario = ref('ok')
const certRunning = ref(false)
const certChecks = ref([])
let certTimer = null

const certScenarioConfig = {
  ok: {
    checks: [
      { key: 'sig', name: '证书签名链验证', note: 'Leaf <- Intermediate <- Root 均验证通过。', status: 'pending' },
      { key: 'host', name: '域名匹配', note: 'SAN 包含 server.example.edu。', status: 'pending' },
      { key: 'time', name: '有效期检查', note: '当前时间位于 notBefore/notAfter 区间。', status: 'pending' },
      { key: 'revoke', name: '吊销状态检查', note: 'OCSP/CRL 未发现吊销记录。', status: 'pending' }
    ],
    result: { title: '证书可信，连接继续', desc: '浏览器显示安全锁，允许继续 TLS 握手。', type: 'success' }
  },
  hostname: {
    checks: [
      { key: 'sig', name: '证书签名链验证', note: '签名链通过。', status: 'pending' },
      { key: 'host', name: '域名匹配', note: '访问域名与证书 SAN 不匹配。', status: 'pending' },
      { key: 'time', name: '有效期检查', note: '证书时间合法。', status: 'pending' },
      { key: 'revoke', name: '吊销状态检查', note: '无吊销记录。', status: 'pending' }
    ],
    result: { title: '证书告警：域名不匹配', desc: '应阻断或提示用户高风险，防止中间人攻击。', type: 'warning' }
  },
  expired: {
    checks: [
      { key: 'sig', name: '证书签名链验证', note: '签名链通过。', status: 'pending' },
      { key: 'host', name: '域名匹配', note: '域名匹配成功。', status: 'pending' },
      { key: 'time', name: '有效期检查', note: '证书已过期，存在安全风险。', status: 'pending' },
      { key: 'revoke', name: '吊销状态检查', note: '未查询到吊销信息。', status: 'pending' }
    ],
    result: { title: '证书告警：证书过期', desc: '客户端应拒绝自动信任，需更新证书。', type: 'error' }
  },
  revoked: {
    checks: [
      { key: 'sig', name: '证书签名链验证', note: '签名链通过。', status: 'pending' },
      { key: 'host', name: '域名匹配', note: '域名匹配成功。', status: 'pending' },
      { key: 'time', name: '有效期检查', note: '证书仍在有效期内。', status: 'pending' },
      { key: 'revoke', name: '吊销状态检查', note: 'OCSP 返回 revoked。', status: 'pending' }
    ],
    result: { title: '证书告警：证书已吊销', desc: '应立即终止连接，避免使用失效私钥对应证书。', type: 'error' }
  }
}

function applyCertScenario() {
  resetCertCheck()
}

function resetCertCheck() {
  if (certTimer) {
    clearInterval(certTimer)
    certTimer = null
  }
  certRunning.value = false
  certChecks.value = certScenarioConfig[certScenario.value].checks.map((c) => ({ ...c }))
}

function runCertCheck() {
  resetCertCheck()
  certRunning.value = true
  let idx = 0
  certTimer = setInterval(() => {
    if (idx >= certChecks.value.length) {
      certRunning.value = false
      clearInterval(certTimer)
      certTimer = null
      return
    }
    const row = certChecks.value[idx]
    const fail =
      (certScenario.value === 'hostname' && row.key === 'host') ||
      (certScenario.value === 'expired' && row.key === 'time') ||
      (certScenario.value === 'revoked' && row.key === 'revoke')
    row.status = fail ? 'fail' : 'pass'
    idx += 1
  }, 700)
}

const certConclusion = computed(() => {
  const rows = certChecks.value
  if (!rows.length || rows.every((r) => r.status === 'pending')) {
    return { title: '等待校验执行', desc: '点击“执行校验”查看证书验证全过程。', type: 'info' }
  }
  if (rows.some((r) => r.status === 'fail')) {
    return certScenarioConfig[certScenario.value].result
  }
  return certScenarioConfig.ok.result
})

function statusLabel(s) {
  if (s === 'pass') return '通过'
  if (s === 'fail') return '失败'
  return '待检查'
}

const recordMode = ref('aead')
const recordStep = ref(-1)
const recordPlaying = ref(false)
let recordTimer = null

const recordPipeline = computed(() => (
  recordMode.value === 'aead'
    ? [
      {
        key: 'p1',
        title: '1. 明文准备',
        desc: '应用层数据进入记录层，准备封装。',
        detail: '将 HTTP 报文等应用数据切成 TLS record 可处理的明文片段。',
        input: 'HTTP Request / Response 明文',
        output: 'Plaintext Fragment'
      },
      {
        key: 'p2',
        title: '2. 组装头部与 AAD',
        desc: '构造 Record Header，并作为 AAD。',
        detail: 'Record Header 不加密，但会被认证，防止类型、长度等被篡改。',
        input: 'Plaintext + Record Header + Seq/Nonce',
        output: 'AEAD 输入（待加密）'
      },
      {
        key: 'p3',
        title: '3. AEAD 加密认证',
        desc: '一次完成加密和完整性认证。',
        detail: '使用 AES-GCM 或 ChaCha20-Poly1305 生成密文和认证标签 Tag。',
        input: 'Plaintext + AAD + Key + Nonce',
        output: 'Ciphertext + Auth Tag'
      },
      {
        key: 'p4',
        title: '4. 发送记录',
        desc: '发送 Header + Ciphertext + Tag。',
        detail: '接收端先验证 Tag，失败直接丢弃；成功后再解密恢复明文。',
        input: 'Header | Ciphertext | Tag',
        output: '发送到网络'
      }
    ]
    : [
      {
        key: 'p1',
        title: '1. 明文准备',
        desc: '准备 TLS 1.2 明文分片。',
        detail: '先把应用层数据整理为 record 明文块。',
        input: 'HTTP Request / Response 明文',
        output: 'Plaintext Fragment'
      },
      {
        key: 'p2',
        title: '2. 先做 HMAC',
        desc: '对明文做 MAC 校验值。',
        detail: '传统流程里先算 HMAC，再与明文一起进入加密阶段。',
        input: 'Plaintext + HMAC Key',
        output: 'Plaintext || MAC'
      },
      {
        key: 'p3',
        title: '3. CBC 加密',
        desc: '使用 IV 对数据块加密。',
        detail: '对 Plaintext||MAC(含填充) 做 CBC 加密得到密文。',
        input: 'Plaintext||MAC + IV + ENC Key',
        output: 'Ciphertext'
      },
      {
        key: 'p4',
        title: '4. 发送记录',
        desc: '发送 Header + IV + Ciphertext。',
        detail: '接收端先解密再验 MAC；实现不当会引入 padding oracle 风险。',
        input: 'Header | IV | Ciphertext',
        output: '发送到网络'
      }
    ]
))

const recordCurrent = computed(() => {
  if (recordStep.value < 0) {
    return {
      title: '尚未开始',
      detail: '点击“自动播放”或“下一步”，观察记录层如何把明文变成可安全传输的 TLS Record。',
      input: '应用层明文',
      output: '等待封装'
    }
  }
  return recordPipeline.value[recordStep.value]
})

const recordFieldRows = computed(() => (
  recordMode.value === 'aead'
    ? [
      { field: 'Record Header', enc: false, auth: true, note: '不加密，但作为 AAD 参与认证。' },
      { field: '应用数据 Payload', enc: true, auth: true, note: '核心业务数据同时获得机密性和完整性。' },
      { field: 'Auth Tag', enc: false, auth: true, note: '用于验证篡改与伪造。' },
      { field: '隐式序列号/Nonce', enc: false, auth: true, note: '参与 AEAD 计算，防重放与重复 nonce。' }
    ]
    : [
      { field: 'Record Header', enc: false, auth: false, note: '历史模式下通常不纳入 MAC。' },
      { field: '应用数据 Payload', enc: true, auth: true, note: '通过 MAC + CBC 组合获得保护。' },
      { field: 'MAC 值', enc: true, auth: true, note: 'MAC 本身随密文一起传输。' },
      { field: 'IV', enc: false, auth: false, note: '通常明文发送，主要用于分组加密随机化。' }
    ]
))

const recordExplainPrimary = computed(() => (
  recordMode.value === 'aead'
    ? 'TLS 1.3 默认使用 AEAD（如 AES-GCM/ChaCha20-Poly1305），避免传统“先加密再认证”组合带来的实现风险。'
    : 'TLS 1.2 历史上存在 CBC + HMAC 组合，需特别处理填充和 MAC 验证顺序，否则可能引入 padding oracle 风险。'
))

const recordExplainSecondary = computed(() => (
  recordMode.value === 'aead'
    ? 'AEAD 模式下，认证标签验证失败必须直接丢弃记录，不能把解密错误信息暴露给攻击者。'
    : '现代部署建议优先协商 AEAD 套件，逐步淘汰易受实现细节影响的旧组合。'
))

const recordFlowSummary = computed(() => (
  recordMode.value === 'aead'
    ? 'AEAD 一句话: 明文 + AAD + Nonce -> Ciphertext + Tag'
    : 'Legacy 一句话: 明文 -> HMAC -> CBC 加密 -> 发送密文'
))

const recordSecurityHint = computed(() => (
  recordMode.value === 'aead'
    ? '接收端必须先验 Tag 再解密，避免将错误细节暴露给攻击者。'
    : '旧模式的风险主要来自实现细节，尤其是填充错误处理与 MAC 验证时序。'
))

const recordExamTip = computed(() => (
  recordMode.value === 'aead'
    ? '答题关键词: AEAD、AAD、Tag、同时保证机密性与完整性、TLS 1.3 默认。'
    : '答题关键词: MAC-then-Encrypt、CBC、padding oracle 风险、现代系统建议迁移 AEAD。'
))

function startRecordDemo() {
  resetRecordDemo()
  recordPlaying.value = true
  recordStep.value = 0
  recordTimer = setInterval(() => {
    if (recordStep.value < recordPipeline.value.length - 1) {
      recordStep.value += 1
    } else {
      stopRecordDemo()
    }
  }, 900)
}

function stopRecordDemo() {
  if (recordTimer) {
    clearInterval(recordTimer)
    recordTimer = null
  }
  recordPlaying.value = false
}

function toggleRecordDemo() {
  if (recordPlaying.value) {
    stopRecordDemo()
    return
  }
  if (recordStep.value < 0) recordStep.value = 0
  recordPlaying.value = true
  recordTimer = setInterval(() => {
    if (recordStep.value < recordPipeline.value.length - 1) {
      recordStep.value += 1
    } else {
      stopRecordDemo()
    }
  }, 900)
}

function nextRecordStep() {
  if (recordStep.value < recordPipeline.value.length - 1) {
    recordStep.value += 1
  }
}

function prevRecordStep() {
  if (recordStep.value > 0) {
    recordStep.value -= 1
  }
}

function resetRecordDemo() {
  stopRecordDemo()
  recordStep.value = -1
}

resetCertCheck()

onUnmounted(() => {
  stopHandshake()
  if (certTimer) clearInterval(certTimer)
  stopRecordDemo()
})
</script>

<style scoped lang="scss">
.tls-demo {
  background: linear-gradient(145deg, #f8fafc 0%, #f0fdf4 48%, #eff6ff 100%);
  border: 1px solid #bfdbfe;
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

.handshake-stage {
  display: grid;
  grid-template-columns: minmax(170px, 1fr) 1.5fr minmax(170px, 1fr);
  gap: 12px;
}

.endpoint {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  padding: 12px;
  background: #fff;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.endpoint.active {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(14, 116, 144, 0.18);
}

.endpoint h4 {
  margin: 0;
  color: #0f172a;
}

.endpoint p {
  margin: 4px 0 10px;
  font-size: 12px;
  color: #475569;
}

.state-chip {
  border-radius: 999px;
  padding: 5px 10px;
  display: inline-flex;
  border: 1px solid #cbd5e1;
  font-size: 12px;
  font-weight: 700;
  color: #334155;
  background: #f8fafc;
}

.state-chip.neg { background: #fef3c7; color: #92400e; border-color: #f59e0b; }
.state-chip.verify { background: #dbeafe; color: #1e3a8a; border-color: #60a5fa; }
.state-chip.ready { background: #dcfce7; color: #166534; border-color: #22c55e; }

.timeline-col {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #fff;
  padding: 8px;
  max-height: 300px;
  overflow: auto;
}

.timeline-item {
  display: flex;
  gap: 9px;
  padding: 8px;
  border-radius: 8px;
  border: 1px solid transparent;
}

.timeline-item + .timeline-item {
  margin-top: 6px;
}

.timeline-item.done {
  background: #f1f5f9;
}

.timeline-item.active {
  background: #ecfeff;
  border-color: #06b6d4;
}

.idx {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #0ea5e9;
  color: #fff;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.title {
  font-size: 13px;
  color: #0f172a;
  font-weight: 700;
}

.pkt {
  margin-top: 2px;
  font-size: 12px;
  color: #334155;
}

.explain-card {
  margin-top: 12px;
}

.card-title {
  font-weight: 700;
  color: #0f172a;
}

.focus-title {
  color: #0f172a;
  font-weight: 700;
}

.focus-desc {
  margin-top: 6px;
  color: #334155;
  line-height: 1.7;
}

.chip-line {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.packet-snippet {
  margin-top: 10px;
  border-radius: 10px;
  background: #0f172a;
  color: #e2e8f0;
  padding: 10px;
  font-size: 12px;
  line-height: 1.5;
  overflow: auto;
}

.cert-stage {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #fff;
  padding: 12px;
}

.cert-chain {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.cert-box {
  border-radius: 10px;
  padding: 10px 14px;
  font-weight: 700;
  font-size: 13px;
  border: 1px solid #cbd5e1;
}

.cert-box.root { background: #e0f2fe; color: #0c4a6e; }
.cert-box.inter { background: #ede9fe; color: #4c1d95; }
.cert-box.leaf { background: #dcfce7; color: #14532d; }

.cert-arrow {
  font-size: 12px;
  color: #475569;
  font-weight: 700;
}

.check-grid {
  display: grid;
  gap: 8px;
  margin-bottom: 12px;
}

.check-item {
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 8px 10px;
}

.check-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.check-name {
  font-size: 13px;
  color: #1e293b;
  font-weight: 700;
}

.check-result {
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 700;
}

.check-result.pending { background: #e2e8f0; color: #334155; }
.check-result.pass { background: #dcfce7; color: #166534; }
.check-result.fail { background: #fee2e2; color: #991b1b; }

.check-note {
  margin-top: 4px;
  font-size: 12px;
  color: #475569;
}

.record-stage {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #fff;
  padding: 12px;
}

.record-pipeline {
  display: grid;
  grid-template-columns: repeat(4, minmax(120px, 1fr));
  gap: 8px;
}

.record-detail-grid {
  margin-top: 12px;
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 10px;
}

.record-detail-card :deep(.el-card__body) {
  padding-top: 10px;
}

.record-detail-title {
  font-size: 13px;
  color: #0f172a;
  font-weight: 700;
}

.record-detail-desc {
  margin-top: 6px;
  font-size: 12px;
  color: #334155;
  line-height: 1.65;
}

.record-io {
  margin-top: 10px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.record-io-label {
  font-size: 12px;
  color: #475569;
  font-weight: 700;
}

.record-code {
  margin-top: 5px;
  background: #0f172a;
  color: #e2e8f0;
  border-radius: 8px;
  padding: 8px;
  font-size: 12px;
  line-height: 1.5;
  overflow: auto;
}

.record-matrix-head,
.record-matrix-row {
  display: grid;
  grid-template-columns: 1.2fr 0.7fr 0.9fr 1.8fr;
  gap: 6px;
  align-items: center;
}

.record-matrix-head {
  font-size: 12px;
  color: #334155;
  font-weight: 700;
  background: #f1f5f9;
  border-radius: 8px;
  padding: 7px 8px;
}

.record-matrix-row {
  margin-top: 6px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 7px 8px;
  font-size: 12px;
}

.record-field-name {
  color: #0f172a;
  font-weight: 700;
}

.record-field-note {
  color: #475569;
}

.matrix-chip {
  border-radius: 999px;
  display: inline-flex;
  justify-content: center;
  width: 30px;
  padding: 1px 0;
  font-weight: 700;
}

.matrix-chip.yes {
  background: #dcfce7;
  color: #166534;
}

.matrix-chip.no {
  background: #fee2e2;
  color: #991b1b;
}

.pipe-step {
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  background: #f8fafc;
  padding: 8px;
  transition: all 0.2s ease;
}

.pipe-step.active {
  border-color: #06b6d4;
  background: #ecfeff;
}

.pipe-title {
  font-size: 12px;
  color: #0f172a;
  font-weight: 700;
}

.pipe-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #475569;
  line-height: 1.5;
}

.record-frame {
  margin-top: 12px;
  border: 1px dashed #94a3b8;
  border-radius: 10px;
  padding: 8px;
  display: grid;
  gap: 8px;
  grid-template-columns: 1fr 2fr 1fr;
}

.record-frame.legacy {
  grid-template-columns: 1fr 1.8fr 1fr 0.8fr;
}

.seg {
  border-radius: 8px;
  padding: 12px 8px;
  text-align: center;
  font-size: 12px;
  font-weight: 700;
  opacity: 0.55;
  transition: all 0.25s ease;
}

.seg.active {
  opacity: 1;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(15, 23, 42, 0.12);
}

.seg.header { background: #e2e8f0; color: #1e293b; }
.seg.payload { background: #bfdbfe; color: #1e3a8a; }
.seg.tag { background: #bbf7d0; color: #14532d; }
.seg.iv { background: #fecdd3; color: #881337; }

.record-note {
  margin-top: 12px;
  border-radius: 10px;
  border: 1px solid #dbeafe;
  background: #f8fafc;
  padding: 10px 12px;
}

.record-note h4 {
  margin: 0;
  font-size: 13px;
  color: #0f172a;
}

.record-note p {
  margin-top: 6px;
  font-size: 12px;
  color: #334155;
  line-height: 1.7;
}

@media (max-width: 980px) {
  .handshake-stage {
    grid-template-columns: 1fr;
  }

  .record-detail-grid,
  .record-io,
  .record-matrix-head,
  .record-matrix-row {
    grid-template-columns: 1fr;
  }

  .record-pipeline {
    grid-template-columns: 1fr;
  }

  .record-frame,
  .record-frame.legacy {
    grid-template-columns: 1fr;
  }
}
</style>
