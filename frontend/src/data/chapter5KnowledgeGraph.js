/**
 * 计算机网络 - 第5章 网络层 知识图谱数据
 * 基于Excel表格解析生成
 */

// 节点数据
export const chapter5Nodes = [
  // 章节根节点
  {
    id: 'ch5',
    label: '第5章 网络层',
    englishName: 'THE NETWORK LAYER',
    nodeType: 'CHAPTER',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 480,
    description: '网络层是OSI模型的第三层，负责将数据包从源主机传输到目的主机，包括路由选择、拥塞控制等核心功能。',
    isCore: true
  },
  
  // 5.1 网络层的设计问题
  {
    id: 'ch5-1',
    label: '5.1 网络层的设计问题',
    englishName: 'NETWORK LAYER DESIGN ISSUES',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 30,
    description: '网络层设计需要考虑的核心问题，包括存储转发分组交换、提供给传输层的服务、无连接服务与面向连接服务的实现等。',
    isCore: true
  },
  
  // 5.2 路由算法
  {
    id: 'ch5-2',
    label: '5.2 路由算法',
    englishName: 'ROUTING ALGORITHMS',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 90,
    description: '路由算法是网络层的核心，负责确定数据包从源到目的地的最佳路径。',
    isCore: true
  },
  {
    id: 'ch5-2-1',
    label: '5.2.1 概述',
    englishName: 'The Optimality Principle',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 15,
    description: '最优化原则：如果路由器J在从路由器I到路由器K的最优路径上，那么从J到K的最优路径也在同一条路由上。',
    isCore: false
  },
  {
    id: 'ch5-2-2',
    label: '5.2.2 泛洪路由',
    englishName: 'Flooding',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 15,
    description: '泛洪路由是一种简单的路由算法，每个入境数据包被发送到除了到达线路之外的每条出境线路。',
    isCore: false
  },
  {
    id: 'ch5-2-3',
    label: '5.2.3 距离矢量路由',
    englishName: 'Distance Vector Routing',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 20,
    description: '距离矢量路由算法中，每个路由器维护一张表，表中列出了到每个目的地的最佳已知距离和使用的线路。',
    isCore: true
  },
  {
    id: 'ch5-2-4',
    label: '5.2.4 链路状态路由',
    englishName: 'Link State Routing',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 20,
    description: '链路状态路由算法中，每个路由器必须发现它的邻居节点，测量到每个邻居的延迟或开销，构造一个包含所有信息的分组，将此分组发送给所有其他路由器，计算到每个其他路由器的最短路径。',
    isCore: true
  },
  {
    id: 'ch5-2-5',
    label: '5.2.5 层次路由',
    englishName: 'Hierarchical Routing',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 15,
    description: '当网络规模增大时，路由器的路由表也成比例增长。层次路由将路由器划分为区域，每个路由器知道如何路由到自己区域内的目的地，但不知道其他区域的内部结构。',
    isCore: false
  },

  // 5.3 拥塞控制算法
  {
    id: 'ch5-3',
    label: '5.3 拥塞控制算法',
    englishName: 'CONGESTION CONTROL ALGORITHMS',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 45,
    description: '拥塞控制是指防止过多的数据注入网络，使网络中的路由器或链路不致过载。拥塞控制是一个全局性的过程，涉及所有的主机和路由器。',
    isCore: true
  },
  
  // 5.4 服务质量
  {
    id: 'ch5-4',
    label: '5.4 服务质量',
    englishName: 'QUALITY OF SERVICE',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 30,
    description: 'QoS（服务质量）是指网络提供的服务满足用户需求的程度，包括带宽、延迟、抖动、丢包率等指标。',
    isCore: false
  },
  
  // 5.5 网络互联
  {
    id: 'ch5-5',
    label: '5.5 网络互联',
    englishName: 'INTERNETWORKING',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 30,
    description: '网络互联是指将多个不同类型的网络连接起来，形成一个更大的网络。这需要解决不同网络之间的协议转换、地址转换等问题。',
    isCore: true
  },
  
  // 5.6 Internet的网络层
  {
    id: 'ch5-6',
    label: '5.6 Internet的网络层',
    englishName: 'THE NETWORK LAYER IN THE INTERNET',
    nodeType: 'TOPIC',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 90,
    description: 'Internet网络层的核心是IP协议，它定义了数据包的格式、寻址方案和路由机制。',
    isCore: true
  },
  {
    id: 'ch5-6-1',
    label: '5.6.1 IPv4协议',
    englishName: 'The IP Version4 Protocol',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 25,
    description: 'IPv4是Internet协议的第四版，使用32位地址，是目前Internet上使用最广泛的网络层协议。',
    isCore: true
  },
  {
    id: 'ch5-6-2',
    label: '5.6.2 IP地址',
    englishName: 'IP Addresses',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 20,
    description: 'IP地址是分配给网络设备的数字标识符，用于在网络中唯一标识设备。IPv4地址为32位，通常用点分十进制表示。',
    isCore: true
  },
  {
    id: 'ch5-6-3',
    label: '5.6.3 IPv6协议',
    englishName: 'IP Version6',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 20,
    description: 'IPv6是Internet协议的第六版，使用128位地址，解决了IPv4地址耗尽的问题，并提供了更好的安全性和移动性支持。',
    isCore: true
  },
  {
    id: 'ch5-6-4',
    label: '5.6.4 Internet其他协议',
    englishName: 'Internet Control Protocols',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'INTERMEDIATE',
    estimatedTime: 15,
    description: '包括ICMP（Internet控制消息协议）、ARP（地址解析协议）、DHCP（动态主机配置协议）等辅助协议。',
    isCore: false
  },
  {
    id: 'ch5-6-5',
    label: '5.6.5 Internet路由协议',
    englishName: 'OSPF—An Interior Gateway Routing Protocol',
    nodeType: 'CONCEPT',
    moduleType: 'NETWORK_LAYER',
    difficulty: 'ADVANCED',
    estimatedTime: 20,
    description: 'Internet路由协议包括内部网关协议（如OSPF、RIP）和外部网关协议（如BGP），用于在路由器之间交换路由信息。',
    isCore: true
  }
]

