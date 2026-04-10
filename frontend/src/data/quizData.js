// 计算机网络考研真题题库（按章节分类）
// 包含2021-2023年408真题

export const quizBank = {
  // 第1章 概述
  'ch1': [
    {
      type: 'single',
      year: '2021',
      question: '在TCP/IP参考模型中，由传输层相邻的下一层实现的主要功能是（）。',
      options: {
        A: '对话管理',
        B: '路由选择',
        C: '端到端报文段传输',
        D: '结点到结点流量控制'
      },
      answer: 'B',
      analysis: 'TCP/IP参考模型中传输层相邻的下一层是网际层（网络层）。TCP/IP的网际层使用尽力而为的服务，将分组发往任何网络，并为之独立选择合适的路由。对话管理和端到端的报文段传输均为传输层的功能。'
    },
    {
      type: 'single',
      year: '2022',
      question: '在ISO/OSI参考模型中，实现两个相邻结点间流量控制功能的是（）。',
      options: {
        A: '物理层',
        B: '数据链路层',
        C: '网络层',
        D: '传输层'
      },
      answer: 'B',
      analysis: '在OSI参考模型中，数据链路层、网络层、传输层都具有流量控制功能。数据链路层是相邻结点之间的流量控制；网络层是整个网络中的流量控制；传输层是端到端的流量控制。'
    }
  ],

  // 第2章 物理层
  'ch2': [
    {
      type: 'single',
      year: '2022',
      question: '在一条带宽为200kHz的无噪声信道上，若采用4个幅值的ASK调制，则该信道的最大数据传输速率是（）。',
      options: {
        A: '200 kbps',
        B: '400 kbps',
        C: '800 kbps',
        D: '1600 kbps'
      },
      answer: 'C',
      analysis: '根据奈奎斯特定理，无噪声信道最大数据传输速率 = 2W×log₂V。W=200kHz，4个幅值即V=4。速率 = 2×200k×log₂4 = 400k×2 = 800 kbps。'
    },
    {
      type: 'single',
      year: '2023',
      question: '某无噪声理想信道带宽为4MHz，采用QAM调制，若该信道的最大数据传输率是48Mbps，则该信道采用的QAM调制方案是？',
      options: {
        A: 'QAM-16',
        B: 'QAM-32',
        C: 'QAM-64',
        D: 'QAM-128'
      },
      answer: 'C',
      analysis: '根据奈奎斯特定理：48Mbps = 2×4MHz×log₂V，解得log₂V = 6，V = 64。因此采用QAM-64。'
    },
    {
      type: 'single',
      question: '以下哪种传输介质的带宽最高？',
      options: { A: '双绞线', B: '同轴电缆', C: '光纤', D: '无线电波' },
      answer: 'C',
      analysis: '光纤使用光信号传输，具有最高的带宽（可达Tbps级别）、最低的衰减和最强的抗干扰能力。'
    },
    {
      type: 'single',
      question: '奈奎斯特定理适用于什么信道？',
      options: { A: '有噪声信道', B: '无噪声信道', C: '所有信道', D: '无线信道' },
      answer: 'B',
      analysis: '奈奎斯特定理给出了无噪声信道的最大数据传输速率，公式为C=2W×log₂(V)，其中W是带宽，V是信号电平数。'
    },
    {
      type: 'single',
      question: '香农定理给出了什么的上限？',
      options: { A: '信号频率', B: '信道容量', C: '传输距离', D: '误码率' },
      answer: 'B',
      analysis: '香农定理给出了有噪声信道的最大数据传输速率（信道容量），公式为C=W×log₂(1+S/N)，其中S/N是信噪比。'
    }
  ],

  // 第3章 数据链路层
  'ch3': [
    {
      type: 'single',
      year: '2023',
      question: '假设通过同一信道，数据链路层分别采用停等协议、GBN协议和SR协议（发送窗口和接收窗口相等）传输数据，三个协议数据帧长相同，忽略确认帧长度，帧序号位数为3比特。若对应三个协议的发送方最大信道利用率分别是U1、U2和U3，则U1、U2和U3满足的关系是',
      options: {
        A: 'U1≤U2≤U3',
        B: 'U1≤U3≤U2',
        C: 'U2≤U3≤U1',
        D: 'U3≤U2≤U1'
      },
      answer: 'B',
      analysis: '停止等待协议(U1)发送一个帧需要接收到确认才能发送下一个，信道利用率最低。帧序号为3比特，GBN协议发送窗口最大为2³-1=7，SR协议发送窗口最大为2^(3-1)=4。发送窗口越大，信道利用率越高。因此GBN(7) > SR(4) > Stop-Wait(1)，即U1 ≤ U3 ≤ U2。'
    },
    {
      type: 'single',
      year: '2023',
      question: '已知10BaseT以太网的争用时间片为51.2μs。若网卡在发送某帧时发生了连续4次冲突，则基于二进制指数退避算法确定的再次尝试重发该帧前等待的最长时间是（）',
      options: {
        A: '51.2μs',
        B: '204.8μs',
        C: '768μs',
        D: '819.2μs'
      },
      answer: 'C',
      analysis: '二进制指数退避算法：等待时间为r×争用期，r从[0, 2^k-1]中随机取整数，k=min(重传次数, 10)。发生4次冲突，k=4，最长等待时间 = (2⁴-1)×51.2μs = 15×51.2μs = 768μs。'
    },
    {
      type: 'single',
      year: '2023',
      question: '若甲向乙发送数据时采用CRC校验，生成多项式为G(x)=x⁴+x+1（即G=10011），则乙接收到下列比特串时，可以断定其在传输过程中未发生错误的是（）',
      options: {
        A: '101110000',
        B: '101110100',
        C: '101111000',
        D: '101111100'
      },
      answer: 'D',
      analysis: 'CRC校验：用接收到的比特串除以生成多项式，若余数为0，则认为未发生错误。对D选项101111100进行模2除法，余数为0，因此D未发生错误。'
    },
    {
      type: 'single',
      question: '数据链路层的主要功能是什么？',
      options: { A: '路由选择', B: '帧同步和差错控制', C: '端到端传输', D: '应用服务' },
      answer: 'B',
      analysis: '数据链路层的主要功能包括：帧同步（帧定界）、差错控制、流量控制、链路管理等，确保相邻节点间的可靠传输。'
    },
    {
      type: 'single',
      question: 'CRC校验属于什么类型的差错检测？',
      options: { A: '奇偶校验', B: '海明码', C: '循环冗余校验', D: '校验和' },
      answer: 'C',
      analysis: 'CRC（Cyclic Redundancy Check）即循环冗余校验，是一种基于多项式除法的差错检测方法，检错能力强，广泛用于数据链路层。'
    },
    {
      type: 'single',
      question: 'HDLC协议是什么类型的协议？',
      options: { A: '面向字符', B: '面向比特', C: '面向字节', D: '面向分组' },
      answer: 'B',
      analysis: 'HDLC（High-level Data Link Control）是面向比特的数据链路层协议，使用比特填充技术实现透明传输。'
    }
  ],

  // 第4章 网络层
  'ch4': [
    {
      type: 'single',
      year: '2021',
      question: '现将一个IP网络划分为3个子网，若其中一个子网是192.168.9.128/26，则下列网络中，不可能是另外两个子网之一的是（）。',
      options: {
        A: '192.168.9.0/25',
        B: '192.168.9.0/26',
        C: '192.168.9.192/26',
        D: '192.168.9.192/27'
      },
      answer: 'B',
      analysis: '192.168.9.128/26可简写成x.x.x.10/26。对于B选项x.x.x.00/26，要将IP网络划分为互不重叠的子网，至少需要4个：x.x.x.00/26、x.x.x.01/26、x.x.x.10/26、x.x.x.11/26，3个是不够的。而A、C、D都可以与已知子网组成3个互不重叠的子网。'
    },
    {
      type: 'single',
      year: '2021',
      question: '若路由器向MTU=800B的链路转发一个总长度为1580B的IP数据报（首部长度为20B）时，进行了分片，且每个分片尽可能大，则第2个分片的总长度字段和MF标志位的值分别是（）。',
      options: {
        A: '796, 0',
        B: '796, 1',
        C: '800, 0',
        D: '800, 1'
      },
      answer: 'B',
      analysis: 'MTU=800B，IP首部20B。片偏移以8字节为单位，所以最大分片数据部分长度为776B（800-20=780，向下取8的倍数）。数据部分1560B需要分成3片。第2个分片数据776B+首部20B=796B，后面还有第3片，所以MF=1。'
    },
    {
      type: 'single',
      year: '2021',
      question: '某网络中的所有路由器均采用距离向量路由算法计算路由。若路由器E与邻居路由器A、B、C和D之间的直接链路距离分别是8、10、12和6，根据距离向量算法，路由器E更新后的到达目的网络Net1~Net4的距离分别是（）。',
      options: {
        A: '9, 10, 12, 6',
        B: '9, 10, 28, 20',
        C: '9, 20, 12, 20',
        D: '9, 20, 28, 20'
      },
      answer: 'D',
      analysis: '距离向量路由算法：计算经过各邻居到达目的网络的距离（邻居通告距离+E到邻居的直接距离），取最小值更新路由表。Net1最小值9（经A），Net2最小值20（经A），Net3最小值28（经C），Net4最小值20（经C）。'
    },
    {
      type: 'single',
      year: '2022',
      question: '若某主机的IP地址是183.80.72.48，子网掩码是255.255.192.0，则该主机所在网络的网络地址是（）。',
      options: {
        A: '183.80.0.0',
        B: '183.80.64.0',
        C: '183.80.72.0',
        D: '183.80.192.0'
      },
      answer: 'B',
      analysis: '网络地址通过IP地址和子网掩码逐位相与得到。第三字节72(01001000)与192(11000000)相与结果为64(01000000)。因此网络地址为183.80.64.0。'
    },
    {
      type: 'single',
      year: '2022',
      question: '在SDN网络体系结构中，SDN控制器向数据平面的SDN交换机下发流表时所使用的接口是（）。',
      options: {
        A: '东向接口',
        B: '南向接口',
        C: '西向接口',
        D: '北向接口'
      },
      answer: 'B',
      analysis: 'SDN对上层开发者提供的编程接口称为北向接口。南向接口则负责控制平面和数据平面间的通信。所以SDN控制器向数据平面的SDN交换机下发流表时使用南向接口。'
    },
    {
      type: 'single',
      year: '2023',
      question: '主机168.16.84.24/20所在子网的最小可分配地址和最大可分配地址分别是？',
      options: {
        A: '168.16.80.1, 168.16.84.254',
        B: '168.16.80.1, 168.16.95.254',
        C: '168.16.84.1, 168.16.84.254',
        D: '168.16.84.1, 168.16.95.254'
      },
      answer: 'B',
      analysis: '/20意味着第三字节的前4位是网络号。84(01010100)与240(11110000)相与得80(01010000)。网络地址168.16.80.0，广播地址168.16.95.255。最小可分配地址168.16.80.1，最大可分配地址168.16.95.254。'
    },
    {
      type: 'single',
      year: '2023',
      question: '下列关于IPv6和IPv4的叙述中，正确的是？\nI. IPv6地址空间是IPv4地址空间的2^96倍\nII. IPv4和IPv6的基本首部的长度均可变\nIII. IPv4向IPv6过渡可以采用双协议栈和隧道技术\nIV. IPv6首部的Hop-Limit等价于IPv4首部的TTL字段',
      options: {
        A: '仅I、II',
        B: '仅I、IV',
        C: '仅II、III',
        D: '仅III、IV'
      },
      answer: 'D',
      analysis: 'II错误：IPv4首部长度可变(20-60字节)，IPv6基本首部长度固定(40字节)。III正确：双协议栈和隧道技术是过渡的常用技术。IV正确：Hop-Limit作用与IPv4的TTL相同。'
    },
    {
      type: 'single',
      question: 'IP地址192.168.1.1属于哪类地址？',
      options: { A: 'A类', B: 'B类', C: 'C类', D: 'D类' },
      answer: 'C',
      analysis: 'C类地址范围是192.0.0.0-223.255.255.255，192.168.x.x是C类私有地址，常用于局域网。'
    },
    {
      type: 'single',
      question: '路由器工作在OSI模型的哪一层？',
      options: { A: '物理层', B: '数据链路层', C: '网络层', D: '传输层' },
      answer: 'C',
      analysis: '路由器是网络层设备，根据IP地址进行路由选择和分组转发。交换机工作在数据链路层，集线器工作在物理层。'
    },
    {
      type: 'single',
      question: 'ICMP协议的主要用途是什么？',
      options: { A: '数据传输', B: '差错报告和网络诊断', C: '路由选择', D: '地址解析' },
      answer: 'B',
      analysis: 'ICMP用于在IP主机和路由器之间传递控制消息，如差错报告、网络诊断（ping命令就使用ICMP）。'
    }
  ],

  // 第5章 传输层
  'ch5': [
    {
      type: 'single',
      year: '2021',
      question: '若客户首先向服务器发送FIN段请求断开TCP连接，则当客户收到服务器发送的FIN段并向服务器发送了ACK段后，客户的TCP状态转换为（）。',
      options: {
        A: 'CLOSE_WAIT',
        B: 'TIME_WAIT',
        C: 'FIN_WAIT_1',
        D: 'FIN_WAIT_2'
      },
      answer: 'B',
      analysis: 'TCP连接释放过程：客户机发送FIN进入FIN-WAIT-1；收到服务器ACK进入FIN-WAIT-2；收到服务器FIN并发送ACK后进入TIME_WAIT；经过2MSL后进入CLOSED状态。'
    },
    {
      type: 'single',
      year: '2021',
      question: '若大小为12B的应用层数据分别通过1个UDP数据报和1个TCP段传输，则该UDP数据报和TCP段实现的有效载荷（应用层数据）最大传输效率分别是（）。',
      options: {
        A: '37.5%, 16.7%',
        B: '37.5%, 37.5%',
        C: '60.0%, 16.7%',
        D: '60.0%, 37.5%'
      },
      answer: 'D',
      analysis: 'UDP首部8B，TCP首部最短20B。UDP传输效率=12/(12+8)=60%；TCP传输效率=12/(12+20)=37.5%。'
    },
    {
      type: 'single',
      year: '2022',
      question: '假设主机甲和主机乙已建立一个TCP连接，最大段长MSS=1KB，甲一直有数据向乙发送，当甲的拥塞窗口为16KB时，计时器发生了超时，则甲的拥塞窗口再次增长到16KB所需要的时间至少是（）。',
      options: {
        A: '4 RTT',
        B: '5 RTT',
        C: '11 RTT',
        D: '16 RTT'
      },
      answer: 'C',
      analysis: '超时时ssthresh变为cwnd的一半(8KB)，cwnd置为1KB。慢开始阶段：1→2→4→8(3RTT达到ssthresh)。拥塞避免阶段(线性增长)：9→10→...→16(8RTT)。总共11RTT。'
    },
    {
      type: 'single',
      year: '2022',
      question: '假设客户C和服务器S已建立一个TCP连接，通信往返时间RTT=50ms，最长报文段寿命MSL=800ms，数据传输结束后，C主动请求断开连接。若从C主动向S发出FIN段时刻算起，则C和S进入CLOSED状态所需的时间至少分别是（）。',
      options: {
        A: '850 ms, 50 ms',
        B: '1650 ms, 50 ms',
        C: '850 ms, 75 ms',
        D: '1650 ms, 75 ms'
      },
      answer: 'D',
      analysis: '服务器S：收到FIN后发ACK和FIN，收到C的ACK后进入CLOSED，最少需要1.5RTT=75ms。客户C：发FIN后收到S的FIN，发ACK进入TIME_WAIT，需等待2MSL才能进入CLOSED。总时间=1RTT+2MSL=50+1600=1650ms。'
    },
    {
      type: 'single',
      question: 'TCP协议提供什么类型的服务？',
      options: { A: '无连接不可靠', B: '面向连接可靠', C: '无连接可靠', D: '面向连接不可靠' },
      answer: 'B',
      analysis: 'TCP是面向连接的可靠传输协议，通过三次握手建立连接，使用确认、重传、流量控制等机制保证可靠性。'
    },
    {
      type: 'single',
      question: 'UDP协议的特点是什么？',
      options: { A: '可靠传输', B: '面向连接', C: '开销小速度快', D: '流量控制' },
      answer: 'C',
      analysis: 'UDP是无连接不可靠的传输协议，没有建立连接的开销，首部只有8字节，适合实时应用如视频、语音通信。'
    },
    {
      type: 'single',
      question: 'TCP三次握手的目的是什么？',
      options: { A: '数据传输', B: '建立连接', C: '释放连接', D: '差错控制' },
      answer: 'B',
      analysis: 'TCP三次握手用于建立连接，确保双方都能正常收发数据。SYN→SYN+ACK→ACK，三次握手后连接建立成功。'
    }
  ],

  // 第6章 应用层
  'ch6': [
    {
      type: 'single',
      year: '2022',
      question: '假设主机H通过HTTP/1.1请求浏览某Web服务器S上的Web页news408.html，news408.html引用了同目录下的1幅图像，news408.html文件大小为1MSS，图像文件大小为3MSS，H访问S的往返时间RTT=10ms，忽略HTTP响应报文的首部开销和TCP段传输时延。若H已完成域名解析，则从H请求与S建立TCP连接时刻起，到接收到全部内容止，所需的时间至少是（）。',
      options: {
        A: '30 ms',
        B: '40 ms',
        C: '50 ms',
        D: '60 ms'
      },
      answer: 'B',
      analysis: 'HTTP/1.1默认使用流水线的持久连接。第1个RTT：TCP三次握手+发送html请求。第2个RTT：收到html，发送图片请求。第3个RTT：收到2MSS图片数据(cwnd=2)。第4个RTT：收到剩余1MSS图片数据。总共4RTT=40ms。'
    },
    {
      type: 'single',
      question: 'HTTP协议默认使用哪个端口？',
      options: { A: '21', B: '22', C: '80', D: '443' },
      answer: 'C',
      analysis: 'HTTP默认端口80，HTTPS默认端口443，FTP默认端口21，SSH默认端口22。'
    },
    {
      type: 'single',
      question: 'DNS的主要功能是什么？',
      options: { A: '文件传输', B: '域名解析', C: '邮件传输', D: '远程登录' },
      answer: 'B',
      analysis: 'DNS（Domain Name System）的主要功能是将域名解析为IP地址，是互联网的"电话簿"。'
    },
    {
      type: 'single',
      question: 'HTTPS使用哪个端口？',
      options: { A: '80', B: '8080', C: '443', D: '8443' },
      answer: 'C',
      analysis: 'HTTPS默认使用443端口，通过SSL/TLS协议加密HTTP通信，保证数据传输安全。'
    },
    {
      type: 'single',
      question: 'FTP协议使用哪两个端口？',
      options: { A: '20和21', B: '22和23', C: '80和443', D: '25和110' },
      answer: 'A',
      analysis: 'FTP使用20端口传输数据，21端口传输控制命令。这种分离设计使得控制连接可以持续保持。'
    },
    {
      type: 'single',
      question: 'SMTP协议用于什么功能？',
      options: { A: '接收邮件', B: '发送邮件', C: '文件传输', D: '远程登录' },
      answer: 'B',
      analysis: 'SMTP（Simple Mail Transfer Protocol）用于发送邮件，POP3和IMAP用于接收邮件。'
    }
  ]
}

