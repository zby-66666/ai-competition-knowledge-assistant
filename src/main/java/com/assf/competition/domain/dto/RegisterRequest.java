package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    
    @NotBlank(message = "学号不能为空")
    @Size(max = 32, message = "学号最长32位")
    private String studentNo;
    
    @NotBlank(message = "姓名不能为空")
    @Size(max = 64, message = "姓名最长64位")
    private String name;
    
    @Size(max = 128, message = "学院最长128位")
    private String college;
    
    @Size(max = 128, message = "专业最长128位")
    private String major;
    
    /** 手机号（与email至少填一个） */
    @Size(max = 20, message = "手机号最长20位")
    private String phone;
    
    /** 邮箱（与phone至少填一个） */
    @Size(max = 128, message = "邮箱最长128位")
    private String email;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度6-32位")
    private String password;
}
