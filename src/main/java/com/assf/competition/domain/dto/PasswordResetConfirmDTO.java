package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordResetConfirmDTO {
    
    @NotBlank(message = "账号不能为空")
    private String account;
    
    @NotBlank(message = "验证方式不能为空")
    private String channel; // PHONE / EMAIL
    
    @NotBlank(message = "手机号/邮箱不能为空")
    private String target;
    
    @NotBlank(message = "验证码不能为空")
    @Size(min = 6, max = 6, message = "验证码为6位")
    private String code;
    
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度6-32位")
    private String newPassword;
}
