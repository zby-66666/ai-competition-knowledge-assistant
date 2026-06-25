package com.assf.competition.util;

import org.springframework.util.StringUtils;

public class MaskingUtils {
    
    /**
     * 脱敏处理：保留前后各4位，中间用*替代
     */
    public static String mask(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        int length = value.length();
        if (length <= 8) {
            return value.substring(0, Math.min(2, length)) + "****" + 
                   (length > 2 ? value.substring(Math.max(length - 2, 2)) : "");
        }
        return value.substring(0, 4) + "****" + value.substring(length - 4);
    }
    
    /**
     * 身份证号脱敏
     */
    public static String maskIdCard(String idCard) {
        return mask(idCard);
    }
    
    /**
     * 银行卡号脱敏
     */
    public static String maskBankCard(String bankCard) {
        return mask(bankCard);
    }
}
