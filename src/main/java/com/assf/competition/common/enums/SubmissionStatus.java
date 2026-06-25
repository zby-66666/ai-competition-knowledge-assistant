package com.assf.competition.common.enums;

import lombok.Getter;

@Getter
public enum SubmissionStatus {
    DRAFT(0, "草稿"),
    SUBMITTED(1, "已提交"),
    APPROVED(2, "已通过"),
    REJECTED(3, "已驳回");
    
    private final int code;
    private final String desc;
    
    SubmissionStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static SubmissionStatus fromCode(int code) {
        for (SubmissionStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
