package com.assf.competition.service;

import com.assf.competition.domain.dto.PasswordResetConfirmDTO;
import com.assf.competition.domain.dto.PasswordResetRequestDTO;
import com.assf.competition.domain.dto.RegisterRequest;
import com.assf.competition.domain.entity.PasswordResetToken;
import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.PasswordResetTokenMapper;
import com.assf.competition.mapper.StudentProfileMapper;
import com.assf.competition.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterService {

    private final SysUserMapper sysUserMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final PasswordResetTokenMapper tokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final AcademicService academicService;

    /**
     * 学生注册
     */
    @Transactional
    public void register(RegisterRequest req) {
        // 校验 phone/email 至少一个
        if (isEmpty(req.getPhone()) && isEmpty(req.getEmail())) {
            throw new BusinessException("手机号和邮箱至少填写一个");
        }
        academicService.validateStudentCollegeMajor(req.getCollege(), req.getMajor());

        // 校验学号唯一（username = studentNo）
        Long existUser = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getStudentNo()));
        if (existUser > 0) {
            throw new BusinessException("该学号已注册");
        }

        // 校验手机号唯一
        if (!isEmpty(req.getPhone())) {
            Long existPhone = studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getPhone, req.getPhone()));
            if (existPhone > 0) {
                throw new BusinessException("该手机号已被使用");
            }
        }

        // 校验邮箱唯一
        if (!isEmpty(req.getEmail())) {
            Long existEmail = studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getEmail, req.getEmail()));
            if (existEmail > 0) {
                throw new BusinessException("该邮箱已被使用");
            }
        }

        // 创建 sys_user
        SysUser user = new SysUser();
        user.setUsername(req.getStudentNo());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRole("STUDENT");
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);

        // 创建 student_profile
        StudentProfile profile = new StudentProfile();
        profile.setUserId(user.getId());
        profile.setStudentNo(req.getStudentNo());
        profile.setName(req.getName());
        profile.setCollege(req.getCollege());
        profile.setMajor(req.getMajor());
        profile.setPhone(req.getPhone());
        profile.setEmail(req.getEmail());
        profile.setCreatedAt(LocalDateTime.now());
        studentProfileMapper.insert(profile);

        log.info("学生注册成功: studentNo={}, name={}", req.getStudentNo(), req.getName());
    }

    /**
     * 请求重置密码验证码
     */
    @Transactional
    public void requestPasswordReset(PasswordResetRequestDTO req, String requestIp) {
        String channel = req.getChannel().toUpperCase();
        if (!"PHONE".equals(channel) && !"EMAIL".equals(channel)) {
            // 静默返回，防止枚举
            log.warn("无效的验证方式: {}", channel);
            return;
        }

        // 查找用户（通过学号）
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getAccount())
                .last("limit 1"));
        if (user == null) {
            log.warn("找回密码-账号不存在: {}", req.getAccount());
            return; // 静默返回
        }

        // 查找学生档案
        StudentProfile profile = studentProfileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, user.getId())
                .last("limit 1"));
        if (profile == null) {
            log.warn("找回密码-学生档案不存在: userId={}", user.getId());
            return;
        }

        // 校验 target 是否匹配
        String storedTarget = "PHONE".equals(channel) ? profile.getPhone() : profile.getEmail();
        if (isEmpty(storedTarget) || !storedTarget.equals(req.getTarget())) {
            log.warn("找回密码-target不匹配: account={}, channel={}", req.getAccount(), channel);
            throw new BusinessException("与注册时填写手机号或者邮箱不一致");
        }

        // 限频：同一用户+channel 60秒内只能请求一次
        PasswordResetToken lastToken = tokenMapper.selectOne(new LambdaQueryWrapper<PasswordResetToken>()
                .eq(PasswordResetToken::getUserId, user.getId())
                .eq(PasswordResetToken::getChannel, channel)
                .eq(PasswordResetToken::getUsed, 0)
                .orderByDesc(PasswordResetToken::getCreatedAt)
                .last("limit 1"));
        if (lastToken != null && lastToken.getCreatedAt().plusSeconds(60).isAfter(LocalDateTime.now())) {
            log.warn("找回密码-请求过于频繁: userId={}", user.getId());
            throw new BusinessException("请求过于频繁，请60秒后再试");
        }

        // 作废旧 token
        tokenMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<PasswordResetToken>()
                .eq(PasswordResetToken::getUserId, user.getId())
                .eq(PasswordResetToken::getChannel, channel)
                .eq(PasswordResetToken::getUsed, 0)
                .set(PasswordResetToken::getUsed, 1)
                .set(PasswordResetToken::getUsedAt, LocalDateTime.now()));

        // 生成6位验证码
        String code = generateCode();

        // 保存 token
        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(user.getId());
        token.setChannel(channel);
        token.setTarget(req.getTarget());
        token.setCodeHash(passwordEncoder.encode(code));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        token.setUsed(0);
        token.setCreatedAt(LocalDateTime.now());
        token.setRequestIp(requestIp);
        tokenMapper.insert(token);

        // 开发环境打印验证码（答辩演示用）
        log.info("【找回密码验证码】account={}, channel={}, target={}, code={}", 
                req.getAccount(), channel, req.getTarget(), code);
    }

    /**
     * 确认重置密码
     */
    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmDTO req) {
        String channel = req.getChannel().toUpperCase();

        // 查找用户
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getAccount())
                .last("limit 1"));
        if (user == null) {
            throw new BusinessException("账号不存在");
        }

        // 查找学生档案
        StudentProfile profile = studentProfileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getUserId, user.getId())
                .last("limit 1"));
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 校验 target 匹配
        String storedTarget = "PHONE".equals(channel) ? profile.getPhone() : profile.getEmail();
        if (isEmpty(storedTarget) || !storedTarget.equals(req.getTarget())) {
            throw new BusinessException("与注册时填写手机号或者邮箱不一致");
        }

        // 查找有效 token
        PasswordResetToken token = tokenMapper.selectOne(new LambdaQueryWrapper<PasswordResetToken>()
                .eq(PasswordResetToken::getUserId, user.getId())
                .eq(PasswordResetToken::getChannel, channel)
                .eq(PasswordResetToken::getTarget, req.getTarget())
                .eq(PasswordResetToken::getUsed, 0)
                .gt(PasswordResetToken::getExpiresAt, LocalDateTime.now())
                .orderByDesc(PasswordResetToken::getCreatedAt)
                .last("limit 1"));
        if (token == null) {
            throw new BusinessException("验证码无效或已过期");
        }

        // 校验验证码
        if (!passwordEncoder.matches(req.getCode(), token.getCodeHash())) {
            throw new BusinessException("验证码错误");
        }

        // 更新密码
        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);

        // 标记 token 已使用
        token.setUsed(1);
        token.setUsedAt(LocalDateTime.now());
        tokenMapper.updateById(token);

        log.info("密码重置成功: account={}", req.getAccount());
    }

    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
