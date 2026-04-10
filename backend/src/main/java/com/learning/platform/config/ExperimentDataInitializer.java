package com.learning.platform.config;

import com.learning.platform.dto.CreateExperimentRequest;
import com.learning.platform.dto.ExperimentDto;
import com.learning.platform.entity.Course;
import com.learning.platform.entity.User;
import com.learning.platform.enums.DifficultyLevel;
import com.learning.platform.repository.CourseRepository;
import com.learning.platform.repository.ExperimentRepository;
import com.learning.platform.repository.UserRepository;
import com.learning.platform.service.ExperimentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 实验数据初始化器
 * 用于初始化实验指导书和示例实验
 */
@Component
@Order(4)
@RequiredArgsConstructor
@Slf4j
public class ExperimentDataInitializer implements CommandLineRunner {

    private final ExperimentRepository experimentRepository;
    private final ExperimentService experimentService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        // 检查是否已有实验数据
        long experimentCount = experimentRepository.count();
        log.info("当前实验数量: {}", experimentCount);
        
        if (experimentCount > 0) {
            log.info("实验数据已存在，跳过初始化");
            return;
        }

        log.info("开始初始化实验数据...");

        try {
            // 获取第一个课程和教师
            Course course = courseRepository.findAll().stream()
                    .findFirst()
                    .orElse(null);
            
            User teacher = userRepository.findAll().stream()
                    .filter(u -> "TEACHER".equals(u.getRole().name()) || "ADMIN".equals(u.getRole().name()))
                    .findFirst()
                    .orElse(null);

            if (course == null) {
                log.warn("未找到课程，跳过实验初始化");
                return;
            }
            
            if (teacher == null) {
                log.warn("未找到教师，跳过实验初始化");
                return;
            }

            log.info("使用课程: {}, 教师: {}", course.getTitle(), teacher.getUsername());

            // 创建实验2：数据包分析实验
            createPacketAnalysisExperiment(course.getId(), teacher.getId());

            log.info("实验数据初始化完成");
        } catch (Exception e) {
            log.error("实验数据初始化失败", e);
        }
    }

    /**
     * 创建数据包分析实验
     */
    private void createPacketAnalysisExperiment(String courseId, String teacherId) {
        String instructionContent = "请下载PDF查看完整的实验指导书。";
        String templateContent = generatePacketAnalysisTemplate();
        String gradingRubric = generateGradingRubric();

        CreateExperimentRequest request = CreateExperimentRequest.builder()
                .title("实验2：数据包分析实验")
                .description("通过Wireshark工具分析网络数据包，理解TCP/IP协议栈的工作原理，掌握常见网络协议的报文格式和交互过程。")
                .instructionContent(instructionContent)
                .instructionAttachment("experiments/instructions/lab2-packet-analysis.pdf")
                .courseId(courseId)
                .difficultyLevel(DifficultyLevel.INTERMEDIATE)
                .estimatedMinutes(120)
                .maxScore(100)
                .deadline(LocalDateTime.of(2026, 5, 30, 23, 59, 59))
                .aiGradingEnabled(true)
                .gradingRubric(gradingRubric)
                .templateContent(templateContent)
                .orderIndex(1)
                .build();

        // 创建实验
        ExperimentDto experiment = experimentService.createExperiment(request, teacherId);
        log.info("已创建实验：{}", experiment.getTitle());
        
        // 立即发布实验
        try {
            experimentService.publishExperiment(experiment.getId(), teacherId);
            log.info("实验已发布：{}", experiment.getTitle());
        } catch (Exception e) {
            log.error("发布实验失败：{}", experiment.getTitle(), e);
        }
    }

    /**
     * 生成实验报告模板
     */
    private String generatePacketAnalysisTemplate() {
        return """
                # 实验2：数据包分析实验报告
                
                ## 基本信息
                - 姓名：
                - 学号：
                - 班级：
                - 实验日期：
                - 提交日期：
                
                ## 一、实验目的
                （简要说明本次实验的目的和要学习的内容）
                
                ## 二、实验环境
                - 操作系统：
                - Wireshark版本：
                - 网络环境：
                
                ## 三、实验内容与步骤
                
                ### 任务1：HTTP协议分析
                
                #### 1.1 实验步骤
                （描述你的操作步骤）
                
                #### 1.2 抓包截图
                （插入HTTP请求和响应的截图）
                
                #### 1.3 报文分析
                - 请求方法：
                - 请求URL：
                - HTTP版本：
                - 重要头部字段：
                - 响应状态码：
                - 响应内容类型：
                
                #### 1.4 分析说明
                （详细解释HTTP协议的工作过程）
                
                ### 任务2：DNS协议分析
                
                #### 2.1 实验步骤
                （描述你的操作步骤）
                
                #### 2.2 抓包截图
                （插入DNS查询和响应的截图）
                
                #### 2.3 报文分析
                - 查询域名：
                - DNS服务器：
                - 查询类型：
                - 解析结果：
                - TTL值：
                
                #### 2.4 分析说明
                （详细解释DNS协议的工作过程）
                
                ### 任务3：TCP三次握手分析
                
                #### 3.1 实验步骤
                （描述你的操作步骤）
                
                #### 3.2 抓包截图
                （插入三次握手的三个数据包截图）
                
                #### 3.3 报文分析
                
                **第一次握手（SYN）：**
                - 源端口：
                - 目的端口：
                - 序列号：
                - 标志位：
                
                **第二次握手（SYN-ACK）：**
                - 源端口：
                - 目的端口：
                - 序列号：
                - 确认号：
                - 标志位：
                
                **第三次握手（ACK）：**
                - 源端口：
                - 目的端口：
                - 序列号：
                - 确认号：
                - 标志位：
                
                #### 3.4 分析说明
                （详细解释TCP三次握手的过程和原理）
                
                ### 任务4：ARP协议分析
                
                #### 4.1 实验步骤
                （描述你的操作步骤）
                
                #### 4.2 抓包截图
                （插入ARP请求和应答的截图）
                
                #### 4.3 报文分析
                - 硬件类型：
                - 协议类型：
                - 操作类型：
                - 发送方MAC地址：
                - 发送方IP地址：
                - 目标MAC地址：
                - 目标IP地址：
                
                #### 4.4 分析说明
                （详细解释ARP协议的工作过程）
                
                ## 四、实验结果与分析
                
                ### 4.1 主要发现
                （总结实验中的主要发现和观察结果）
                
                ### 4.2 协议对比
                （对比分析不同协议的特点和应用场景）
                
                ### 4.3 问题与解决
                （记录实验中遇到的问题及解决方法）
                
                ## 五、实验总结
                
                ### 5.1 知识收获
                （总结通过本次实验学到的知识）
                
                ### 5.2 技能提升
                （说明在工具使用和分析能力方面的提升）
                
                ### 5.3 思考与建议
                （对实验内容和方法的思考，以及改进建议）
                
                ## 六、附录
                （如有其他补充材料，可在此添加）
                """;
    }

    /**
     * 生成评分标准
     */
    private String generateGradingRubric() {
        return """
                {
                  "purpose": {
                    "weight": 15,
                    "description": "实验目的理解",
                    "criteria": "清楚阐述实验目的，理解各协议的学习意义"
                  },
                  "procedure": {
                    "weight": 25,
                    "description": "实验步骤完整性",
                    "criteria": "完成所有实验任务，步骤描述清晰完整"
                  },
                  "analysis": {
                    "weight": 35,
                    "description": "报文分析准确性",
                    "criteria": "准确分析各协议报文格式，正确解释字段含义"
                  },
                  "conclusion": {
                    "weight": 20,
                    "description": "总结与思考",
                    "criteria": "总结全面，有深入思考和个人见解"
                  },
                  "format": {
                    "weight": 5,
                    "description": "报告格式规范",
                    "criteria": "格式规范，结构清晰，语言流畅"
                  }
                }
                """;
    }
}
