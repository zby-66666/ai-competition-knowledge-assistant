package com.assf.competition.common.enums;

import lombok.Getter;

@Getter
public enum FormType {
    INDIVIDUAL(1, "个人"),
    TEAM(2, "团队");
    
    private final int code;
    private final String desc;
    
    FormType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
