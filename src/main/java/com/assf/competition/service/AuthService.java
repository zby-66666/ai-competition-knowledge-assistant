package com.assf.competition.service;

import com.assf.competition.domain.dto.LoginRequest;
import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.domain.entity.TeacherProfile;
import com.assf.competition.domain.vo.LoginVO;
import com.assf.competition.domain.vo.StudentProfileVO;
import com.assf.competition.domain.vo.TeacherProfileVO;
import com.assf.competition.domain.vo.UserInfoVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.StudentProfileMapper;
import com.assf.competition.mapper.SysUserMapper;
import com.assf.competition.mapper.TeacherProfileMapper;
import com.assf.competition.security.JwtTokenProvider;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Set<String> BCRYPT_PREFIX = Set.of("$2a$", "$2b$", "$2y$");

    private final SysUserMapper sysUserMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final TeacherProfileMapper teacherProfileMapper;

    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public LoginVO login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .last("limit 1"));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getEnabled() == null || !user.getEnabled()) {
            throw new BusinessException("账号已被禁用");
        }

        String encoded = user.getPasswordHash();
        if (encoded == null || encoded.isBlank()) {
            throw new BusinessException("账号密码未初始化，请联系管理员");
        }

        // 防呆：避免数据库存在 $10$... 这类非法 bcrypt 字符串
        if (!looksLikeBcrypt(encoded)) {
            throw new BusinessException("密码存储格式错误，请联系管理员重新初始化密码");
        }

        if (!passwordEncoder.matches(request.getPassword(), encoded)) {
            throw new BusinessException("用户名或密码错误");
        }

        user.setLastLoginAt(LocalDateTime.now());
        sysUserMapper.updateById(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginVO.builder()
                .token(token)
                .role(user.getRole())
                .userId(user.getId())
                .build();
    }

    public UserInfoVO getCurrentUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String role = SecurityUtils.getCurrentRole();

        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(userId);
        vo.setUsername(username);
        vo.setRole(role);

        if ("STUDENT".equals(role)) {
            StudentProfile sp = studentProfileMapper.selectOne(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getUserId, userId)
                    .last("limit 1"));
            if (sp != null) {
                StudentProfileVO spVo = new StudentProfileVO();
                BeanUtils.copyProperties(sp, spVo);
                vo.setStudentProfile(spVo);
            }
        } else if ("REVIEWER".equals(role) || "ADMIN".equals(role)) {
            TeacherProfile tp = teacherProfileMapper.selectOne(new LambdaQueryWrapper<TeacherProfile>()
                    .eq(TeacherProfile::getUserId, userId)
                    .last("limit 1"));
            if (tp != null) {
                TeacherProfileVO tpVo = new TeacherProfileVO();
                BeanUtils.copyProperties(tp, tpVo);
                vo.setTeacherProfile(tpVo);
            }
        }

        return vo;
    }

    private boolean looksLikeBcrypt(String encoded) {
        if (encoded.length() < 20) return false;
        for (String p : BCRYPT_PREFIX) {
            if (encoded.startsWith(p)) return true;
        }
        return false;
    }
}
