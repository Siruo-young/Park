package com.ymkj.property.utils;

import lombok.extern.slf4j.Slf4j;
import sun.misc.BASE64Encoder;

import java.security.MessageDigest;

/**
 * Author：coderXp
 * Description：
 * Date：Create in 2018/12/27 14:31
 * Modified By：
 * Reason：
 */
@Slf4j
public class MD5Util {
    /**
     * @param pwd     需要加密的字符串
     * @param isUpper 字母大小写(false为默认小写，true为大写)
     * @param bit     加密的类型（16,32,64）
     * @return
     */
    public static String getMD5(String pwd, boolean isUpper, Integer bit) {
        String md5 = null;
        try {
            // 创建加密对象
            MessageDigest md = MessageDigest.getInstance("md5");
            if (bit == 64) {
                BASE64Encoder bw = new BASE64Encoder();
                String bsB64 = bw.encode(md.digest(pwd.getBytes("utf-8")));
                md5 = bsB64;
            } else {
                // 计算MD5函数
                md.update(pwd.getBytes());
                byte b[] = md.digest();
                int i;
                StringBuffer sb = new StringBuffer("");
                for (int offset = 0; offset < b.length; offset++) {
                    i = b[offset];
                    if (i < 0)
                        i += 256;
                    if (i < 16)
                        sb.append("0");
                    sb.append(Integer.toHexString(i));
                }
                md5 = sb.toString();
                if (bit == 16) {
                    //截取32位md5为16位
                    String md16 = md5.substring(8, 24).toString();
                    md5 = md16;
                    if (isUpper)
                        md5 = md5.toUpperCase();
                    return md5;
                }
            }
            //转换成大写
            if (isUpper)
                md5 = md5.toUpperCase();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("md5加密抛出异常！");
        }
        return md5;
    }
//    public static void main(String[] args) throws Exception {
//        String a = "appId=wx154ce2c6d16b1550&nonceStr=2hgvWd4aPg13NSdKQg7NgQ4k40IdH3Tu&package=" +
//                "prepay_id=wx271427278707239096ec17b24269235764&signType=MD5&timeStamp=1545892047&" +
//                "key=yichengZC1111yichengZC1111yichen";
//        String md5a = getMD5(a, true, 32);
//        System.out.println(md5a);
//    }
    public static String frontWxMD5(String appId, String nonceStr, String packageStr, String timeStamp, String key) {
        String needMD5Str = "appId=" + appId + "&nonceStr=" + nonceStr + "&package=" + packageStr + "&signType=MD5&timeStamp="
                + timeStamp + "&key=" + key;
        log.info("needMD5Str:{}", needMD5Str);
        return getMD5(needMD5Str, true, 32);
    }

//    public static void main(String[] args) {
//        String appid="wx154ce2c6d16b1550";
//        String nonceStr="qiH02kQ2UE4P3lZWMONAMabCcevJkkSh";
//        String packageStr="prepay_id=wx271446080637600a672227b70514848054";
//        String timeStamp="1545893168";
//        String key="yichengZC1111yichengZC1111yichen";
//        log.info("str:{}",frontWxMD5(appid,nonceStr,packageStr,timeStamp,key));
//    }
}
