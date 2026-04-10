/**
 * 信息安全 - 多层级知识图谱数据（增强版）
 * 结构: 中心课程 -> 章节 -> 主题 -> 概念/技能
 */

const chapterBlueprints = [
  {
    title: '绪论',
    en: 'Introduction',
    difficulty: 'BEGINNER',
    time: 55,
    topics: [
      { title: '信息安全目标与资产识别', difficulty: 'BEGINNER', time: 22, concepts: ['CIA三元组', '资产与威胁面'], skills: ['安全需求梳理'] },
      { title: '攻击模型与安全机制', difficulty: 'BEGINNER', time: 22, concepts: ['主动/被动攻击', '纵深防御'], skills: ['攻击面分析'] },
      { title: '安全治理与合规基础', difficulty: 'INTERMEDIATE', time: 24, concepts: ['安全策略生命周期', '风险评估方法'], skills: ['风险分级实践'] }
    ]
  },
  {
    title: '密码技术(1) 古典密码',
    en: 'Classical Cryptography',
    difficulty: 'BEGINNER',
    time: 65,
    topics: [
      { title: '古典代换与置换体系', difficulty: 'BEGINNER', time: 24, concepts: ['凯撒/仿射密码', '维吉尼亚密码'], skills: ['手工加解密'] },
      { title: '古典密码分析方法', difficulty: 'INTERMEDIATE', time: 26, concepts: ['频率分析', '已知明文攻击'], skills: ['密钥猜测策略'] },
      { title: '一次一密与现代启发', difficulty: 'INTERMEDIATE', time: 20, concepts: ['完美保密', '密钥空间与熵'], skills: ['安全性对比报告'] }
    ]
  },
  {
    title: '密码技术(2) 对称加密技术',
    en: 'Symmetric Encryption',
    difficulty: 'INTERMEDIATE',
    time: 75,
    topics: [
      { title: '分组密码基础与DES/AES', difficulty: 'INTERMEDIATE', time: 28, concepts: ['混淆与扩散', '轮函数结构'], skills: ['AES参数配置'] },
      { title: '工作模式与实现细节', difficulty: 'INTERMEDIATE', time: 30, concepts: ['ECB/CBC/CTR/GCM', 'IV与随机数'], skills: ['模式选型实践'] },
      { title: '流密码与随机序列', difficulty: 'INTERMEDIATE', time: 24, concepts: ['同步流与自同步流', '密钥流安全性'], skills: ['随机性检验'] }
    ]
  },
  {
    title: '密码技术(3) 公钥密码技术',
    en: 'Public-Key Cryptography',
    difficulty: 'ADVANCED',
    time: 85,
    topics: [
      { title: '数论基础与RSA体系', difficulty: 'ADVANCED', time: 32, concepts: ['模幂运算', 'RSA密钥生成'], skills: ['RSA参数验证'] },
      { title: '离散对数与ECC', difficulty: 'ADVANCED', time: 28, concepts: ['有限域群', '椭圆曲线安全性'], skills: ['ECC曲线选型'] },
      { title: '数字签名与PKI', difficulty: 'ADVANCED', time: 30, concepts: ['签名与验签流程', '证书链与信任锚'], skills: ['证书链排错'] }
    ]
  },
  {
    title: '消息认证',
    en: 'Message Authentication',
    difficulty: 'INTERMEDIATE',
    time: 70,
    topics: [
      { title: '消息完整性与Hash函数', difficulty: 'INTERMEDIATE', time: 24, concepts: ['抗碰撞性', 'SHA家族'], skills: ['完整性校验脚本'] },
      { title: 'MAC与HMAC方案', difficulty: 'INTERMEDIATE', time: 24, concepts: ['密钥相关认证', '重放保护'], skills: ['HMAC接口签名'] },
      { title: '认证协议设计问题', difficulty: 'ADVANCED', time: 26, concepts: ['反射攻击', '会话绑定'], skills: ['协议漏洞定位'] }
    ]
  },
  {
    title: '实体认证',
    en: 'Entity Authentication',
    difficulty: 'INTERMEDIATE',
    time: 65,
    topics: [
      { title: '口令与挑战应答', difficulty: 'INTERMEDIATE', time: 24, concepts: ['盐值与慢哈希', '挑战应答协议'], skills: ['口令策略设计'] },
      { title: '多因素与生物特征认证', difficulty: 'INTERMEDIATE', time: 22, concepts: ['认证因子分类', '误识率与拒识率'], skills: ['MFA方案配置'] },
      { title: '认证会话安全', difficulty: 'ADVANCED', time: 24, concepts: ['会话固定攻击', '令牌失效机制'], skills: ['会话安全加固'] }
    ]
  },
  {
    title: '密钥管理',
    en: 'Key Management',
    difficulty: 'ADVANCED',
    time: 80,
    topics: [
      { title: '密钥生命周期与分发', difficulty: 'ADVANCED', time: 28, concepts: ['生成/存储/销毁', '密钥轮换策略'], skills: ['密钥托管规范'] },
      { title: '密钥协商协议', difficulty: 'ADVANCED', time: 30, concepts: ['Diffie-Hellman协商', '前向安全性PFS'], skills: ['协商参数审计'] },
      { title: '证书体系与信任模型', difficulty: 'ADVANCED', time: 28, concepts: ['X.509证书结构', 'CRL/OCSP机制'], skills: ['证书吊销排查'] }
    ]
  },
  {
    title: '网络层安全 IPSec',
    en: 'IPSec',
    difficulty: 'ADVANCED',
    time: 75,
    topics: [
      { title: 'IPSec体系与安全关联', difficulty: 'ADVANCED', time: 26, concepts: ['SPD/SAD', '安全关联SA'], skills: ['IPSec策略编排'] },
      { title: 'AH/ESP与工作模式', difficulty: 'ADVANCED', time: 28, concepts: ['传输模式', '隧道模式'], skills: ['抓包识别AH/ESP'] },
      { title: 'IKE协商流程', difficulty: 'ADVANCED', time: 28, concepts: ['IKEv1/v2阶段', '重协商机制'], skills: ['IKE故障排查'] }
    ]
  },
  {
    title: '传输层安全',
    en: 'Transport Layer Security',
    difficulty: 'ADVANCED',
    time: 75,
    topics: [
      { title: 'SSL/TLS握手协议', difficulty: 'ADVANCED', time: 30, concepts: ['握手消息序列', '密钥派生'], skills: ['TLS握手抓包分析'] },
      { title: 'TLS记录层与密码套件', difficulty: 'ADVANCED', time: 26, concepts: ['记录封装', '套件选择原则'], skills: ['弱套件下线'] },
      { title: 'HTTPS部署与攻击防护', difficulty: 'ADVANCED', time: 28, concepts: ['中间人攻击防护', '证书透明度'], skills: ['HTTPS安全基线'] }
    ]
  },
  {
    title: '电子邮件安全',
    en: 'Email Security',
    difficulty: 'INTERMEDIATE',
    time: 65,
    topics: [
      { title: '电子邮件安全威胁', difficulty: 'INTERMEDIATE', time: 22, concepts: ['钓鱼与伪造', '邮件追踪风险'], skills: ['邮件头溯源'] },
      { title: 'PGP安全体系', difficulty: 'INTERMEDIATE', time: 24, concepts: ['混合加密封装', 'Web of Trust'], skills: ['PGP密钥管理'] },
      { title: 'S/MIME与企业邮件防护', difficulty: 'INTERMEDIATE', time: 24, concepts: ['S/MIME签名加密', '网关防护策略'], skills: ['企业邮件加密落地'] }
    ]
  },
  {
    title: '电子商务安全协议 SET',
    en: 'SET Protocol',
    difficulty: 'ADVANCED',
    time: 80,
    topics: [
      { title: 'SET参与方与流程', difficulty: 'ADVANCED', time: 28, concepts: ['持卡人/商家/支付网关', '交易流程编排'], skills: ['交易链路建模'] },
      { title: '双重签名与支付隐私', difficulty: 'ADVANCED', time: 30, concepts: ['双重签名机制', '订单与支付分离'], skills: ['签名验证实现'] },
      { title: '协议演进与现代支付安全', difficulty: 'ADVANCED', time: 26, concepts: ['SET局限性', '3DS与Token化'], skills: ['支付安全评估'] }
    ]
  }
]

