package com.ymkj.property.utils;

/**
 * @author zhengyue
 * @data 2019-08-13 11:23
 */
public class SexUtils {

    /**
     * 根据sexInteger 获取性别显示
     * @param sexInteger
     * @return
     */
    public static String getSex(Integer sexInteger) {
        if (sexInteger == null) {
            return null;
        } else if (sexInteger == 0) {
            return "男";
        } else if (sexInteger == 1) {
            return "女";
        } else {
            return "未知";
        }
    }

}
