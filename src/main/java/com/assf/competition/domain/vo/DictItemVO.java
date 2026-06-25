package com.assf.competition.domain.vo;

import lombok.Data;

@Data
public class DictItemVO {
    private Long id;
    private String typeCode;
    private String itemCode;
    private String itemName;
    private Integer sort;
    private Boolean enabled;
}
