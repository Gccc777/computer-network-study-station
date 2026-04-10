/**
 * 计算机网络 - 完整知识图谱数据
 * 基于Excel表格自动生成
 * 
 * 数据结构说明：
 * - nodes: 知识点节点数组
 * - edges: 关系边数组
 * 
 * 节点属性：
 * - id: 唯一标识符
 * - label: 中文名称
 * - englishName: 英文名称
 * - nodeType: 节点类型 (CHAPTER/TOPIC/CONCEPT)
 * - parent: 父节点名称
 * - chapter: 所属章节
 * - difficulty: 难度 (BEGINNER/INTERMEDIATE/ADVANCED)
 * - estimatedTime: 预计学习时间(分钟)
 * - description: 描述(可自行添加)
 * - isCore: 是否核心知识点
 * 
 * 边类型：
 * - PART_OF: 包含关系(父子)
 * - PREREQUISITE: 前序关系(学习顺序)
 * - RELATED: 关联关系(相似知识点)
 * - SUCCESSOR: 后继关系
 * - INFERENCE: 推理关系
 * 
 * 修改说明：
 * 1. 可直接编辑此文件添加/修改节点和边
 * 2. 添加新节点时确保id唯一
 * 3. 添加边时source和target必须是已存在的节点id
 */

// 原始数据 - 从Excel导入
const rawData = [
  { name: "计算机网络", englishName: "Computer Networks", type: "知识单元", parent: "" },
  // 第1章
  { name: "第1章概述", englishName: "1 Introduction", type: "知识单元", parent: "计算机网络" },
  { name: "1.1使用计算机网络", englishName: "1.1 USES OF COMPUTER NETWORKS", type: "知识单元", parent: "第1章概述" },
  { name: "1.1.1商业应用", englishName: "1.1.1 Business Applications", type: "知识点", parent: "1.1使用计算机网络" },
  { name: "1.1.2家庭应用", englishName: "1.1.2 Home Applications", type: "知识点", parent: "1.1使用计算机网络" },
  { name: "1.1.3移动用户", englishName: "1.1.3 Mobile Users", type: "知识点", parent: "1.1使用计算机网络" },
  { name: "1.1.4社会问题", englishName: "1.1.4 Social Issues", type: "知识点", parent: "1.1使用计算机网络" },
  { name: "1.2网络硬件", englishName: "1.2 NETWORK HARDWARE", type: "知识单元", parent: "第1章概述" },
  { name: "1.2.1个域网", englishName: "1.2.1 Personal Area Networks", type: "知识点", parent: "1.2网络硬件" },
  { name: "1.2.2局域网", englishName: "1.2.2 Local Area Networks", type: "知识点", parent: "1.2网络硬件" },
  { name: "1.2.3城域网", englishName: "1.2.3 Metropolitan Area Networks", type: "知识点", parent: "1.2网络硬件" },
  { name: "1.2.4广域网", englishName: "1.2.4 Wide Area Networks", type: "知识点", parent: "1.2网络硬件" },
  { name: "1.2.5互联网络", englishName: "1.2.5 Internetworks", type: "知识点", parent: "1.2网络硬件" },
  { name: "1.3网络软件", englishName: "1.3 NETWORK SOFTWARE", type: "知识单元", parent: "第1章概述" },
  { name: "1.3.1协议层次结构", englishName: "1.3.1 Protocol Hierarchies", type: "知识点", parent: "1.3网络软件" },
  { name: "1.3.2层次设计问题", englishName: "1.3.2 Design Issues for the Layers", type: "知识点", parent: "1.3网络软件" },
  { name: "1.3.3面向连接与无连接服务", englishName: "1.3.3 Connection-Oriented Versus Connectionless Service", type: "知识点", parent: "1.3网络软件" },
  { name: "1.3.4服务原语", englishName: "1.3.4 Service Primitives", type: "知识点", parent: "1.3网络软件" },
  { name: "1.3.5服务与协议的关系", englishName: "1.3.5 The Relationship of Services to Protocols", type: "知识点", parent: "1.3网络软件" },
  { name: "1.4参考模型", englishName: "1.4 REFERENCE MODELS", type: "知识单元", parent: "第1章概述" },
  { name: "1.4.1OSI参考模型", englishName: "1.4.1 The OSI Reference Model", type: "知识点", parent: "1.4参考模型" },
  { name: "1.4.2TCP/IP参考模型", englishName: "1.4.2 The TCP/IP Reference Model", type: "知识点", parent: "1.4参考模型" },
  { name: "1.4.3本书使用的模型", englishName: "1.4.3 The Model Used in This Book", type: "知识点", parent: "1.4参考模型" },
  { name: "1.4.4OSI与TCP/IP参考模型的比较", englishName: "1.4.4 A Comparison of the OSI and TCP/IP Reference Models", type: "知识点", parent: "1.4参考模型" },
  { name: "1.5网络实例", englishName: "1.5 EXAMPLE NETWORKS", type: "知识单元", parent: "第1章概述" },
  { name: "1.5.1因特网", englishName: "1.5.1 The Internet", type: "知识点", parent: "1.5网络实例" },
  { name: "1.5.2第三代移动电话网络", englishName: "1.5.2 Third-Generation Mobile Phone Networks", type: "知识点", parent: "1.5网络实例" },
  { name: "1.5.3无线局域网802.11", englishName: "1.5.3 Wireless LANs: 802.11", type: "知识点", parent: "1.5网络实例" },
  { name: "1.6网络标准化", englishName: "1.6 NETWORK STANDARDIZATION", type: "知识单元", parent: "第1章概述" },
  { name: "1.6.1电信领域有影响力的组织", englishName: "1.6.1 Who's Who in the Telecommunications World", type: "知识点", parent: "1.6网络标准化" },
  { name: "1.6.2国际标准领域有影响力的组织", englishName: "1.6.2 Who's Who in the International Standards World", type: "知识点", parent: "1.6网络标准化" },
  { name: "1.6.3Internet标准领域有影响力的组织", englishName: "1.6.3 Who's Who in the Internet Standards World", type: "知识点", parent: "1.6网络标准化" },

  // 第2章 物理层
  { name: "第2章物理层", englishName: "2 THE PHYSICAL LAYER", type: "知识单元", parent: "计算机网络" },
  { name: "2.1数据通信的理论基础", englishName: "2.1 THE THEORETICAL BASIS FOR DATA COMMUNICATION", type: "知识单元", parent: "第2章物理层" },
  { name: "2.1.1傅里叶分析", englishName: "2.1.1 Fourier Analysis", type: "知识点", parent: "2.1数据通信的理论基础" },
  { name: "2.1.2带宽有限的信号", englishName: "2.1.2 Bandwidth-Limited Signals", type: "知识点", parent: "2.1数据通信的理论基础" },
  { name: "2.1.3信道的最大数据速率", englishName: "2.1.3 The Maximum Data Rate of a Channel", type: "知识点", parent: "2.1数据通信的理论基础" },
  { name: "2.2引导性传输介质", englishName: "2.2 GUIDED TRANSMISSION MEDIA", type: "知识单元", parent: "第2章物理层" },
  { name: "2.2.1磁介质", englishName: "2.2.1 Magnetic Media", type: "知识点", parent: "2.2引导性传输介质" },
  { name: "2.2.2双绞线", englishName: "2.2.2 Twisted Pairs", type: "知识点", parent: "2.2引导性传输介质" },
  { name: "2.2.3同轴电缆", englishName: "2.2.3 Coaxial Cable", type: "知识点", parent: "2.2引导性传输介质" },
  { name: "2.2.4电力线", englishName: "2.2.4 Power Lines", type: "知识点", parent: "2.2引导性传输介质" },
  { name: "2.2.5光纤", englishName: "2.2.5 Fiber Optics", type: "知识点", parent: "2.2引导性传输介质" },
  { name: "2.3无线传输", englishName: "2.3 WIRELESS TRANSMISSION", type: "知识单元", parent: "第2章物理层" },
  { name: "2.3.1电磁频谱", englishName: "2.3.1 The Electromagnetic Spectrum", type: "知识点", parent: "2.3无线传输" },
  { name: "2.3.2无线电传输", englishName: "2.3.2 Radio Transmission", type: "知识点", parent: "2.3无线传输" },
  { name: "2.3.3微波传输", englishName: "2.3.3 Microwave Transmission", type: "知识点", parent: "2.3无线传输" },
  { name: "2.3.4红外传输", englishName: "2.3.4 Infrared Transmission", type: "知识点", parent: "2.3无线传输" },
  { name: "2.3.5光通信", englishName: "2.3.5 Light Transmission", type: "知识点", parent: "2.3无线传输" },
  { name: "2.4通信卫星", englishName: "2.4 COMMUNICATION SATELLITES", type: "知识单元", parent: "第2章物理层" },
  { name: "2.4.1地球同步卫星", englishName: "2.4.1 Geostationary Satellites", type: "知识点", parent: "2.4通信卫星" },
  { name: "2.4.2中地球轨道卫星", englishName: "2.4.2 Medium-Earth Orbit Satellites", type: "知识点", parent: "2.4通信卫星" },
  { name: "2.4.3低地球轨道卫星", englishName: "2.4.3 Low-Earth Orbit Satellites", type: "知识点", parent: "2.4通信卫星" },
  { name: "2.4.4卫星与光纤", englishName: "2.4.4 Satellites Versus Fiber", type: "知识点", parent: "2.4通信卫星" },
  { name: "2.5数字调制与多路复用", englishName: "2.5 DIGITAL MODULATION AND MULTIPLEXING", type: "知识单元", parent: "第2章物理层" },
  { name: "2.5.1基带传输", englishName: "2.5.1 Baseband Transmission", type: "知识点", parent: "2.5数字调制与多路复用" },
  { name: "2.5.2通带传输", englishName: "2.5.2 Passband Transmission", type: "知识点", parent: "2.5数字调制与多路复用" },
  { name: "2.5.3频分复用", englishName: "2.5.3 Frequency Division Multiplexing", type: "知识点", parent: "2.5数字调制与多路复用" },
  { name: "2.5.4时分复用", englishName: "2.5.4 Time Division Multiplexing", type: "知识点", parent: "2.5数字调制与多路复用" },
  { name: "2.5.5码分复用", englishName: "2.5.5 Code Division Multiplexing", type: "知识点", parent: "2.5数字调制与多路复用" },
  { name: "2.6公共电话交换网络", englishName: "2.6 THE PUBLIC SWITCHED TELEPHONE NETWORK", type: "知识单元", parent: "第2章物理层" },
  { name: "2.6.1电话系统结构", englishName: "2.6.1 Structure of the Telephone System", type: "知识点", parent: "2.6公共电话交换网络" },
  { name: "2.6.2电话政治化", englishName: "2.6.2 The Politics of Telephones", type: "知识点", parent: "2.6公共电话交换网络" },
  { name: "2.6.3本地回路", englishName: "2.6.3 The Local Loop: Modems, ADSL, and Fiber", type: "知识点", parent: "2.6公共电话交换网络" },
  { name: "2.6.4中继线和多路复用", englishName: "2.6.4 Trunks and Multiplexing", type: "知识点", parent: "2.6公共电话交换网络" },
  { name: "2.6.5交换", englishName: "2.6.5 Switching", type: "知识点", parent: "2.6公共电话交换网络" },
  { name: "2.7有线电视", englishName: "2.7 CABLE TELEVISION", type: "知识单元", parent: "第2章物理层" },
  { name: "2.7.1共用天线电视", englishName: "2.7.1 Community Antenna Television", type: "知识点", parent: "2.7有线电视" },
  { name: "2.7.2线缆上的Internet", englishName: "2.7.2 Internet over Cable", type: "知识点", parent: "2.7有线电视" },
  { name: "2.7.3频谱分配", englishName: "2.7.3 Spectrum Allocation", type: "知识点", parent: "2.7有线电视" },
  { name: "2.7.4线缆调制解调器", englishName: "2.7.4 Cable Modems", type: "知识点", parent: "2.7有线电视" },
  { name: "2.7.5ADSL与有线电视电缆", englishName: "2.7.5 ADSL Versus Cable", type: "知识点", parent: "2.7有线电视" },

  // 第3章 数据链路层
  { name: "第3章数据链路层", englishName: "3 THE DATA LINK LAYER", type: "知识单元", parent: "计算机网络" },
  { name: "3.1数据链路层的设计问题", englishName: "3.1 DATA LINK LAYER DESIGN ISSUES", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.1.1提供给网络层的服务", englishName: "3.1.1 Services Provided to the Network Layer", type: "知识点", parent: "3.1数据链路层的设计问题" },
  { name: "3.1.2成帧", englishName: "3.1.2 Framing", type: "知识点", parent: "3.1数据链路层的设计问题" },
  { name: "3.1.3差错控制", englishName: "3.1.3 Error Control", type: "知识点", parent: "3.1数据链路层的设计问题" },
  { name: "3.1.4流量控制", englishName: "3.1.4 Flow Control", type: "知识点", parent: "3.1数据链路层的设计问题" },
  { name: "3.2差错检测和纠正", englishName: "3.2 ERROR DETECTION AND CORRECTION", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.2.1纠错码", englishName: "3.2.1 Error-Correcting Codes", type: "知识点", parent: "3.2差错检测和纠正" },
  { name: "3.2.2检错码", englishName: "3.2.2 Error-Detecting Codes", type: "知识点", parent: "3.2差错检测和纠正" },
  { name: "3.3基本数据链路层协议", englishName: "3.3 ELEMENTARY DATA LINK PROTOCOLS", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.3.1乌托邦式的单工协议", englishName: "3.3.1 A Utopian Simplex Protocol", type: "知识点", parent: "3.3基本数据链路层协议" },
  { name: "3.3.2无错信道上的单工停等式协议", englishName: "3.3.2 A Simplex Stop-and-Wait Protocol for an Error-Free Channel", type: "知识点", parent: "3.3基本数据链路层协议" },
  { name: "3.3.3有错信道上的单工停等式协议", englishName: "3.3.3 A Simplex Stop-and-Wait Protocol for a Noisy Channel", type: "知识点", parent: "3.3基本数据链路层协议" },
  { name: "3.4滑动窗口协议", englishName: "3.4 SLIDING WINDOW PROTOCOLS", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.4.1一位滑动窗口协议", englishName: "3.4.1 A One-Bit Sliding Window Protocol", type: "知识点", parent: "3.4滑动窗口协议" },
  { name: "3.4.2回退N协议", englishName: "3.4.2 A Protocol Using Go-Back-N", type: "知识点", parent: "3.4滑动窗口协议" },
  { name: "3.4.3选择重传协议", englishName: "3.4.3 A Protocol Using Selective Repeat", type: "知识点", parent: "3.4滑动窗口协议" },
  { name: "3.5数据链路协议实例", englishName: "3.5 EXAMPLE DATA LINK PROTOCOLS", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.5.1SONET上的数据包", englishName: "3.5.1 Packet over SONET", type: "知识点", parent: "3.5数据链路协议实例" },
  { name: "3.5.2对称数字用户线", englishName: "3.5.2 ADSL (Asymmetric Digital Subscriber Loop)", type: "知识点", parent: "3.5数据链路协议实例" },

    // 第3章 数据链路层 - 介质访问控制部分（原第4章内容合并）
  { name: "3.6信道分配问题", englishName: "3.6 THE CHANNEL ALLOCATION PROBLEM", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.6.1静态信道分配", englishName: "3.6.1 Static Channel Allocation", type: "知识点", parent: "3.6信道分配问题" },
  { name: "3.6.2动态信道分配的假设", englishName: "3.6.2 Assumptions for Dynamic Channel Allocation", type: "知识点", parent: "3.6信道分配问题" },
  { name: "3.7多路访问协议", englishName: "3.7 MULTIPLE ACCESS PROTOCOLS", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.7.1ALOHA", englishName: "3.7.1 ALOHA", type: "知识点", parent: "3.7多路访问协议" },
  { name: "3.7.2载波侦听多路访问协议", englishName: "3.7.2 Carrier Sense Multiple Access Protocols", type: "知识点", parent: "3.7多路访问协议" },
  { name: "3.7.3无冲突协议", englishName: "3.7.3 Collision-Free Protocols", type: "知识点", parent: "3.7多路访问协议" },
  { name: "3.7.4有限竞争协议", englishName: "3.7.4 Limited-Contention Protocols", type: "知识点", parent: "3.7多路访问协议" },
  { name: "3.7.5无线局域网协议", englishName: "3.7.5 Wireless LAN Protocols", type: "知识点", parent: "3.7多路访问协议" },
  { name: "3.8以太网", englishName: "3.8 ETHERNET", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.8.1经典以太网物理层", englishName: "3.8.1 Classic Ethernet Physical Layer", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.2经典以太网的MAC子层协议", englishName: "3.8.2 Classic Ethernet MAC Sublayer Protocol", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.3以太网性能", englishName: "3.8.3 Ethernet Performance", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.4交换式以太网", englishName: "3.8.4 Switched Ethernet", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.5快速以太网", englishName: "3.8.5 Fast Ethernet", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.6千兆以太网", englishName: "3.8.6 Gigabit Ethernet", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.7万兆以太网", englishName: "3.8.7 10-Gigabit Ethernet", type: "知识点", parent: "3.8以太网" },
  { name: "3.8.8以太网回顾", englishName: "3.8.8 Retrospective on Ethernet", type: "知识点", parent: "3.8以太网" },
  { name: "3.9无线局域网", englishName: "3.9 WIRELESS LANS", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.9.1802.11体系结构和协议栈", englishName: "3.9.1 The 802.11 Architecture and Protocol Stack", type: "知识点", parent: "3.9无线局域网" },
  { name: "3.9.2802.11物理层", englishName: "3.9.2 The 802.11 Physical Layer", type: "知识点", parent: "3.9无线局域网" },
  { name: "3.9.3802.11MAC子层协议", englishName: "3.9.3 The 802.11 MAC Sublayer Protocol", type: "知识点", parent: "3.9无线局域网" },
  { name: "3.9.4802.11帧结构", englishName: "3.9.4 The 802.11 Frame Structure", type: "知识点", parent: "3.9无线局域网" },
  { name: "3.9.5服务", englishName: "3.9.5 Services", type: "知识点", parent: "3.9无线局域网" },
  { name: "3.10数据链路层交换", englishName: "3.10 DATA LINK LAYER SWITCHING", type: "知识单元", parent: "第3章数据链路层" },
  { name: "3.10.1网桥的使用", englishName: "3.10.1 Uses of Bridges", type: "知识点", parent: "3.10数据链路层交换" },
  { name: "3.10.2学习网桥", englishName: "3.10.2 Learning Bridges", type: "知识点", parent: "3.10数据链路层交换" },
  { name: "3.10.3生成树网桥", englishName: "3.10.3 Spanning Tree Bridges", type: "知识点", parent: "3.10数据链路层交换" },
  { name: "3.10.4中继器集线器网桥交换机路由器和网关", englishName: "3.10.4 Repeaters, Hubs, Bridges, Switches, Routers, and Gateways", type: "知识点", parent: "3.10数据链路层交换" },
  { name: "3.10.5虚拟局域网", englishName: "3.10.5 Virtual LANs", type: "知识点", parent: "3.10数据链路层交换" },

  // 第4章 网络层
  { name: "第4章网络层", englishName: "4 THE NETWORK LAYER", type: "知识单元", parent: "计算机网络" },
  { name: "4.1网络层的设计问题", englishName: "4.1 NETWORK LAYER DESIGN ISSUES", type: "知识点", parent: "第4章网络层" },
  { name: "4.2路由算法", englishName: "4.2 ROUTING ALGORITHMS", type: "知识单元", parent: "第4章网络层" },
  { name: "4.2.1概述", englishName: "4.2.1 The Optimality Principle", type: "知识点", parent: "4.2路由算法" },
  { name: "4.2.2泛洪路由", englishName: "4.2.2 Flooding", type: "知识点", parent: "4.2路由算法" },
  { name: "4.2.3距离矢量路由", englishName: "4.2.3 Distance Vector Routing", type: "知识点", parent: "4.2路由算法" },
  { name: "4.2.4链路状态路由", englishName: "4.2.4 Link State Routing", type: "知识点", parent: "4.2路由算法" },
  { name: "4.2.5层次路由", englishName: "4.2.5 Hierarchical Routing", type: "知识点", parent: "4.2路由算法" },
  { name: "4.3拥塞控制算法", englishName: "4.3 CONGESTION CONTROL ALGORITHMS", type: "知识点", parent: "第4章网络层" },
  { name: "4.4服务质量", englishName: "4.4 QUALITY OF SERVICE", type: "知识点", parent: "第4章网络层" },
  { name: "4.5网络互联", englishName: "4.5 INTERNETWORKING", type: "知识点", parent: "第4章网络层" },
  { name: "4.6Internet的网络层", englishName: "4.6 THE NETWORK LAYER IN THE INTERNET", type: "知识单元", parent: "第4章网络层" },
  { name: "4.6.1IPv4协议", englishName: "4.6.1 The IP Version 4 Protocol", type: "知识点", parent: "4.6Internet的网络层" },
  { name: "4.6.2IP地址", englishName: "4.6.2 IP Addresses", type: "知识点", parent: "4.6Internet的网络层" },
  { name: "4.6.3IPv6协议", englishName: "4.6.3 IP Version 6", type: "知识点", parent: "4.6Internet的网络层" },
  { name: "4.6.4Internet其他协议", englishName: "4.6.4 Internet Control Protocols", type: "知识点", parent: "4.6Internet的网络层" },
  { name: "4.6.5Internet路由协议", englishName: "4.6.5 OSPF—An Interior Gateway Routing Protocol", type: "知识点", parent: "4.6Internet的网络层" },

  // 第5章 传输层
  { name: "第5章传输层", englishName: "5 THE TRANSPORT LAYER", type: "知识单元", parent: "计算机网络" },
  { name: "5.1传输服务", englishName: "5.1 THE TRANSPORT SERVICE", type: "知识单元", parent: "第5章传输层" },
  { name: "5.1.1提供给上层的服务", englishName: "5.1.1 Services Provided to the Upper Layers", type: "知识点", parent: "5.1传输服务" },
  { name: "5.1.2传输服务原语", englishName: "5.1.2 Transport Service Primitives", type: "知识点", parent: "5.1传输服务" },
  { name: "5.1.3Berkeley套接字", englishName: "5.1.3 Berkeley Sockets", type: "知识点", parent: "5.1传输服务" },
  { name: "5.1.4套接字编程实例", englishName: "5.1.4 An Example of Socket Programming: An Internet File Server", type: "知识点", parent: "5.1传输服务" },
  { name: "5.2传输协议的要素", englishName: "5.2 ELEMENTS OF TRANSPORT PROTOCOLS", type: "知识单元", parent: "第5章传输层" },
  { name: "5.2.1寻址", englishName: "5.2.1 Addressing", type: "知识点", parent: "5.2传输协议的要素" },
  { name: "5.2.2连接建立", englishName: "5.2.2 Connection Establishment", type: "知识点", parent: "5.2传输协议的要素" },
  { name: "5.2.3连接释放", englishName: "5.2.3 Connection Release", type: "知识点", parent: "5.2传输协议的要素" },
  { name: "5.2.4差错控制和流量控制", englishName: "5.2.4 Error Control and Flow Control", type: "知识点", parent: "5.2传输协议的要素" },
  { name: "5.2.5多路复用", englishName: "5.2.5 Multiplexing", type: "知识点", parent: "5.2传输协议的要素" },
  { name: "5.3拥塞控制", englishName: "5.3 CONGESTION CONTROL", type: "知识单元", parent: "第5章传输层" },
  { name: "5.3.1理想的带宽分配", englishName: "5.3.1 Desirable Bandwidth Allocation", type: "知识点", parent: "5.3拥塞控制" },
  { name: "5.3.2调整发送速率", englishName: "5.3.2 Regulating the Sending Rate", type: "知识点", parent: "5.3拥塞控制" },
  { name: "5.4Internet传输协议UDP", englishName: "5.4 THE INTERNET TRANSPORT PROTOCOLS: UDP", type: "知识单元", parent: "第5章传输层" },
  { name: "5.4.1UDP概述", englishName: "5.4.1 Introduction to UDP", type: "知识点", parent: "5.4Internet传输协议UDP" },
  { name: "5.4.2远程过程调用", englishName: "5.4.2 Remote Procedure Call", type: "知识点", parent: "5.4Internet传输协议UDP" },
  { name: "5.4.3实时传输协议", englishName: "5.4.3 Real-Time Transport Protocols", type: "知识点", parent: "5.4Internet传输协议UDP" },
  { name: "5.5Internet传输协议TCP", englishName: "5.5 THE INTERNET TRANSPORT PROTOCOLS: TCP", type: "知识单元", parent: "第5章传输层" },
  { name: "5.5.1TCP概述", englishName: "5.5.1 Introduction to TCP", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.2TCP服务模型", englishName: "5.5.2 The TCP Service Model", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.3TCP协议", englishName: "5.5.3 The TCP Protocol", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.4TCP段的头", englishName: "5.5.4 The TCP Segment Header", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.5TCP连接建立", englishName: "5.5.5 TCP Connection Establishment", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.6TCP连接释放", englishName: "5.5.6 TCP Connection Release", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.7TCP连接管理模型", englishName: "5.5.7 TCP Connection Management Modeling", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.8TCP滑动窗口", englishName: "5.5.8 TCP Sliding Window", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.9TCP计时器管理", englishName: "5.5.9 TCP Timer Management", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.10TCP拥塞控制", englishName: "5.5.10 TCP Congestion Control", type: "知识点", parent: "5.5Internet传输协议TCP" },
  { name: "5.5.11TCP未来", englishName: "5.5.11 The Future of TCP", type: "知识点", parent: "5.5Internet传输协议TCP" },

  // 第6章 应用层
  { name: "第6章应用层", englishName: "6 THE APPLICATION LAYER", type: "知识单元", parent: "计算机网络" },
  { name: "6.1DNS域名系统", englishName: "6.1 DNS—THE DOMAIN NAME SYSTEM", type: "知识单元", parent: "第6章应用层" },
  { name: "6.1.1DNS名字空间", englishName: "6.1.1 The DNS Name Space", type: "知识点", parent: "6.1DNS域名系统" },
  { name: "6.1.2域名资源记录", englishName: "6.1.2 Domain Resource Records", type: "知识点", parent: "6.1DNS域名系统" },
  { name: "6.1.3名字服务器", englishName: "6.1.3 Name Servers", type: "知识点", parent: "6.1DNS域名系统" },
  { name: "6.2电子邮件", englishName: "6.2 ELECTRONIC MAIL", type: "知识单元", parent: "第6章应用层" },
  { name: "6.2.1体系结构和服务", englishName: "6.2.1 Architecture and Services", type: "知识点", parent: "6.2电子邮件" },
  { name: "6.2.2用户代理", englishName: "6.2.2 The User Agent", type: "知识点", parent: "6.2电子邮件" },
  { name: "6.2.3邮件格式", englishName: "6.2.3 Message Formats", type: "知识点", parent: "6.2电子邮件" },
  { name: "6.2.4邮件传送", englishName: "6.2.4 Message Transfer", type: "知识点", parent: "6.2电子邮件" },
  { name: "6.3万维网", englishName: "6.3 THE WORLD WIDE WEB", type: "知识单元", parent: "第6章应用层" },
  { name: "6.3.1体系结构概述", englishName: "6.3.1 Architectural Overview", type: "知识点", parent: "6.3万维网" },
  { name: "6.3.2静态Web页面", englishName: "6.3.2 Static Web Pages", type: "知识点", parent: "6.3万维网" },
  { name: "6.3.3动态Web页面和Web应用", englishName: "6.3.3 Dynamic Web Pages and Web Applications", type: "知识点", parent: "6.3万维网" },
  { name: "6.3.4HTTP超文本传输协议", englishName: "6.3.4 HTTP—The HyperText Transfer Protocol", type: "知识点", parent: "6.3万维网" },
]

// ============================================
// 以下是数据处理函数，自动生成节点和边
// ============================================

// 生成唯一ID
function generateId(name) {
  return name.replace(/[^a-zA-Z0-9\u4e00-\u9fa5]/g, '_').toLowerCase()
}

// 确定节点类型
function getNodeType(item) {
  if (item.name.startsWith('第') && item.name.includes('章')) {
    return 'CHAPTER'
  }
  if (item.type === '知识单元') {
    return 'TOPIC'
  }
  return 'CONCEPT'
}

// 确定所属章节
function getChapter(name) {
  const match = name.match(/^(\d+)\./)
  if (match) {
    return `第${match[1]}章`
  }
  if (name.startsWith('第') && name.includes('章')) {
    return name
  }
  return ''
}

// 确定难度
function getDifficulty(name) {
  // 章节概述为初级
  if (name.includes('概述') || name.includes('简介')) {
    return 'BEGINNER'
  }
  // 协议、算法等为高级
  if (name.includes('协议') || name.includes('算法') || name.includes('TCP') || name.includes('IP')) {
    return 'ADVANCED'
  }
  return 'INTERMEDIATE'
}

// 估算学习时间(分钟)
function getEstimatedTime(nodeType) {
  switch (nodeType) {
    case 'CHAPTER': return 120
    case 'TOPIC': return 45
    case 'CONCEPT': return 20
    default: return 15
  }
}

// 构建节点映射
const nodeMap = new Map()
rawData.forEach(item => {
  const id = generateId(item.name)
  nodeMap.set(item.name, id)
})

// 生成节点数组
export const nodes = rawData.map(item => {
  const nodeType = getNodeType(item)
  return {
    id: generateId(item.name),
    label: item.name,
    englishName: item.englishName,
    nodeType: nodeType,
    moduleType: 'COMPUTER_NETWORKS',
    chapter: getChapter(item.name),
    parent: item.parent,
    difficulty: getDifficulty(item.name),
    estimatedTime: getEstimatedTime(nodeType),
    description: '', // 可自行添加描述
    isCore: false,   // 可自行标记核心知识点
    completed: false,
    progress: 0
  }
})

// 生成边数组
export const edges = []
let edgeId = 1

// 生成包含关系边 (PART_OF)
rawData.forEach(item => {
  if (item.parent && nodeMap.has(item.parent)) {
    edges.push({
      id: `e${edgeId++}`,
      source: generateId(item.name),
      target: nodeMap.get(item.parent),
      type: 'PART_OF',
      label: '属于'
    })
  }
})

// 生成章节间的前序关系
const chapters = rawData.filter(item => item.name.startsWith('第') && item.name.includes('章'))
for (let i = 0; i < chapters.length - 1; i++) {
  edges.push({
    id: `e${edgeId++}`,
    source: generateId(chapters[i].name),
    target: generateId(chapters[i + 1].name),
    type: 'PREREQUISITE',
    label: '前序'
  })
}

// ============================================
// 自定义关系 - 可在此处添加更多关系
// ============================================
export const customEdges = [
  // 示例：OSI模型与TCP/IP模型的关联
  { id: 'c1', source: generateId('1.4.1OSI参考模型'), target: generateId('1.4.2TCP/IP参考模型'), type: 'RELATED', label: '关联' },
  // 示例：滑动窗口协议与TCP滑动窗口的关联
  { id: 'c2', source: generateId('3.4滑动窗口协议'), target: generateId('6.5.8TCP滑动窗口'), type: 'RELATED', label: '关联' },
  // 示例：差错控制的关联
  { id: 'c3', source: generateId('3.1.3差错控制'), target: generateId('6.2.4差错控制和流量控制'), type: 'RELATED', label: '关联' },
  // 示例：路由算法与Internet路由协议
  { id: 'c4', source: generateId('5.2路由算法'), target: generateId('5.6.5Internet路由协议'), type: 'INFERENCE', label: '推理' },
  // 示例：拥塞控制
  { id: 'c5', source: generateId('5.3拥塞控制算法'), target: generateId('6.5.10TCP拥塞控制'), type: 'RELATED', label: '关联' },
  // 可继续添加更多自定义关系...
]

// 合并所有边
edges.push(...customEdges)

// 导出完整知识图谱
export const knowledgeGraphData = {
  courseId: 'computer-networks',
  title: '计算机网络',
  englishTitle: 'Computer Networks',
  nodes: nodes,
  edges: edges
}

export default knowledgeGraphData
