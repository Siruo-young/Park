package com.ymft.face_server.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-03-22 13:17
 */
public class DateUtils {

    /**
     * 将日期格式化为常用格式
     * @param date
     * @return
     */
    public static String dateFormatCommonly(Date date) {
        return dateFormat(date, "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 将字符串变为时间
     * @param dateString
     * @return
     */
    public static Date stringToDate(String dateString, String pattern) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        try {
            return dateFormat.parse(dateString);
        } catch (ParseException e) {
            return new Date(0);
        }
    }

    /**
     * 将字符串变为时间
     * @param dateString
     * @return
     */
    public static Date stringToDate(String dateString) {
        return stringToDate(dateString, "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 格式化时间
     * @param date
     * @param format
     * @return
     */
    public static String dateFormat(Date date, String format) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(date);
    }


    /*
     * 将时间戳转换为时间
     */
    public static Date stampToDate(Double ts){
        long lt = (long) (ts * 1000);
        return new Date(lt);
    }

}
