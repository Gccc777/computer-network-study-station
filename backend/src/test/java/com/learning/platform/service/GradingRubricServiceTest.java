package com.learning.platform.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.platform.dto.CreateGradingRubricTemplateRequest;
import com.learning.platform.dto.GradingRubricTemplateDto;
import com.learning.platform.dto.UpdateGradingRubricTemplateRequest;
import com.learning.platform.dto.ai.GradingRubric;
import com.learning.platform.entity.GradingRubricTemplate;
import com.learning.platform.entity.User;
import com.learning.platform.exception.BusinessException;
import com.learning.platform.repository.GradingRubricTemplateRepository;
import com.learning.platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 评分标准服务单元测试
 * 测试评分标准配置和验证功能
 * 需求: 5.5 - 支持教师自定义评分标准和权重配置
 */
@ExtendWith(MockitoExtension.class)
class GradingRubricServiceTest {

    @Mock
    private GradingRubricTemplateRepository templateRepository;

    @Mock
    private UserRepository userRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private GradingRubricService gradingRubricService;

    private String validRubricContent;
    private String teacherId;
    private GradingRubricTemplate existingTemplate;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        teacherId = "teacher-123";
        
        // 创建有效的评分标准JSON
        GradingRubric validRubric = GradingRubric.builder()
                .totalScore(100)
                .description("测试评分标准")
                .items(List.of(
                        GradingRubric.RubricItem.builder()
                                .name("实验目的理解")
                                .key("purpose")
                                .maxScore(25)
                                .weight(25)
                                .criteria("清晰阐述实验目的")
                                .build(),
                        GradingRubric.RubricItem.builder()
                                .name("实验步骤完整性")
                                .key("procedure")
                                .maxScore(25)
                                .weight(25)
                                .criteria("实验步骤描述完整")
                                .build(),
                        GradingRubric.RubricItem.builder()
                                .name("结果分析准确性")
                                .key("analysis")
                                .maxScore(25)
                                .weight(25)
                                .criteria("实验结果分析准确")
                                .build(),
                        GradingRubric.RubricItem.builder()
                                .name("总结与思考")
                                .key("conclusion")
                                .maxScore(25)
                                .weight(25)
                                .criteria("总结全面")
                                .build()
                ))
                .build();
        validRubricContent = objectMapper.writeValueAsString(validRubric);

