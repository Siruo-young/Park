package com.ymkj.property.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author banban
 * @data 2019-08-30 10:18
 */
@Slf4j
public class QRcodeUtils {

    /**
     * @param userType  用户类型，普通用户为u,管理用户为a
     * @param startTime 开始时间，日期类型
     * @param validTime 有效时间，单位为分钟，整数类型
     * @param userId    用户ID,整数类型
     * @param lifts     梯控权限，没有梯控则传空数组
     */
    public static String generateAccessCode(String userType, Date startTime, Integer validTime,
                                            Integer userId, String lifts) {

        //ZmMsZCw1ZCw2Ziw1OCw0LDFlLDAsMCwwLGEsMCwwLDAsMCxmYSw5ZA==
        //lifts转json
        JSONObject json = JSONObject.parseObject(lifts);
//        int timestamp = (int) (startTime.getTime() / 1000);//对开始时间进行去毫秒
        int timestamp = 1567578116;
        String[] timestamp_bytes = intToBytes2(timestamp);//对开始时间进行16进制处理
        String valid_time = Integer.toHexString(validTime);//对有效时间16进制处理
        String[] code = intToBytes2(userId);//用户编码
        String direct_arrival = "0";//默认不直达
        String all_lift = "0";
        String[] liftAccesses = null;
        if (all_lift.equals("1") && userType.equals("a")) {

        } else {
            if (json != null && StringUtils.isNotEmpty(json.get("floors").toString())) {
                JSONArray floors = json.getJSONArray("floors");
                //便利json的属性
                if (userType != "a") {
                    liftAccesses = new String[8];
                    for (int i = 0; i < 8; i++) {
                        liftAccesses[i] = "0";
                    }
                } else {
                    liftAccesses = new String[3];
                    for (int i = 0; i < 3; i++) {
                        liftAccesses[i] = "0";
                    }
                }
            }
        }

        String[] cmds = new String[12];
        if (userType.equals("a")) {
            cmds[0] = "fc";
        } else {
            cmds[0] = "fa";
        }
        cmds[1] = "0";
        cmds[2] = timestamp_bytes[0];
        cmds[3] = timestamp_bytes[1];
        cmds[4] = timestamp_bytes[2];
        cmds[5] = timestamp_bytes[3];
        cmds[6] = valid_time;
        cmds[7] = code[0];
        cmds[8] = code[1];
        cmds[9] = code[2];
        cmds[10] = code[3];
        if (userType.equals("a")) {
            cmds[11] = all_lift;
        } else {
            cmds[11] = direct_arrival;
        }
        String[] strings = QRcodeUtils.addArray(cmds, liftAccesses);
        int len = strings.length - 2;
        strings[1] = Integer.toHexString(len);
        String[] security = new String[4];
        security[0] = "1";
        security[1] = "2";
        security[2] = "3";
        security[3] = "4";
        String[] cmdsWithSecret = QRcodeUtils.addArray(strings, security);
        String[] intBytes = new String[cmdsWithSecret.length];
        for (int i = 0; i < cmdsWithSecret.length; i++) {
            intBytes[i] = String.valueOf(Integer.parseInt(cmdsWithSecret[i], 16));
        }
        String vertify = getCrc(intBytes);
        String s = String.valueOf(Integer.parseInt(vertify, 16) & 0xffff);

        String[] vertifyBytes = new String[2];
        vertifyBytes[0] = Integer.toHexString((Integer.parseInt(s) >> 8) & 0xFF);
        vertifyBytes[1] = Integer.toHexString(Integer.parseInt(s) & 0xFF);
        //合并两个字符串
        String[] strings1 = addArray(strings, vertifyBytes);
        StringBuilder stringBuilder = new StringBuilder();
        for (String s1 : strings1) {
            stringBuilder.append(s1);
            stringBuilder.append(",");
        }
        String result = stringBuilder.substring(0, stringBuilder.length() - 1);

        String encodeData = null;
        try {
            encodeData = URLEncoder.encode(result, "UTF-8")
                    .replaceAll("\\+", "%20")
                    .replaceAll("\\!", "%21")
                    .replaceAll("\\'", "%27")
                    .replaceAll("\\(", "%28")
                    .replaceAll("\\)", "%29")
                    .replaceAll("\\~", "%7E");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String unescape = unescape(encodeData);
        String keyStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";
        StringBuilder output = new StringBuilder();
        int chr1 = 0, chr2 = 0, chr3 = 0, enc1 = 0, enc2 = 0, enc3 = 0, enc4 = 0;
        for (int i = 0; i < unescape.length(); i++) {
            chr1 = (int) unescape.charAt(i++);
            if (i == 40) {
                chr2 = 0;
                chr3 = 0;
            }else {
                chr2 = (int) unescape.charAt(i++);
                chr3 = (int) unescape.charAt(i);
            }
            enc1 = chr1 >> 2;
            enc2 = ((chr1 & 3) << 4) | (chr2 >> 4);
            if (i == 40){
                enc3 = 64;
                enc4 = 64;
            }else {
                enc3 = ((chr2 & 15) << 2) | (chr3 >> 6);
                enc4 = chr3 & 63;
            }
            output.append(keyStr.charAt(enc1));
            output.append(keyStr.charAt(enc2));
            output.append(keyStr.charAt(enc3));
            output.append(keyStr.charAt(enc4));
        }
        log.info(output.toString());
        return output.toString();

    }

    public static void main(String[] args) {
        String lifts = "{\n" +
                "\t\t\t\t\t\"name\":\"G栋电梯\",\n" +
                "\t\t\t\t\t\"sn\":\"34507\",\n" +
                "\t\t\t\t\t\"online_state\":\"N\",\n" +
                "\t\t\t\t\t\"rid\":82,  \n" +
                "\t\t\t\t\t\"type\":\"Q\", \n" +
                "\t\t\t\t\t\"floors\":\"[{\\\"floor\\\":1,\\\"floor_alias\\\":0}]\"  \n" +
                "\t\t\t\t}";
        log.info(lifts);
        QRcodeUtils.generateAccessCode("a", new Date(), 30, 10, lifts);
    }


    public static String getUnicode(String source) {
        String returnUniCode = null;
        String uniCodeTemp = null;
        for (int i = 0; i < source.length(); i++) {
            uniCodeTemp = "\\u" + Integer.toHexString((int) source.charAt(i));//使用char类的charAt()的方法
            returnUniCode = returnUniCode == null ? uniCodeTemp : returnUniCode + uniCodeTemp;
        }
        System.out.print(source + " 's unicode = " + returnUniCode);
        return returnUniCode;//返回一个字符的unicode的编码值
    }

    /**
     * 加密
     *
     * @param src 加密字符串
     * @return
     */
    public static String unescape(String src) {
        StringBuffer tmp = new StringBuffer();
        tmp.ensureCapacity(src.length());
        int lastPos = 0, pos = 0;
        char ch;
        while (lastPos < src.length()) {
            pos = src.indexOf("%", lastPos);
            if (pos == lastPos) {
                if (src.charAt(pos + 1) == 'u') {
                    ch = (char) Integer.parseInt(src
                            .substring(pos + 2, pos + 6), 16);
                    tmp.append(ch);
                    lastPos = pos + 6;
                } else {
                    ch = (char) Integer.parseInt(src
                            .substring(pos + 1, pos + 3), 16);
                    tmp.append(ch);
                    lastPos = pos + 3;
                }
            } else {
                if (pos == -1) {
                    tmp.append(src.substring(lastPos));
                    lastPos = src.length();
                } else {
                    tmp.append(src.substring(lastPos, pos));
                    lastPos = pos;
                }
            }
        }
        return tmp.toString();
    }


    /**
     * 获取CRC字符串
     *
     * @param cecList
     * @return
     */
    public static String getCrc(String[] cecList) {
        String[] HEX_CHARS = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
        int crc = 0;
        for (int i = 0; i < cecList.length; i++) {
            int result = (crc ^ (Integer.parseInt(cecList[i]))) & 0xFF;
            crc = getArray(result) ^ (crc >>> 8);
        }
        crc = crc ^= 0;
        String hex = HEX_CHARS[(crc >> 12) & 0x0F] + HEX_CHARS[(crc >> 8) & 0x0F] +
                HEX_CHARS[(crc >> 4) & 0x0F] + HEX_CHARS[crc & 0x0F];
        return hex;
    }
    /**
     * 拼接两个字符数组
     *
     * @param a
     * @param b
     * @return
     */
    public static String[] addArray(String[] a, String[] b) {
        int length = a.length + b.length;
        String arr[] = new String[length];

        for (int j = 0; j < a.length; j++) {
            arr[j] = a[j];
        }
        for (int k = 0; k < b.length; k++) {
            arr[a.length + k] = b[k];
        }
        return arr;
    }

    public static Integer getArray(Integer coordinate) {
        String arr[] = {"0", "49345", "49537", "320", "49921", "960", "640", "49729", "50689", "1728", "1920", "51009", "1280", "50625", "50305", "1088", "52225", "3264", "3456", "52545", "3840", "53185", "52865", "3648"
                , "2560", "51905", "52097", "2880", "51457", "2496", "2176", "51265", "55297", "6336", "6528", "55617", "6912", "56257", "55937", "6720", "7680", "57025", "57217", "8000", "56577", "7616", "7296", "56385", "5120", "54465", "54657", "5440", "55041", "6080", "5760", "54849", "53761", "4800"
                , "4992", "54081", "4352", "53697", "53377", "4160", "61441", "12480", "12672", "61761", "13056", "62401", "62081", "12864", "13824", "63169", "63361", "14144", "62721", "13760", "13440", "62529", "15360", "64705", "64897", "15680", "65281", "16320", "16000", "65089", "64001", "15040", "15232", "64321", "14592", "63937"
                , "63617", "14400", "10240", "59585", "59777", "10560", "60161", "11200", "10880", "59969", "60929", "11968", "12160", "61249", "11520", "60865", "60545", "11328", "58369", "9408", "9600", "58689", "9984", "59329", "59009", "9792", "8704", "58049", "58241", "9024", "57601", "8640", "8320", "57409", "40961", "24768", "24960", "41281", "25344", "41921", "41601"
                , "25152", "26112", "42689", "42881", "26432", "42241", "26048", "25728", "42049", "27648", "44225", "44417", "27968", "44801", "28608", "28288", "44609", "43521", "27328", "27520", "43841", "26880", "43457", "43137", "26688", "30720", "47297", "47489", "31040", "47873", "31680", "31360", "47681", "48641", "32448", "32640", "48961", "32000", "48577", "48257", "31808"
                , "46081", "29888", "30080", "46401", "30464", "47041", "46721", "30272", "29184", "45761", "45953", "29504", "45313", "29120", "28800", "45121", "20480", "37057", "37249", "20800", "37633", "21440", "21120", "37441", "38401", "22208", "22400", "38721", "21760", "38337", "38017", "21568", "39937", "23744", "23936", "40257", "24320", "40897", "40577", "24128", "23040", "39617"
                , "39809", "23360", "39169", "22976", "22656", "38977", "34817", "18624", "18816", "35137", "19200", "35777", "35457", "19008", "19968", "36545", "36737", "20288", "36097", "19904", "19584", "35905", "17408", "33985", "34177", "17728", "34561", "18368", "18048", "34369", "33281", "17088", "17280", "33601", "16640", "33217", "32897", "16448"};

        return Integer.parseInt(arr[coordinate]);
    }

    /**
     * 高位在前低位在后 并转化为16进制
     *
     * @param value
     * @return
     */
    public static String[] intToBytes2(int value) {
        String arr[] = new String[4];
        arr[0] = Integer.toHexString((value >> 24) & 0xFF);
        arr[1] = Integer.toHexString((value >> 16) & 0xFF);
        arr[2] = Integer.toHexString((value >> 8) & 0xFF);
        arr[3] = Integer.toHexString(value & 0xFF);
        String.valueOf(value & 0xFF);
        return arr;
    }

    /**
     * 低位在前，高位在后， 并转化为16进制
     *
     * @param value
     * @return
     */
    public static String[] intToBytes(int value) {
        String arr[] = new String[4];
        arr[3] = Integer.toHexString((value >> 24) & 0xFF);
        arr[2] = Integer.toHexString((value >> 16) & 0xFF);
        arr[1] = Integer.toHexString((value >> 8) & 0xFF);
        arr[0] = Integer.toHexString(value & 0xFF);
        return arr;
    }

}
