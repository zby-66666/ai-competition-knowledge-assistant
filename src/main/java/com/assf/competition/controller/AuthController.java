package com.assf.competition.controller;

import com.assf.competition.common.Result;
import com.assf.competition.domain.dto.LoginRequest;
import com.assf.competition.domain.dto.PasswordResetConfirmDTO;
import com.assf.competition.domain.dto.PasswordResetRequestDTO;
import com.assf.competition.domain.dto.RegisterRequest;
import com.assf.competition.domain.vo.LoginVO;
import com.assf.competition.domain.vo.UserInfoVO;
import com.assf.competition.security.JwtTokenProvider;
import com.assf.competition.service.AuthService;
import com.assf.competition.service.RegisterService;
import com.assf.competition.service.TokenBlacklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "认证接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RegisterService registerService;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;

    @Operation(summary = "用户登录")
    @PostMapping("/auth/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @Operation(summary = "用户注销")
    @PostMapping("/auth/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String jti = jwtTokenProvider.getJtiFromToken(token);
                long remaining = jwtTokenProvider.getRemainingTime(token);
                tokenBlacklistService.addToBlacklist(jti, remaining);
                log.info("用户注销成功，Token 已加入黑名单");
            } catch (Exception e) {
                log.warn("注销时解析 Token 失败: {}", e.getMessage());
            }
        }
        return Result.success();
    }

    @Operation(summary = "学生注册")
    @PostMapping("/auth/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        registerService.register(request);
        return Result.success();
    }

    @Operation(summary = "请求重置密码验证码")
    @PostMapping("/auth/password/reset/request")
    public Result<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequestDTO request,
            HttpServletRequest httpRequest) {
        String ip = getClientIp(httpRequest);
        registerService.requestPasswordReset(request, ip);
        return Result.success();
    }

    @Operation(summary = "确认重置密码")
    @PostMapping("/auth/password/reset/confirm")
    public Result<Void> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmDTO request) {
        registerService.confirmPasswordReset(request);
        return Result.success();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<UserInfoVO> getCurrentUser() {
        return Result.success(authService.getCurrentUserInfo());
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
