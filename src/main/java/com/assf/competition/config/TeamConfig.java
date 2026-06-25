package com.assf.competition.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 团队赛配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "team")
public class TeamConfig {
    
    /**
     * 团队最小人数（含队长）
     */
    private int minMembers = 2;
    
    /**
     * 团队最大人数（含队长）
     */
    private int maxMembers = 10;
}
