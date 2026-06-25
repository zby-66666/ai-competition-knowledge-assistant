package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("password_reset_token")
public class PasswordResetToken {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /** PHONE / EMAIL */
    private String channel;
    
    /** 手机号或邮箱 */
    private String target;
    
    /** BCrypt 编码后的验证码 */
    private String codeHash;
    
    private LocalDateTime expiresAt;
    
    /** 0=未使用, 1=已使用 */
    private Integer used;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime usedAt;
    
    private String requestIp;
}
