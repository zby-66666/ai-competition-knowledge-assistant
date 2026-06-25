package com.assf.competition.service;

import com.assf.competition.common.PageResult;
import com.assf.competition.common.enums.RoleEnum;
import com.assf.competition.domain.dto.StudentDTO;
import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.domain.vo.StudentProfileVO;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.StudentProfileMapper;
import com.assf.competition.mapper.SysUserMapper;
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
public class StudentService {

    private final SysUserMapper sysUserMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final PasswordEncoder passwordEncoder;
    private final DataMaskingService dataMaskingService;
    private final AcademicService academicService;

    /**
     * 获取当前登录学生的档案（学生自己调用）
     * 如果档案不存在，自动创建一条空记录
     */
    public StudentProfileVO getMyProfile(Long userId) {
        StudentProfile profile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, userId));

        // 如果档案不存在，自动创建
        if (profile == null) {
            profile = new StudentProfile();
            profile.setUserId(userId);
            // 从用户表获取用户名作为默认学号
            SysUser user = sysUserMapper.selectById(userId);
            if (user != null) {
                profile.setStudentNo(user.getUsername());
            }
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            studentProfileMapper.insert(profile);
        }

        // 转换为VO（不脱敏，因为是查看自己的信息）
        StudentProfileVO vo = new StudentProfileVO();
        vo.setId(profile.getId());
        vo.setUserId(profile.getUserId());
        vo.setStudentNo(profile.getStudentNo());
        vo.setName(profile.getName());
        vo.setCollege(profile.getCollege());
        vo.setMajor(profile.getMajor());
        vo.setEnrollmentYear(profile.getEnrollmentYear());
        vo.setPhone(profile.getPhone());
        vo.setEmail(profile.getEmail());
        return vo;
    }

    /**
     * 更新当前登录学生的档案（学生自己调用）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateMyProfile(Long userId, com.assf.competition.domain.dto.StudentProfileDTO dto) {
        StudentProfile profile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, userId));

        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        academicService.validateStudentCollegeMajor(dto.getCollege(), dto.getMajor());

        // 检查学号是否被其他人使用
        if (!profile.getStudentNo().equals(dto.getStudentNo())) {
            Long count = studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getStudentNo, dto.getStudentNo())
                    .ne(StudentProfile::getUserId, userId));
            if (count > 0) {
                throw new BusinessException("学号已被其他用户使用");
            }
        }

        // 检查邮箱是否被其他人使用（如果填写了邮箱）
        if (StringUtils.hasText(dto.getEmail())) {
            Long count = studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getEmail, dto.getEmail())
                    .ne(StudentProfile::getUserId, userId));
            if (count > 0) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
        }

        // 更新档案（空字符串转null，避免唯一索引冲突）
        profile.setStudentNo(dto.getStudentNo());
        profile.setName(dto.getName());
        profile.setCollege(StringUtils.hasText(dto.getCollege()) ? dto.getCollege() : null);
        profile.setMajor(StringUtils.hasText(dto.getMajor()) ? dto.getMajor() : null);
        profile.setEnrollmentYear(dto.getEnrollmentYear());
        profile.setPhone(StringUtils.hasText(dto.getPhone()) ? dto.getPhone() : null);
        profile.setEmail(StringUtils.hasText(dto.getEmail()) ? dto.getEmail() : null);
        profile.setUpdatedAt(LocalDateTime.now());
        studentProfileMapper.updateById(profile);
    }

    public PageResult<StudentProfileVO> getStudentPage(int current, int size,
            String college, String studentNo, String name) {
        Page<StudentProfileVO> page = new Page<>(current, size);
        var result = studentProfileMapper.selectStudentPage(page, college, studentNo, name);
        result.getRecords().forEach(dataMaskingService::maskStudentProfile);
        return PageResult.of(result);
    }

    public StudentProfileVO getStudentByUserId(Long userId) {
        return dataMaskingService.maskStudentProfile(
                studentProfileMapper.selectStudentByUserId(userId));
    }

    public StudentProfileVO getStudentByStudentNo(String studentNo) {
        if (!StringUtils.hasText(studentNo)) {
            throw new BusinessException("学号不能为空");
        }
        StudentProfileVO student = studentProfileMapper.selectStudentByStudentNo(studentNo.trim());
        if (student == null) {
            throw new BusinessException("该学生未注册，不能添加为团队成员");
        }
        return student;
    }

    @Transactional(rollbackFor = Exception.class)
    public void createStudent(StudentDTO dto) {
        // 检查用户名是否存在
        if (sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查学号是否存在
        if (studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                .eq(StudentProfile::getStudentNo, dto.getStudentNo())) > 0) {
            throw new BusinessException("学号已存在");
        }

        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        academicService.validateStudentCollegeMajor(dto.getCollege(), dto.getMajor());

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole(RoleEnum.STUDENT.getCode());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);

        // 创建学生档案
        StudentProfile profile = new StudentProfile();
        profile.setUserId(user.getId());
        profile.setStudentNo(dto.getStudentNo());
        profile.setName(dto.getName());
        profile.setCollege(dto.getCollege());
        profile.setMajor(dto.getMajor());
        profile.setEnrollmentYear(dto.getEnrollmentYear());
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        studentProfileMapper.insert(profile);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStudent(Long userId, StudentDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        StudentProfile profile = studentProfileMapper.selectOne(
                new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, userId));
        if (profile == null) {
            throw new BusinessException("学生档案不存在");
        }

        // 检查学号是否被其他人使用
        if (!profile.getStudentNo().equals(dto.getStudentNo())) {
            if (studentProfileMapper.selectCount(new LambdaQueryWrapper<StudentProfile>()
                    .eq(StudentProfile::getStudentNo, dto.getStudentNo())) > 0) {
                throw new BusinessException("学号已存在");
            }
        }

        academicService.validateStudentCollegeMajor(dto.getCollege(), dto.getMajor());

        // 更新密码（如果提供）
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);

        // 更新学生档案
        profile.setStudentNo(dto.getStudentNo());
        profile.setName(dto.getName());
        profile.setCollege(dto.getCollege());
        profile.setMajor(dto.getMajor());
        profile.setEnrollmentYear(dto.getEnrollmentYear());
        profile.setUpdatedAt(LocalDateTime.now());
        studentProfileMapper.updateById(profile);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(Long userId) {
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