function chapterId(index) {
  return `sec-ch${index}`
}

function topicId(chapterIndex, topicIndex) {
  return `sec-t${chapterIndex}-${topicIndex}`
}

function leafId(chapterIndex, topicIndex, leafIndex) {
  return `sec-l${chapterIndex}-${topicIndex}-${leafIndex}`
}

const chapterDefs = chapterBlueprints.map((chapter, index) => ({
  id: chapterId(index + 1),
  title: `第${index + 1}章 ${chapter.title}`,
  en: chapter.en,
  difficulty: chapter.difficulty,
  time: chapter.time
}))

const topicDefs = []
const leafDefs = []

chapterBlueprints.forEach((chapter, chapterIndex0) => {
  const chapterIndex = chapterIndex0 + 1

  chapter.topics.forEach((topic, topicIndex0) => {
    const topicIndex = topicIndex0 + 1
    const tId = topicId(chapterIndex, topicIndex)

    topicDefs.push({
      id: tId,
      chapterId: chapterId(chapterIndex),
      title: `${chapterIndex}.${topicIndex} ${topic.title}`,
      difficulty: topic.difficulty,
      time: topic.time,
      chapterNo: chapterIndex,
      topicNo: topicIndex
    })

    let leafIndex = 1

    topic.concepts.forEach((name) => {
      leafDefs.push({
        id: leafId(chapterIndex, topicIndex, leafIndex++),
        topicId: tId,
        title: name,
        nodeType: 'CONCEPT',
        difficulty: topic.difficulty,
        time: 12,
        chapterNo: chapterIndex
      })
    })

    topic.skills.forEach((name) => {
      leafDefs.push({
        id: leafId(chapterIndex, topicIndex, leafIndex++),
        topicId: tId,
        title: name,
        nodeType: 'SKILL',
        difficulty: topic.difficulty,
        time: 15,
        chapterNo: chapterIndex
      })
    })
  })
})

