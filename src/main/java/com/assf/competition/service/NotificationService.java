package com.assf.competition.service;

import com.assf.competition.domain.entity.SysNotification;
import com.assf.competition.exception.BusinessException;
import com.assf.competition.mapper.SysNotificationMapper;
import com.assf.competition.security.SecurityUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SysNotificationMapper notificationMapper;

    /**
     * 发送通知
     */
    public void send(Long userId, String title, String content, String bizType, Long bizId) {
        SysNotification notification = new SysNotification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizType(bizType);
        notification.setBizId(bizId);
        notification.setReadFlag(0);
        notification.setCreatedAt(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    /**
     * 获取当前用户的通知列表
     */
    public Page<SysNotification> getMyNotifications(int page, int size, Integer readFlag) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<SysNotification> p = new Page<>(page, size);
        LambdaQueryWrapper<SysNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysNotification::getUserId, userId);
        if (readFlag != null) {
            wrapper.eq(SysNotification::getReadFlag, readFlag);
        }
        wrapper.orderByDesc(SysNotification::getCreatedAt);
        return notificationMapper.selectPage(p, wrapper);
    }

    /**
     * 获取未读数量
     */
    public int getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        return notificationMapper.countUnread(userId);
    }

    /**
     * 标记单条已读
     */
    @Transactional
    public void markAsRead(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysNotification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        if (notification.getReadFlag() == 0) {
            notification.setReadFlag(1);
            notification.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
    }

    /**
     * 全部标记已读
     */
    @Transactional
    public void markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId();
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getReadFlag, 0)
                .set(SysNotification::getReadFlag, 1)
                .set(SysNotification::getReadAt, LocalDateTime.now()));
    }
}
