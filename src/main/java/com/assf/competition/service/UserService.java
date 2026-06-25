package com.assf.competition.service;

import com.assf.competition.domain.dto.CreateUserDTO;
import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.domain.entity.TeacherProfile;
import com.assf.competition.domain.vo.UserVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.AwardSubmissionMapper;
import com.assf.competition.mapper.CompetitionYearMapper;
import com.assf.competition.mapper.StudentProfileMapper;
import com.assf.competition.mapper.SysUserMapper;
import com.assf.competition.mapper.TeacherProfileMapper;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final CompetitionYearMapper competitionYearMapper;
    private final AwardSubmissionMapper awardSubmissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final AcademicService academicService;

    public Page<UserVO> getUserPage(int page, int size, String role, Boolean enabled, String keyword) {
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        if (role != null && !role.isEmpty()) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (enabled != null) {
            wrapper.eq(SysUser::getEnabled, enabled);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysUser::getUsername, keyword);
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);
        
        Page<SysUser> result = userMapper.selectPage(p, wrapper);
        
        // 转换为 VO
        Page<UserVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    /**
     * 获取审核教师列表（用于下拉选择）
     */
    public List<Map<String, Object>> getReviewerList() {
        // 查询所有启用的 REVIEWER 角色用户
        List<SysUser> reviewers = userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "REVIEWER")
                .eq(SysUser::getEnabled, true)
                .orderByAsc(SysUser::getId));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : reviewers) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getId());
            item.put("username", user.getUsername());
            
            // 尝试获取教师档案中的姓名
            TeacherProfile profile = teacherProfileMapper.selectOne(
                    new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, user.getId()));
            item.put("name", profile != null ? profile.getName() : user.getUsername());
            
            result.add(item);
        }
        return result;
    }

    @Transactional
    public void createUser(CreateUserDTO dto) {
        // 校验角色
        if (!"ADMIN".equals(dto.getRole()) && !"REVIEWER".equals(dto.getRole())) {
            throw new BusinessException("角色只能是 ADMIN 或 REVIEWER");
        }
        
        // 校验用户名唯一
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setRole(dto.getRole());
        user.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        
        // 密码默认 123456
        String password = dto.getPassword() != null && !dto.getPassword().isEmpty() 
                ? dto.getPassword() : "123456";
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setCreatedAt(LocalDateTime.now());
        
        userMapper.insert(user);
        
        // 如果是 REVIEWER 角色，同时创建教师档案
        if ("REVIEWER".equals(dto.getRole())) {
            academicService.validateTeacherCollegeMajor(dto.getCollege(), dto.getMajor());
            // 校验工号唯一（如果提供了工号）
            String teacherNo = dto.getTeacherNo();
            if (teacherNo != null && !teacherNo.isEmpty()) {
                Long teacherNoCount = teacherProfileMapper.selectCount(
                        new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getTeacherNo, teacherNo));
                if (teacherNoCount > 0) {
                    throw new BusinessException("工号已存在");
                }
            } else {
                // 如果没有提供工号，使用用户名作为工号
                teacherNo = dto.getUsername();
            }
            
            TeacherProfile profile = new TeacherProfile();
            profile.setUserId(user.getId());
            profile.setTeacherNo(teacherNo);
            profile.setName(dto.getName() != null ? dto.getName() : dto.getUsername());
            profile.setCollege(dto.getCollege());
            profile.setTitle(dto.getTitle());
            profile.setMajor(dto.getMajor());
            profile.setCreatedAt(LocalDateTime.now());
            teacherProfileMapper.insert(profile);
        }
        
        // 记录审计日志
        auditLogService.log("USER", "CREATE", "SysUser", user.getId(), null);
    }

    @Transactional
    public void enableUser(Long id, boolean enabled) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 禁止禁用自己
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (id.equals(currentUserId) && !enabled) {
            throw new BusinessException("不能禁用当前登录用户");
        }
        
        user.setEnabled(enabled);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        // 记录审计日志
        auditLogService.log("USER", enabled ? "ENABLE" : "DISABLE", "SysUser", id, null);
    }

    @Transactional
    public String resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 禁止重置自己的密码
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (id.equals(currentUserId)) {
            throw new BusinessException("不能重置当前登录用户的密码");
        }
        
        // 重置为 123456
        String newPassword = "123456";
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        // 记录审计日志
        auditLogService.log("USER", "RESET_PASSWORD", "SysUser", id, null);
        
        return newPassword;
    }

    /**
     * 删除用户
     * 校验：
     * 1. 不能删除自己
     * 2. REVIEWER 如果被分配了年度竞赛，不能删除
     * 3. STUDENT 如果有申报记录，不能删除
     */
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 禁止删除自己
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (id.equals(currentUserId)) {
            throw new BusinessException("不能删除当前登录用户");
        }
        
        String role = user.getRole();
        
        // REVIEWER: 检查是否被分配了年度竞赛
        if ("REVIEWER".equals(role)) {
            Long assignedCount = competitionYearMapper.selectCount(
                    new LambdaQueryWrapper<com.assf.competition.domain.entity.CompetitionYear>()
                            .eq(com.assf.competition.domain.entity.CompetitionYear::getReviewTeacherUserId, id));
            if (assignedCount > 0) {
                throw new BusinessException("该教师已被分配审核任务，请先取消分配后再删除");
            }
            
            // 删除教师档案
            teacherProfileMapper.delete(
                    new LambdaQueryWrapper<TeacherProfile>().eq(TeacherProfile::getUserId, id));
        }
        
        // STUDENT: 检查是否有申报记录
        if ("STUDENT".equals(role)) {
            Long submissionCount = awardSubmissionMapper.selectCount(
                    new LambdaQueryWrapper<com.assf.competition.domain.entity.AwardSubmission>()
                            .eq(com.assf.competition.domain.entity.AwardSubmission::getLeaderStudentUserId, id));
            if (submissionCount > 0) {
                throw new BusinessException("该学生已有申报记录，无法删除");
            }
            
            // 删除学生档案
            studentProfileMapper.delete(
                    new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, id));
        }
        
        // 删除用户
        userMapper.deleteById(id);
        
        // 记录审计日志
        auditLogService.log("USER", "DELETE", "SysUser", id, null);
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