const nodes = [
  {
    id: 'sec-root',
    label: '信息安全',
    englishName: 'Information Security',
    nodeType: 'CHAPTER',
    moduleType: 'INFORMATION_SECURITY',
    difficulty: 'BEGINNER',
    estimatedTime: 780,
    description: '信息安全课程中心节点，向外发散到11章并延展到主题与概念/技能层。',
    isCore: true,
    completed: false,
    progress: 0
  },
  ...chapterDefs.map(ch => ({
    id: ch.id,
    label: ch.title,
    englishName: ch.en,
    nodeType: 'CHAPTER',
    moduleType: 'INFORMATION_SECURITY',
    difficulty: ch.difficulty,
    estimatedTime: ch.time,
    description: `${ch.title}对应课程PDF章节内容。`,
    isCore: true,
    completed: false,
    progress: 0
  })),
  ...topicDefs.map(tp => ({
    id: tp.id,
    label: tp.title,
    englishName: tp.title,
    nodeType: 'TOPIC',
    moduleType: 'INFORMATION_SECURITY',
    difficulty: tp.difficulty,
    estimatedTime: tp.time,
    description: `${tp.title}是本章关键学习主题。`,
    isCore: true,
    completed: false,
    progress: 0
  })),
  ...leafDefs.map(leaf => ({
    id: leaf.id,
    label: leaf.title,
    englishName: leaf.title,
    nodeType: leaf.nodeType,
    moduleType: 'INFORMATION_SECURITY',
    difficulty: leaf.difficulty,
    estimatedTime: leaf.time,
    description: `${leaf.title}用于建立可考核的知识点/技能点。`,
    isCore: leaf.nodeType === 'CONCEPT',
    completed: false,
    progress: 0
  }))
]

