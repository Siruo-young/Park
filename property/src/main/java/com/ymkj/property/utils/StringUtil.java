package com.ymkj.property.utils;

import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-06 9:34
 */
public class StringUtil {

    /**
     * list转string
     * @param mList
     * @return
     */
    public static String listToString(List<String> mList) {
        String convertedListStr = "";
        if (null != mList && mList.size() > 0) {
            String[] mListArray = mList.toArray(new String[mList.size()]);
            for (int i = 0; i < mListArray.length; i++) {
                if (i < mListArray.length - 1) {
                    convertedListStr += mListArray[i] + ",";
                } else {
                    convertedListStr += mListArray[i];
                }
            }
            return convertedListStr;
        } else return "List is null!!!";
    }

    /**
     * 将http转换为https
     * @param url
     * @return
     */
    public static String httpToHttps(String url) {
        if (!url.contains("https")) {
            return url.replace("http", "https");
        } else {
            return url;
        }
    }

    /**
     * 将数组转换为字符串
     * @param array
     * @param split
     * @return
     */
    public static String arrayToString(String[] array, String split) {
        if (array == null || array.length <= 0) return "";
        StringBuffer stringBuffer = new StringBuffer();
        for (String s : array) {
            stringBuffer.append(s);
            stringBuffer.append(split);
        }
        return stringBuffer.substring(0, stringBuffer.length() - 1);
    }

    /**
     * 获取一定长度的随机字符串
     *
     * @param length 指定字符串长度
     * @return 一定长度的字符串
     */
    public static String getRandomStringByLength(int length) {
        return getRandomStringByLength(length, false);
    }

    /**
     * 获取一定长度的字符串或者数字
     * @param length
     * @param flag
     * @return
     */
    public static String getRandomStringByLength(int length, boolean flag) {
        String base = "abcdefghijklmnopqrstuvwxyz0123456789";
        if (flag) {
            base = "0123456789";
        }

        java.util.Random random = new java.util.Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < length; i++) {
            int number = random.nextInt(base.length());
            sb.append(base.charAt(number));
        }
        return sb.toString();
    }

    /**
     * 将集合转换为拼接
     * @param list
     * @param split
     * @return
     * @throws MyException
     */
    public static String listToString(List<String> list, String split) throws MyException {
        if (list == null) return "";
        StringBuffer stringBuffer = new StringBuffer();
        for (String s : list) {
            stringBuffer.append(s);
            stringBuffer.append(split);
        }
        return stringBuffer.substring(0, stringBuffer.length() - 1);
    }

    /**
     * 将字符串转换为Integer List
     * @param s
     * @param split
     * @return
     * @throws MyException
     */
    public static List<Integer> stringsToList(String s, String split) throws MyException {
        String[] datas = s.split(split);
        List<Integer> list = new ArrayList<>(datas.length);
        for (int i = 0; i < datas.length; i++) {
            int id = 0;
            try {
                id = Integer.parseInt(datas[i]);
            } catch (Exception e) {
                throw new MyException(ResponseCode.BAD_REQUEST);
            }

            list.add(id);
        }
        return list;
    }


    /**
     * 将字符串转化为list（String）
     * @param s
     * @param split
     * @return
     * @throws MyException
     */
    public static List<String> stringsList(String s, String split) {
        String[] datas = s.split(split);
        List<String> list = new ArrayList<>(datas.length);
        for (int i = 0; i < datas.length; i++) {
            list.add(datas[i]);
        }
        return list;
    }

}
