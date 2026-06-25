package com.assf.competition.common.enums;

import lombok.Getter;

@Getter
public enum ReviewAction {
    APPROVE(1, "通过"),
    REJECT(2, "驳回");
    
    private final int code;
    private final String desc;
    
    ReviewAction(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
