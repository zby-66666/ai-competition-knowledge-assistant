package com.assf.competition.service;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.enums.RoleEnum;
import com.assf.competition.domain.dto.TeacherDTO;
import com.assf.competition.domain.dto.TeacherProfileDTO;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.domain.entity.TeacherProfile;
import com.assf.competition.domain.vo.TeacherProfileVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.SysUserMapper;
import com.assf.competition.mapper.TeacherProfileMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TeacherService {
    
    private final SysUserMapper sysUserMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final PasswordEncoder passwordEncoder;
    private final AcademicService academicService;

    public TeacherProfileVO getMyProfile(Long userId) {
        TeacherProfile profile = teacherProfileMapper.selectOne(
                new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, userId));

        if (profile == null) {
            profile = new TeacherProfile();
            profile.setUserId(userId);
            SysUser user = sysUserMapper.selectById(userId);
            if (user != null) {
                profile.setTeacherNo(user.getUsername());
            }
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            teacherProfileMapper.insert(profile);
        }

        TeacherProfileVO vo = new TeacherProfileVO();
        vo.setId(profile.getId());
        vo.setUserId(profile.getUserId());
        SysUser user = sysUserMapper.selectById(userId);
        vo.setUsername(user != null ? user.getUsername() : null);
        vo.setTeacherNo(profile.getTeacherNo());
        vo.setName(profile.getName());
        vo.setCollege(profile.getCollege());
        vo.setTitle(profile.getTitle());
        vo.setMajor(profile.getMajor());
        vo.setEnabled(user != null ? user.getEnabled() : null);
        vo.setCreatedAt(profile.getCreatedAt());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMyProfile(Long userId, TeacherProfileDTO dto) {
        TeacherProfile profile = teacherProfileMapper.selectOne(
                new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, userId));
        if (profile == null) {
            throw new BusinessException("教师档案不存在");
        }

        academicService.validateTeacherCollegeMajor(dto.getCollege(), dto.getMajor());

        if (!dto.getTeacherNo().equals(profile.getTeacherNo())) {
            Long count = teacherProfileMapper.selectCount(new LambdaQueryWrapper<TeacherProfile>()
                    .eq(TeacherProfile::getTeacherNo, dto.getTeacherNo())
                    .ne(TeacherProfile::getUserId, userId));
            if (count > 0) {
                throw new BusinessException("工号已被其他用户使用");
            }
        }

        profile.setTeacherNo(dto.getTeacherNo());
        profile.setName(dto.getName());
        profile.setCollege(dto.getCollege());
        profile.setTitle(StringUtils.hasText(dto.getTitle()) ? dto.getTitle() : null);
        profile.setMajor(dto.getMajor());
        profile.setUpdatedAt(LocalDateTime.now());
        teacherProfileMapper.updateById(profile);
    }
    
    public PageResult<TeacherProfileVO> getTeacherPage(int current, int size,
                                                        String college, String teacherNo, String name) {
        Page<TeacherProfileVO> page = new Page<>(current, size);
        var result = teacherProfileMapper.selectTeacherPage(page, college, teacherNo, name);
        return PageResult.of(result);
    }
    
    public TeacherProfileVO getTeacherByUserId(Long userId) {
        return teacherProfileMapper.selectTeacherByUserId(userId);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void createTeacher(TeacherDTO dto) {
        // 检查用户名是否存在
        if (sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查工号是否存在
        if (teacherProfileMapper.selectCount(new LambdaQueryWrapper<TeacherProfile>()
                .eq(TeacherProfile::getTeacherNo, dto.getTeacherNo())) > 0) {
            throw new BusinessException("工号已存在");
        }
        
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        academicService.validateTeacherCollegeMajor(dto.getCollege(), dto.getMajor());
        
        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole(RoleEnum.REVIEWER.getCode());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);
        
        // 创建教师档案
        TeacherProfile profile = new TeacherProfile();
        profile.setUserId(user.getId());
        profile.setTeacherNo(dto.getTeacherNo());
        profile.setName(dto.getName());
        profile.setCollege(dto.getCollege());
        profile.setTitle(dto.getTitle());
        profile.setMajor(dto.getMajor());
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        teacherProfileMapper.insert(profile);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateTeacher(Long userId, TeacherDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        TeacherProfile profile = teacherProfileMapper.selectOne(
                new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, userId));
        if (profile == null) {
            throw new BusinessException("教师档案不存在");
        }
        
        // 检查工号是否被其他人使用
        if (!profile.getTeacherNo().equals(dto.getTeacherNo())) {
            if (teacherProfileMapper.selectCount(new LambdaQueryWrapper<TeacherProfile>()
                    .eq(TeacherProfile::getTeacherNo, dto.getTeacherNo())) > 0) {
                throw new BusinessException("工号已存在");
            }
        }

        academicService.validateTeacherCollegeMajor(dto.getCollege(), dto.getMajor());

        // 更新密码（如果提供）
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);
        
        // 更新教师档案
        profile.setTeacherNo(dto.getTeacherNo());
        profile.setName(dto.getName());
        profile.setCollege(dto.getCollege());
        profile.setTitle(dto.getTitle());
        profile.setMajor(dto.getMajor());
        profile.setUpdatedAt(LocalDateTime.now());
        teacherProfileMapper.updateById(profile);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void deleteTeacher(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 禁用账号而非删除
        user.setEnabled(false);
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);
    }
}