        // 创建已存在的模板
        existingTemplate = GradingRubricTemplate.builder()
                .id("template-123")
                .name("测试模板")
                .description("测试描述")
                .rubricContent(validRubricContent)
                .totalScore(100)
                .creatorId(teacherId)
                .isSystemDefault(false)
                .isPublic(false)
                .usageCount(0)
                .courseType("计算机网络")
                .build();
    }

    @Nested
    @DisplayName("评分标准模板创建测试")
    class CreateTemplateTests {

        @Test
        @DisplayName("应该成功创建有效的评分标准模板")
        void shouldCreateTemplateWithValidData() {
            // Given
            CreateGradingRubricTemplateRequest request = CreateGradingRubricTemplateRequest.builder()
                    .name("新评分标准")
                    .description("新评分标准描述")
                    .rubricContent(validRubricContent)
                    .totalScore(100)
                    .isPublic(false)
                    .courseType("信息安全")
                    .build();

            GradingRubricTemplate savedTemplate = GradingRubricTemplate.builder()
                    .id("new-template-123")
                    .name(request.getName())
                    .description(request.getDescription())
                    .rubricContent(request.getRubricContent())
                    .totalScore(request.getTotalScore())
                    .creatorId(teacherId)
                    .isPublic(false)
                    .usageCount(0)
                    .courseType(request.getCourseType())
                    .build();

            when(templateRepository.save(any(GradingRubricTemplate.class))).thenReturn(savedTemplate);
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            GradingRubricTemplateDto result = gradingRubricService.createTemplate(request, teacherId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo("new-template-123");
            assertThat(result.getName()).isEqualTo("新评分标准");
            assertThat(result.getTotalScore()).isEqualTo(100);
            assertThat(result.getCourseType()).isEqualTo("信息安全");
            
            verify(templateRepository).save(any(GradingRubricTemplate.class));
        }

        @Test
        @DisplayName("创建模板时应使用默认总分100")
        void shouldUseDefaultTotalScoreWhenNotProvided() {
            // Given
            CreateGradingRubricTemplateRequest request = CreateGradingRubricTemplateRequest.builder()
                    .name("新评分标准")
                    .rubricContent(validRubricContent)
                    .build();

            GradingRubricTemplate savedTemplate = GradingRubricTemplate.builder()
                    .id("new-template-123")
                    .name(request.getName())
                    .rubricContent(request.getRubricContent())
                    .totalScore(100)
                    .creatorId(teacherId)
                    .build();

            when(templateRepository.save(any(GradingRubricTemplate.class))).thenReturn(savedTemplate);
            when(userRepository.findById(teacherId)).thenReturn(Optional.empty());

            // When
            GradingRubricTemplateDto result = gradingRubricService.createTemplate(request, teacherId);

            // Then
            assertThat(result.getTotalScore()).isEqualTo(100);
        }
    }

    @Nested
    @DisplayName("评分标准内容验证测试")
    class ValidateRubricContentTests {

        @Test
        @DisplayName("应该接受有效的评分标准内容")
        void shouldAcceptValidRubricContent() {
            // When & Then - 不应抛出异常
            gradingRubricService.validateRubricContent(validRubricContent);
        }

        @Test
        @DisplayName("空评分标准内容应该抛出异常")
        void shouldRejectEmptyRubricContent() {
            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(""))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("评分标准内容不能为空");
        }

        @Test
        @DisplayName("null评分标准内容应该抛出异常")
        void shouldRejectNullRubricContent() {
            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(null))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("评分标准内容不能为空");
        }

        @Test
        @DisplayName("无效JSON格式应该抛出异常")
        void shouldRejectInvalidJsonFormat() {
            // Given
            String invalidJson = "{ invalid json }";

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(invalidJson))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("评分标准格式无效");
        }

        @Test
        @DisplayName("没有评分项的评分标准应该抛出异常")
        void shouldRejectRubricWithoutItems() throws JsonProcessingException {
            // Given
            GradingRubric rubricWithoutItems = GradingRubric.builder()
                    .totalScore(100)
                    .items(List.of())
                    .build();
            String content = objectMapper.writeValueAsString(rubricWithoutItems);

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(content))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("评分标准必须包含至少一个评分项");
        }

        @Test
        @DisplayName("评分项名称为空应该抛出异常")
        void shouldRejectRubricItemWithEmptyName() throws JsonProcessingException {
            // Given
            GradingRubric rubricWithEmptyName = GradingRubric.builder()
                    .totalScore(100)
                    .items(List.of(
                            GradingRubric.RubricItem.builder()
                                    .name("")
                                    .maxScore(50)
                                    .build()
                    ))
                    .build();
            String content = objectMapper.writeValueAsString(rubricWithEmptyName);

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(content))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("评分项名称不能为空");
        }

        @Test
        @DisplayName("评分项分数为0或负数应该抛出异常")
        void shouldRejectRubricItemWithInvalidScore() throws JsonProcessingException {
            // Given
            GradingRubric rubricWithInvalidScore = GradingRubric.builder()
                    .totalScore(100)
                    .items(List.of(
                            GradingRubric.RubricItem.builder()
                                    .name("测试项")
                                    .maxScore(0)
                                    .build()
                    ))
                    .build();
            String content = objectMapper.writeValueAsString(rubricWithInvalidScore);

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.validateRubricContent(content))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("评分项分数必须大于0");
        }
    }

    @Nested
    @DisplayName("评分标准模板更新测试")
    class UpdateTemplateTests {

        @Test
        @DisplayName("应该成功更新自己创建的模板")
        void shouldUpdateOwnTemplate() {
            // Given
            UpdateGradingRubricTemplateRequest request = UpdateGradingRubricTemplateRequest.builder()
                    .name("更新后的名称")
                    .description("更新后的描述")
                    .totalScore(80)
                    .build();

            when(templateRepository.findById("template-123")).thenReturn(Optional.of(existingTemplate));
            when(templateRepository.save(any(GradingRubricTemplate.class))).thenReturn(existingTemplate);
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            GradingRubricTemplateDto result = gradingRubricService.updateTemplate("template-123", request, teacherId);

            // Then
            assertThat(result).isNotNull();
            verify(templateRepository).save(any(GradingRubricTemplate.class));
        }

        @Test
        @DisplayName("更新不存在的模板应该抛出异常")
        void shouldThrowExceptionWhenTemplateNotFound() {
            // Given
            UpdateGradingRubricTemplateRequest request = UpdateGradingRubricTemplateRequest.builder()
                    .name("更新后的名称")
                    .build();

            when(templateRepository.findById("nonexistent")).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.updateTemplate("nonexistent", request, teacherId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("模板不存在: nonexistent");
        }

        @Test
        @DisplayName("更新他人创建的模板应该抛出异常")
        void shouldThrowExceptionWhenUpdatingOthersTemplate() {
            // Given
            GradingRubricTemplate othersTemplate = GradingRubricTemplate.builder()
                    .id("others-template")
                    .creatorId("other-teacher")
                    .isSystemDefault(false)
                    .build();

            UpdateGradingRubricTemplateRequest request = UpdateGradingRubricTemplateRequest.builder()
                    .name("更新后的名称")
                    .build();

            when(templateRepository.findById("others-template")).thenReturn(Optional.of(othersTemplate));

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.updateTemplate("others-template", request, teacherId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("无权修改此模板");
        }

        @Test
        @DisplayName("更新系统默认模板应该抛出异常")
        void shouldThrowExceptionWhenUpdatingSystemDefaultTemplate() {
            // Given
            GradingRubricTemplate systemTemplate = GradingRubricTemplate.builder()
                    .id("system-template")
                    .creatorId(teacherId)
                    .isSystemDefault(true)
                    .build();

            UpdateGradingRubricTemplateRequest request = UpdateGradingRubricTemplateRequest.builder()
                    .name("更新后的名称")
                    .build();

            when(templateRepository.findById("system-template")).thenReturn(Optional.of(systemTemplate));

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.updateTemplate("system-template", request, teacherId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("系统默认模板不能修改");
        }
    }

    @Nested
    @DisplayName("评分标准模板删除测试")
    class DeleteTemplateTests {

        @Test
        @DisplayName("应该成功删除自己创建的模板")
        void shouldDeleteOwnTemplate() {
            // Given
            when(templateRepository.findById("template-123")).thenReturn(Optional.of(existingTemplate));
            doNothing().when(templateRepository).delete(existingTemplate);

            // When
            gradingRubricService.deleteTemplate("template-123", teacherId);

            // Then
            verify(templateRepository).delete(existingTemplate);
        }

        @Test
        @DisplayName("删除他人创建的模板应该抛出异常")
        void shouldThrowExceptionWhenDeletingOthersTemplate() {
            // Given
            GradingRubricTemplate othersTemplate = GradingRubricTemplate.builder()
                    .id("others-template")
                    .creatorId("other-teacher")
                    .build();

            when(templateRepository.findById("others-template")).thenReturn(Optional.of(othersTemplate));

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.deleteTemplate("others-template", teacherId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("无权删除此模板");
        }

        @Test
        @DisplayName("删除系统默认模板应该抛出异常")
        void shouldThrowExceptionWhenDeletingSystemDefaultTemplate() {
            // Given
            GradingRubricTemplate systemTemplate = GradingRubricTemplate.builder()
                    .id("system-template")
                    .creatorId(teacherId)
                    .isSystemDefault(true)
                    .build();

            when(templateRepository.findById("system-template")).thenReturn(Optional.of(systemTemplate));

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.deleteTemplate("system-template", teacherId))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("系统默认模板不能删除");
        }
    }

    @Nested
    @DisplayName("评分标准解析和序列化测试")
    class ParseAndSerializeTests {

        @Test
        @DisplayName("应该正确解析有效的评分标准内容")
        void shouldParseValidRubricContent() {
            // When
            GradingRubric result = gradingRubricService.parseRubric(validRubricContent);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalScore()).isEqualTo(100);
            assertThat(result.getItems()).hasSize(4);
            assertThat(result.getItems().get(0).getName()).isEqualTo("实验目的理解");
        }

        @Test
        @DisplayName("解析空内容应该返回默认评分标准")
        void shouldReturnDefaultRubricForEmptyContent() {
            // When
            GradingRubric result = gradingRubricService.parseRubric("");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalScore()).isEqualTo(100);
            assertThat(result.getItems()).hasSize(4);
        }

        @Test
        @DisplayName("解析null内容应该返回默认评分标准")
        void shouldReturnDefaultRubricForNullContent() {
            // When
            GradingRubric result = gradingRubricService.parseRubric(null);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalScore()).isEqualTo(100);
        }

        @Test
        @DisplayName("解析无效JSON应该返回默认评分标准")
        void shouldReturnDefaultRubricForInvalidJson() {
            // When
            GradingRubric result = gradingRubricService.parseRubric("{ invalid }");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalScore()).isEqualTo(100);
        }

        @Test
        @DisplayName("应该正确序列化评分标准")
        void shouldSerializeRubricCorrectly() {
            // Given
            GradingRubric rubric = GradingRubric.createDefault();

            // When
            String result = gradingRubricService.serializeRubric(rubric);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).contains("\"totalScore\":100");
            assertThat(result).contains("\"items\"");
        }
    }

    @Nested
    @DisplayName("默认评分标准测试")
    class DefaultRubricTests {

        @Test
        @DisplayName("应该返回有效的默认评分标准")
        void shouldReturnValidDefaultRubric() {
            // When
            GradingRubric result = gradingRubricService.getDefaultRubric();

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalScore()).isEqualTo(100);
            assertThat(result.getItems()).hasSize(4);
            
            // 验证默认评分项
            assertThat(result.getItems().stream().map(GradingRubric.RubricItem::getName))
                    .containsExactly("实验目的理解", "实验步骤完整性", "结果分析准确性", "总结与思考");
            
            // 验证权重总和为100
            int totalWeight = result.getItems().stream()
                    .mapToInt(GradingRubric.RubricItem::getWeight)
                    .sum();
            assertThat(totalWeight).isEqualTo(100);
        }
    }

    @Nested
    @DisplayName("模板使用次数测试")
    class UsageCountTests {

        @Test
        @DisplayName("使用模板应该增加使用次数")
        void shouldIncrementUsageCount() {
            // Given
            existingTemplate.setUsageCount(5);
            when(templateRepository.findById("template-123")).thenReturn(Optional.of(existingTemplate));
            when(templateRepository.save(any(GradingRubricTemplate.class))).thenAnswer(invocation -> {
                GradingRubricTemplate saved = invocation.getArgument(0);
                return saved;
            });
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            GradingRubricTemplateDto result = gradingRubricService.useTemplate("template-123");

            // Then
            assertThat(result.getUsageCount()).isEqualTo(6);
            verify(templateRepository).save(any(GradingRubricTemplate.class));
        }
    }

    @Nested
    @DisplayName("模板复制测试")
    class CopyTemplateTests {

        @Test
        @DisplayName("应该成功复制模板")
        void shouldCopyTemplateSuccessfully() {
            // Given
            when(templateRepository.findById("template-123")).thenReturn(Optional.of(existingTemplate));
            
            GradingRubricTemplate copiedTemplate = GradingRubricTemplate.builder()
                    .id("copied-template-123")
                    .name(existingTemplate.getName() + " (副本)")
                    .description(existingTemplate.getDescription())
                    .rubricContent(existingTemplate.getRubricContent())
                    .totalScore(existingTemplate.getTotalScore())
                    .creatorId(teacherId)
                    .isPublic(false)
                    .usageCount(0)
                    .courseType(existingTemplate.getCourseType())
                    .build();
            
            when(templateRepository.save(any(GradingRubricTemplate.class))).thenReturn(copiedTemplate);
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            GradingRubricTemplateDto result = gradingRubricService.copyTemplate("template-123", teacherId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("测试模板 (副本)");
            assertThat(result.getIsPublic()).isFalse();
            assertThat(result.getUsageCount()).isEqualTo(0);
            verify(templateRepository).save(any(GradingRubricTemplate.class));
        }
    }

    @Nested
    @DisplayName("模板查询测试")
    class QueryTemplateTests {

        @Test
        @DisplayName("应该成功获取模板详情")
        void shouldGetTemplateDetails() {
            // Given
            when(templateRepository.findById("template-123")).thenReturn(Optional.of(existingTemplate));
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            GradingRubricTemplateDto result = gradingRubricService.getTemplate("template-123");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo("template-123");
            assertThat(result.getName()).isEqualTo("测试模板");
        }

        @Test
        @DisplayName("获取不存在的模板应该抛出异常")
        void shouldThrowExceptionWhenTemplateNotFound() {
            // Given
            when(templateRepository.findById("nonexistent")).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> gradingRubricService.getTemplate("nonexistent"))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("模板不存在: nonexistent");
        }

        @Test
        @DisplayName("应该获取教师的模板列表")
        void shouldGetTeacherTemplates() {
            // Given
            when(templateRepository.findByCreatorIdOrderByCreatedAtDesc(teacherId))
                    .thenReturn(List.of(existingTemplate));
            when(userRepository.findById(teacherId)).thenReturn(Optional.of(
                    User.builder().id(teacherId).username("teacher").build()
            ));

            // When
            List<GradingRubricTemplateDto> result = gradingRubricService.getTeacherTemplates(teacherId);

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).isEqualTo("测试模板");
        }

        @Test
        @DisplayName("应该获取系统默认模板列表")
        void shouldGetSystemDefaultTemplates() {
            // Given
            GradingRubricTemplate systemTemplate = GradingRubricTemplate.builder()
                    .id("system-template")
                    .name("系统默认模板")
                    .rubricContent(validRubricContent)
                    .creatorId("system")
                    .isSystemDefault(true)
                    .build();

            when(templateRepository.findByIsSystemDefaultTrueOrderByNameAsc())
                    .thenReturn(List.of(systemTemplate));
            when(userRepository.findById("system")).thenReturn(Optional.empty());

            // When
            List<GradingRubricTemplateDto> result = gradingRubricService.getSystemDefaultTemplates();

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsSystemDefault()).isTrue();
        }
    }
}