// 边（关系）数据
export const chapter5Edges = [
  // 章节包含关系 (PART_OF)
  { id: 'e1', source: 'ch5-1', target: 'ch5', type: 'PART_OF', label: '属于' },
  { id: 'e2', source: 'ch5-2', target: 'ch5', type: 'PART_OF', label: '属于' },
  { id: 'e3', source: 'ch5-3', target: 'ch5', type: 'PART_OF', label: '属于' },
  { id: 'e4', source: 'ch5-4', target: 'ch5', type: 'PART_OF', label: '属于' },
  { id: 'e5', source: 'ch5-5', target: 'ch5', type: 'PART_OF', label: '属于' },
  { id: 'e6', source: 'ch5-6', target: 'ch5', type: 'PART_OF', label: '属于' },
  
  // 路由算法子节点
  { id: 'e7', source: 'ch5-2-1', target: 'ch5-2', type: 'PART_OF', label: '属于' },
  { id: 'e8', source: 'ch5-2-2', target: 'ch5-2', type: 'PART_OF', label: '属于' },
  { id: 'e9', source: 'ch5-2-3', target: 'ch5-2', type: 'PART_OF', label: '属于' },
  { id: 'e10', source: 'ch5-2-4', target: 'ch5-2', type: 'PART_OF', label: '属于' },
  { id: 'e11', source: 'ch5-2-5', target: 'ch5-2', type: 'PART_OF', label: '属于' },
  
  // Internet网络层子节点
  { id: 'e12', source: 'ch5-6-1', target: 'ch5-6', type: 'PART_OF', label: '属于' },
  { id: 'e13', source: 'ch5-6-2', target: 'ch5-6', type: 'PART_OF', label: '属于' },
  { id: 'e14', source: 'ch5-6-3', target: 'ch5-6', type: 'PART_OF', label: '属于' },
  { id: 'e15', source: 'ch5-6-4', target: 'ch5-6', type: 'PART_OF', label: '属于' },
  { id: 'e16', source: 'ch5-6-5', target: 'ch5-6', type: 'PART_OF', label: '属于' },
  
  // 前序关系 (PREREQUISITE) - 学习顺序
  { id: 'p1', source: 'ch5-1', target: 'ch5-2', type: 'PREREQUISITE', label: '前序' },
  { id: 'p2', source: 'ch5-2-1', target: 'ch5-2-2', type: 'PREREQUISITE', label: '前序' },
  { id: 'p3', source: 'ch5-2-2', target: 'ch5-2-3', type: 'PREREQUISITE', label: '前序' },
  { id: 'p4', source: 'ch5-2-3', target: 'ch5-2-4', type: 'PREREQUISITE', label: '前序' },
  { id: 'p5', source: 'ch5-2-4', target: 'ch5-2-5', type: 'PREREQUISITE', label: '前序' },
  { id: 'p6', source: 'ch5-2', target: 'ch5-3', type: 'PREREQUISITE', label: '前序' },
  { id: 'p7', source: 'ch5-3', target: 'ch5-4', type: 'PREREQUISITE', label: '前序' },
  { id: 'p8', source: 'ch5-4', target: 'ch5-5', type: 'PREREQUISITE', label: '前序' },
  { id: 'p9', source: 'ch5-5', target: 'ch5-6', type: 'PREREQUISITE', label: '前序' },
  { id: 'p10', source: 'ch5-6-1', target: 'ch5-6-2', type: 'PREREQUISITE', label: '前序' },
  { id: 'p11', source: 'ch5-6-2', target: 'ch5-6-3', type: 'PREREQUISITE', label: '前序' },
  { id: 'p12', source: 'ch5-6-1', target: 'ch5-6-4', type: 'PREREQUISITE', label: '前序' },
  { id: 'p13', source: 'ch5-6-4', target: 'ch5-6-5', type: 'PREREQUISITE', label: '前序' },
  
  // 关联关系 (RELATED) - 相关知识点
  { id: 'r1', source: 'ch5-2-3', target: 'ch5-6-5', type: 'RELATED', label: '关联' }, // 距离矢量路由 <-> Internet路由协议
  { id: 'r2', source: 'ch5-2-4', target: 'ch5-6-5', type: 'RELATED', label: '关联' }, // 链路状态路由 <-> Internet路由协议
  { id: 'r3', source: 'ch5-3', target: 'ch5-4', type: 'RELATED', label: '关联' }, // 拥塞控制 <-> 服务质量
  { id: 'r4', source: 'ch5-6-1', target: 'ch5-6-3', type: 'RELATED', label: '关联' }, // IPv4 <-> IPv6
  { id: 'r5', source: 'ch5-5', target: 'ch5-6', type: 'RELATED', label: '关联' }, // 网络互联 <-> Internet网络层
  { id: 'r6', source: 'ch5-6-2', target: 'ch5-6-4', type: 'RELATED', label: '关联' }, // IP地址 <-> 其他协议(ARP/DHCP)
  
  // 推理关系 (INFERENCE) - 从一般到特殊
  { id: 'i1', source: 'ch5-2', target: 'ch5-6-5', type: 'INFERENCE', label: '推理' }, // 路由算法 -> Internet路由协议
  { id: 'i2', source: 'ch5-1', target: 'ch5-6', type: 'INFERENCE', label: '推理' }, // 设计问题 -> Internet实现
]

// 完整的知识图谱数据
export const chapter5KnowledgeGraph = {
  courseId: 'computer-networks',
  chapterId: 'chapter-5',
  title: '第5章 网络层',
  englishTitle: 'THE NETWORK LAYER',
  nodes: chapter5Nodes,
  edges: chapter5Edges
}

// 导出默认数据
export default chapter5KnowledgeGraph
