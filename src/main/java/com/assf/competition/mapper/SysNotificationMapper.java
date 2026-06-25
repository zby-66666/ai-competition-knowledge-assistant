package com.assf.competition.mapper;

import com.assf.competition.domain.entity.SysNotification;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysNotificationMapper extends BaseMapper<SysNotification> {
    
    @Select("SELECT COUNT(*) FROM sys_notification WHERE user_id = #{userId} AND read_flag = 0")
    int countUnread(@Param("userId") Long userId);
}
