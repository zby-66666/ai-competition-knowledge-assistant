package com.assf.competition.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * JWT Token 黑名单服务
 * 用于在用户注销时将 Token 加入黑名单，实现强制下线功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";

    /**
     * 将 Token 加入黑名单
     * 
     * @param jti           Token 的唯一标识 (JWT ID)
     * @param expireSeconds 剩余过期时间（秒）
     */
    public void addToBlacklist(String jti, long expireSeconds) {
        if (jti == null || jti.isEmpty()) {
            log.warn("尝试将空的 jti 加入黑名单");
            return;
        }
        if (expireSeconds > 0) {
            String key = BLACKLIST_PREFIX + jti;
            try {
                redisTemplate.opsForValue().set(key, "1", expireSeconds, TimeUnit.SECONDS);
                log.info("Token [{}] 已加入黑名单，过期时间：{}秒", jti, expireSeconds);
            } catch (RedisConnectionFailureException e) {
                log.error("Redis 不可用，无法写入 Token 黑名单。jti={}", jti, e);
            } catch (Exception e) {
                log.error("写入 Token 黑名单失败。jti={}", jti, e);
            }
        }
    }

    /**
     * 检查 Token 是否在黑名单中
     * 
     * @param jti Token 的唯一标识
     * @return true 表示已在黑名单中（已注销）
     */
    public boolean isBlacklisted(String jti) {
        if (jti == null || jti.isEmpty()) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jti));
        } catch (RedisConnectionFailureException e) {
            // Redis 异常时降级放行，避免鉴权链路因基础设施故障直接 500。
            log.warn("Redis 不可用，跳过 Token 黑名单校验。jti={}", jti);
            return false;
        } catch (Exception e) {
            log.error("Token 黑名单校验失败，按未命中处理。jti={}", jti, e);
            return false;
        }
    }
}