// 信息安全阶段测试题库（按章节）
export const informationSecurityQuizBank = {
  'ch1': [
    {
      type: 'single',
      question: '信息安全的三元组CIA分别对应（）。',
      options: { A: '机密性、完整性、可用性', B: '认证、授权、审计', C: '机密性、可追溯性、可用性', D: '身份、权限、日志' },
      answer: 'A',
      analysis: 'CIA是信息安全最基础的目标模型，分别是Confidentiality、Integrity、Availability。'
    },
    {
      type: 'single',
      question: '以下哪项属于被动攻击？',
      options: { A: '重放攻击', B: '流量分析与窃听', C: '拒绝服务', D: '数据篡改' },
      answer: 'B',
      analysis: '被动攻击以监听和分析为主，不直接篡改系统状态。'
    },
    {
      type: 'single',
      question: '风险评估中常见的风险表达可近似为（）。',
      options: { A: '风险=资产价值+威胁概率', B: '风险=威胁概率×影响程度', C: '风险=漏洞数量×资产数量', D: '风险=攻击次数-防护能力' },
      answer: 'B',
      analysis: '很多方法把风险量化为“发生可能性与后果影响”的乘积或组合。'
    }
  ],
  'ch2': [
    {
      type: 'single',
      question: '凯撒密码属于（）。',
      options: { A: '置换密码', B: '代换密码', C: '流密码', D: '分组密码' },
      answer: 'B',
      analysis: '凯撒密码通过字母表位移进行单表代换。'
    },
    {
      type: 'single',
      question: '古典密码分析中，最常用的方法之一是（）。',
      options: { A: '差分分析', B: '线性分析', C: '频率分析', D: '穷举分解质因数' },
      answer: 'C',
      analysis: '频率分析利用明文字母统计特征恢复密钥。'
    },
    {
      type: 'single',
      question: '一次一密获得“完美保密”的关键前提不包括（）。',
      options: { A: '密钥长度不小于明文', B: '密钥真正随机', C: '密钥重复使用', D: '密钥仅使用一次' },
      answer: 'C',
      analysis: '一次一密严禁复用密钥，复用会导致泄露。'
    }
  ],
  'ch3': [
    {
      type: 'single',
      question: 'AES属于（）。',
      options: { A: '非对称加密算法', B: '哈希算法', C: '对称分组密码算法', D: '数字签名算法' },
      answer: 'C',
      analysis: 'AES是典型对称分组密码。'
    },
    {
      type: 'single',
      question: '以下工作模式中，天然支持并行加密的是（）。',
      options: { A: 'CBC', B: 'CFB', C: 'CTR', D: 'PCBC' },
      answer: 'C',
      analysis: 'CTR通过计数器生成密钥流，易并行。'
    },
    {
      type: 'single',
      question: '若重复使用同一CTR计数器与密钥，会导致（）。',
      options: { A: '提升安全性', B: '密钥流复用风险', C: '只能影响完整性', D: '不影响安全' },
      answer: 'B',
      analysis: 'CTR本质是流密码思想，密钥流复用会严重泄露信息。'
    }
  ],
  'ch4': [
    {
      type: 'single',
      question: 'RSA的安全性主要依赖于（）。',
      options: { A: '离散对数困难', B: '哈希碰撞困难', C: '大整数分解困难', D: '格最短向量困难' },
      answer: 'C',
      analysis: '经典RSA建立在大整数分解问题困难性之上。'
    },
    {
      type: 'single',
      question: '数字签名主要提供（）。',
      options: { A: '机密性', B: '完整性与不可否认性', C: '仅可用性', D: '仅身份隐藏' },
      answer: 'B',
      analysis: '签名用于验证来源与完整性，并支持不可否认性。'
    },
    {
      type: 'single',
      question: 'PKI中用于绑定“身份-公钥”的核心对象是（）。',
      options: { A: '会话密钥', B: '数字证书', C: '随机数', D: '口令摘要' },
      answer: 'B',
      analysis: 'CA签发证书，将实体身份与公钥绑定。'
    }
  ],
  'ch5': [
    {
      type: 'single',
      question: 'Hash函数应满足的安全属性通常不包括（）。',
      options: { A: '原像抗性', B: '第二原像抗性', C: '抗碰撞性', D: '可逆性' },
      answer: 'D',
      analysis: '安全哈希函数应不可逆。'
    },
    {
      type: 'single',
      question: 'HMAC相比普通Hash的优势在于（）。',
      options: { A: '无需密钥', B: '可提供基于密钥的认证', C: '一定更快', D: '可替代加密' },
      answer: 'B',
      analysis: 'HMAC把密钥引入摘要计算，适合消息认证。'
    },
    {
      type: 'single',
      question: '防止重放攻击常见手段是加入（）。',
      options: { A: '固定口令', B: '时间戳/随机数', C: '更长明文', D: '公开密钥' },
      answer: 'B',
      analysis: '时间戳、nonce和序号都可用于抗重放。'
    }
  ],
  'ch6': [
    {
      type: 'single',
      question: '多因素认证中的“你知道的”通常指（）。',
      options: { A: '口令', B: 'UKey', C: '指纹', D: '人脸' },
      answer: 'A',
      analysis: '认证因子常分为所知、所有、所是。口令属于“所知”。'
    },
    {
      type: 'single',
      question: '挑战应答机制的核心作用是（）。',
      options: { A: '提高带宽', B: '证明实体掌握秘密且防重放', C: '隐藏IP地址', D: '压缩数据' },
      answer: 'B',
      analysis: '通过一次性挑战值避免旧报文被复用。'
    },
    {
      type: 'single',
      question: '会话固定攻击主要针对（）。',
      options: { A: '路由协议', B: '会话标识管理', C: '数据库备份', D: '磁盘加密' },
      answer: 'B',
      analysis: '攻击者预设或窃取会话标识来劫持登录态。'
    }
  ],
  'ch7': [
    {
      type: 'single',
      question: '以下哪项最能体现前向安全性（PFS）？',
      options: { A: '证书长期有效', B: '长期密钥泄露不解密历史会话', C: '口令长度足够', D: '使用对称加密' },
      answer: 'B',
      analysis: 'PFS保证长期密钥泄露时历史会话仍安全。'
    },
    {
      type: 'single',
      question: 'OCSP的主要作用是（）。',
      options: { A: '加密邮件正文', B: '在线查询证书状态', C: '分发会话密钥', D: '替代TLS握手' },
      answer: 'B',
      analysis: 'OCSP用于实时查询证书是否被吊销。'
    },
    {
      type: 'single',
      question: '密钥生命周期管理中不合理的做法是（）。',
      options: { A: '定期轮换', B: '最小权限访问', C: '明文硬编码密钥', D: '销毁归档' },
      answer: 'C',
      analysis: '硬编码密钥会造成严重泄露风险。'
    }
  ],
  'ch8': [
    {
      type: 'single',
      question: 'IPSec中负责提供机密性的协议通常是（）。',
      options: { A: 'AH', B: 'ESP', C: 'ARP', D: 'ICMP' },
      answer: 'B',
      analysis: 'ESP可提供加密与完整性保护，AH不提供加密。'
    },
    {
      type: 'single',
      question: 'IPSec隧道模式常用于（）。',
      options: { A: '主机到主机应用层通信', B: '网关到网关VPN', C: '本地回环接口', D: 'DNS解析' },
      answer: 'B',
      analysis: '隧道模式适合站点到站点VPN。'
    },
    {
      type: 'single',
      question: 'IKE的核心作用是（）。',
      options: { A: '转发IP分组', B: '协商并建立安全关联', C: '解析域名', D: '执行入侵检测' },
      answer: 'B',
      analysis: 'IKE用于协商算法、密钥与SA参数。'
    }
  ],
  'ch9': [
    {
      type: 'single',
      question: 'TLS握手阶段的主要目标不包括（）。',
      options: { A: '协商密码套件', B: '认证通信对端', C: '生成会话密钥', D: '压缩应用数据' },
      answer: 'D',
      analysis: '握手关注认证、协商与密钥建立，不以压缩为核心。'
    },
    {
      type: 'single',
      question: 'HTTPS本质是（）。',
      options: { A: 'HTTP over UDP', B: 'HTTP over TLS', C: 'FTP over TLS', D: 'SMTP over TLS' },
      answer: 'B',
      analysis: 'HTTPS是在传输层用TLS保护HTTP。'
    },
    {
      type: 'single',
      question: '若服务器仍启用弱密码套件，风险主要是（）。',
      options: { A: '页面变慢', B: '可能被降级或破解', C: '无法部署证书', D: '影响DNS缓存' },
      answer: 'B',
      analysis: '弱套件可能被利用，需按基线禁用。'
    }
  ],
  'ch10': [
    {
      type: 'single',
      question: 'PGP常采用的加密方式是（）。',
      options: { A: '仅对称加密', B: '仅非对称加密', C: '混合加密', D: '仅哈希' },
      answer: 'C',
      analysis: 'PGP通常用公钥加密会话密钥，再用对称加密正文。'
    },
    {
      type: 'single',
      question: 'S/MIME主要依赖于（）。',
      options: { A: 'DNSSEC', B: 'PKI证书体系', C: '区块链签名', D: '口令学' },
      answer: 'B',
      analysis: 'S/MIME通过X.509证书进行邮件签名与加密。'
    },
    {
      type: 'single',
      question: '防钓鱼邮件的有效手段包括（）。',
      options: { A: '关闭日志', B: 'SPF/DKIM/DMARC策略', C: '仅提高带宽', D: '禁用TLS' },
      answer: 'B',
      analysis: '邮件域认证机制能显著降低伪造邮件风险。'
    }
  ],
  'ch11': [
    {
      type: 'single',
      question: 'SET协议引入双重签名的主要目的之一是（）。',
      options: { A: '降低网络延迟', B: '分离订单信息与支付信息可见性', C: '替代证书', D: '取消加密' },
      answer: 'B',
      analysis: '双重签名同时保证关联性与隐私分离。'
    },
    {
      type: 'single',
      question: '电子商务支付安全中，最核心的安全诉求不包括（）。',
      options: { A: '交易机密性', B: '身份真实性', C: '不可否认性', D: '无限匿名性' },
      answer: 'D',
      analysis: '支付场景通常强调可审计、可追责，不追求“无限匿名”。'
    },
    {
      type: 'single',
      question: '现代支付协议常使用Token化技术，其主要作用是（）。',
      options: { A: '替代真实敏感数据传输', B: '提升CPU频率', C: '压缩图片', D: '替代TLS证书' },
      answer: 'A',
      analysis: 'Token化通过映射替代真实卡号等敏感数据，降低泄露风险。'
    }
  ]
}

export const courseQuizBank = {
  'computer-networks': quizBank,
  'information-security': informationSecurityQuizBank
}

export default quizBank
