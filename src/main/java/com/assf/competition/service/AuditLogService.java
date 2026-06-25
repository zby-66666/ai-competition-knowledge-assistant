package com.assf.competition.service;

import com.assf.competition.domain.entity.SysAuditLog;
import com.assf.competition.domain.entity.SysUser;
import com.assf.competition.domain.entity.StudentProfile;
import com.assf.competition.domain.entity.TeacherProfile;
import com.assf.competition.domain.vo.AuditLogVO;
import com.assf.competition.mapper.SysAuditLogMapper;
import com.assf.competition.mapper.SysUserMapper;
import com.assf.competition.mapper.StudentProfileMapper;
import com.assf.competition.mapper.TeacherProfileMapper;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final SysAuditLogMapper auditLogMapper;
    private final SysUserMapper sysUserMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final TeacherProfileMapper teacherProfileMapper;
    private final ObjectMapper objectMapper;

    /**
     * 记录审计日志
     */
    public void log(String module, String action, String targetType, Long targetId, Object detail) {
        try {
            SysAuditLog auditLog = new SysAuditLog();
            
            // 获取当前用户信息
            try {
                auditLog.setActorId(SecurityUtils.getCurrentUserId());
                auditLog.setActorRole(SecurityUtils.getCurrentRole());
            } catch (Exception e) {
                // 未登录情况
            }
            
            auditLog.setModule(module);
            auditLog.setAction(action);
            auditLog.setTargetType(targetType);
            auditLog.setTargetId(targetId);
            
            // 详情转JSON
            if (detail != null) {
                auditLog.setDetail(objectMapper.writeValueAsString(detail));
            }
            
            // 获取IP和UA
            try {
                ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attrs != null) {
                    HttpServletRequest request = attrs.getRequest();
                    auditLog.setIp(getClientIp(request));
                    String ua = request.getHeader("User-Agent");
                    if (ua != null && ua.length() > 255) {
                        ua = ua.substring(0, 255);
                    }
                    auditLog.setUa(ua);
                }
            } catch (Exception e) {
                // 忽略
            }
            
            auditLog.setCreatedAt(LocalDateTime.now());
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("记录审计日志失败", e);
        }
    }

    /**
     * 查询审计日志（带操作者姓名）
     */
    public Page<AuditLogVO> getAuditLogsWithName(int page, int size, String module, String action, 
                                                  Long actorId, LocalDate dateFrom, LocalDate dateTo) {
        Page<SysAuditLog> p = new Page<>(page, size);
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        
        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysAuditLog::getModule, module);
        }
        if (action != null && !action.isEmpty()) {
            wrapper.eq(SysAuditLog::getAction, action);
        }
        if (actorId != null) {
            wrapper.eq(SysAuditLog::getActorId, actorId);
        }
        if (dateFrom != null) {
            wrapper.ge(SysAuditLog::getCreatedAt, dateFrom.atStartOfDay());
        }
        if (dateTo != null) {
            wrapper.le(SysAuditLog::getCreatedAt, dateTo.atTime(LocalTime.MAX));
        }
        
        wrapper.orderByDesc(SysAuditLog::getCreatedAt);
        Page<SysAuditLog> result = auditLogMapper.selectPage(p, wrapper);
        
        // 收集所有用户ID
        Set<Long> userIds = result.getRecords().stream()
                .map(SysAuditLog::getActorId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        
        // 批量查询用户名称
        Map<Long, String> userNameMap = getUserNameMap(userIds);
        
        // 转换为VO
        Page<AuditLogVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<AuditLogVO> voList = result.getRecords().stream().map(log -> {
            AuditLogVO vo = new AuditLogVO();
            BeanUtils.copyProperties(log, vo);
            // 设置操作者姓名
            if (log.getActorId() != null) {
                vo.setActorName(userNameMap.getOrDefault(log.getActorId(), "用户" + log.getActorId()));
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    /**
     * 查询审计日志（原方法保留兼容）
     */
    public Page<SysAuditLog> getAuditLogs(int page, int size, String module, String action, 
                                          Long actorId, LocalDate dateFrom, LocalDate dateTo) {
        Page<SysAuditLog> p = new Page<>(page, size);
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        
        if (module != null && !module.isEmpty()) {
            wrapper.eq(SysAuditLog::getModule, module);
        }
        if (action != null && !action.isEmpty()) {
            wrapper.eq(SysAuditLog::getAction, action);
        }
        if (actorId != null) {
            wrapper.eq(SysAuditLog::getActorId, actorId);
        }
        if (dateFrom != null) {
            wrapper.ge(SysAuditLog::getCreatedAt, dateFrom.atStartOfDay());
        }
        if (dateTo != null) {
            wrapper.le(SysAuditLog::getCreatedAt, dateTo.atTime(LocalTime.MAX));
        }
        
        wrapper.orderByDesc(SysAuditLog::getCreatedAt);
        return auditLogMapper.selectPage(p, wrapper);
    }

    /**
     * 批量获取用户姓名
     */
    private Map<Long, String> getUserNameMap(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        
        // 查询用户基本信息
        List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
        Map<Long, SysUser> userMap = users.stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
        
        // 查询学生档案
        List<StudentProfile> students = studentProfileMapper.selectList(
                new LambdaQueryWrapper<StudentProfile>().in(StudentProfile::getUserId, userIds));
        Map<Long, String> studentNameMap = students.stream()
                .collect(Collectors.toMap(StudentProfile::getUserId, StudentProfile::getName));
        
        // 查询教师档案
        List<TeacherProfile> teachers = teacherProfileMapper.selectList(
                new LambdaQueryWrapper<TeacherProfile>().in(TeacherProfile::getUserId, userIds));
        Map<Long, String> teacherNameMap = teachers.stream()
                .collect(Collectors.toMap(TeacherProfile::getUserId, TeacherProfile::getName));
        
        // 合并结果：优先使用档案中的姓名，否则使用用户名
        return userIds.stream().collect(Collectors.toMap(
                id -> id,
                id -> {
                    if (studentNameMap.containsKey(id)) {
                        return studentNameMap.get(id);
                    }
                    if (teacherNameMap.containsKey(id)) {
                        return teacherNameMap.get(id);
                    }
                    SysUser user = userMap.get(id);
                    return user != null ? user.getUsername() : "用户" + id;
                }
        ));
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
