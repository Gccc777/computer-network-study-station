package com.learning.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息更新DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {
    
    @Email(message = "邮箱格式无效")
    private String email;
    
    @Size(max = 50, message = "名字长度不能超过50个字符")
    private String firstName;
    
    @Size(max = 50, message = "姓氏长度不能超过50个字符")
    private String lastName;
    
    private String avatar;
    
    @Size(max = 20, message = "学号长度不能超过20个字符")
    private String studentId;
    
    @Size(max = 100, message = "专业长度不能超过100个字符")
    private String major;
    
    private Integer grade;
}