const edges = []
let edgeId = 1

function pushEdge(source, target, type, label) {
  edges.push({
    id: `is-e${edgeId++}`,
    source,
    target,
    type,
    label
  })
}

// 一级发散: 章节归属中心节点
chapterDefs.forEach(ch => pushEdge(ch.id, 'sec-root', 'PART_OF', '属于'))

// 二级发散: 主题归属章节
topicDefs.forEach(tp => pushEdge(tp.id, tp.chapterId, 'PART_OF', '属于'))

// 三级发散: 概念/技能归属主题
leafDefs.forEach(leaf => pushEdge(leaf.id, leaf.topicId, 'PART_OF', '属于'))

// 学习主线: 章节前序
for (let i = 1; i < chapterDefs.length; i++) {
  pushEdge(chapterId(i), chapterId(i + 1), 'PREREQUISITE', '前序')
}

// 学习主线: 章内主题前序
chapterDefs.forEach((_, index0) => {
  const chapterNo = index0 + 1
  pushEdge(topicId(chapterNo, 1), topicId(chapterNo, 2), 'PREREQUISITE', '前序')
  pushEdge(topicId(chapterNo, 2), topicId(chapterNo, 3), 'PREREQUISITE', '前序')
})

// 章内叶子节点前序（让层级联系更明显）
leafDefs.forEach((leaf) => {
  const siblings = leafDefs.filter(l => l.topicId === leaf.topicId)
  siblings.sort((a, b) => a.id.localeCompare(b.id))
  for (let i = 0; i < siblings.length - 1; i++) {
    if (siblings[i].id === leaf.id) {
      pushEdge(siblings[i].id, siblings[i + 1].id, 'PREREQUISITE', '前序')
      break
    }
  }
})

// 跨章节主题关联
const topicLinks = [
  ['sec-t3-2', 'sec-t4-1', 'PREREQUISITE'],
  ['sec-t4-3', 'sec-t7-3', 'PREREQUISITE'],
  ['sec-t5-2', 'sec-t6-1', 'PREREQUISITE'],
  ['sec-t7-2', 'sec-t9-1', 'PREREQUISITE'],
  ['sec-t8-3', 'sec-t9-1', 'RELATED'],
  ['sec-t9-2', 'sec-t10-3', 'RELATED'],
  ['sec-t5-3', 'sec-t11-2', 'INFERENCE'],
  ['sec-t4-2', 'sec-t11-1', 'INFERENCE'],
  ['sec-t2-3', 'sec-t3-1', 'INFERENCE'],
  ['sec-t1-3', 'sec-t7-1', 'RELATED']
]

const leafLinks = [
  ['sec-l3-2-2', 'sec-l8-2-2', 'RELATED'],
  ['sec-l4-3-2', 'sec-l7-3-1', 'RELATED'],
  ['sec-l7-2-2', 'sec-l9-1-2', 'PREREQUISITE'],
  ['sec-l5-2-1', 'sec-l10-3-1', 'RELATED'],
  ['sec-l4-1-2', 'sec-l11-2-1', 'INFERENCE'],
  ['sec-l8-3-1', 'sec-l9-1-1', 'RELATED']
]

topicLinks.forEach(([s, t, type]) => pushEdge(s, t, type, type === 'PREREQUISITE' ? '前序' : (type === 'INFERENCE' ? '推理' : '关联')))
leafLinks.forEach(([s, t, type]) => pushEdge(s, t, type, type === 'PREREQUISITE' ? '前序' : (type === 'INFERENCE' ? '推理' : '关联')))

const informationSecurityKnowledgeGraph = {
  courseId: 'information-security',
  title: '信息安全',
  englishTitle: 'Information Security',
  nodes,
  edges
}

export default informationSecurityKnowledgeGraph
