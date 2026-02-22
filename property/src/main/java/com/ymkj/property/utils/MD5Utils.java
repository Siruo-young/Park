package com.ymkj.property.utils;

import com.ymkj.property.entity.login.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;

/**
 * @author zhengyue
 * @data 2019-04-09 15:32
 */
@Slf4j
public class MD5Utils {

    private static final String key = "悦马";

    public static String getPassword(User user) {
        String time = DateUtils.dateFormat(user.getCreateDate(), "yyyyMMddHHmm");
        String privateKey = key + time;
        try {
            return md5(user.getPassword(), privateKey);
        } catch (Exception e) {
            log.error("MD5加密失败：" + e);
            return "";
        }
    }

    /**
     * MD5方法
     *
     * @param text 明文
     * @param key  密钥
     * @return 密文
     * @throws Exception
     */
    public static String md5(String text, String key) throws Exception {
        //加密后的字符串
        String encodeStr = DigestUtils.md5Hex(text + key);
        return encodeStr;
    }

    /**
     * MD5验证方法
     *
     * @param text 明文
     * @param key  密钥
     * @param md5  密文
     * @return true/false
     * @throws Exception
     */
    public static boolean verify(String text, String key, String md5) throws Exception {
        //根据传入的密钥进行验证
        String md5Text = md5(text, key);
        if (md5Text.equalsIgnoreCase(md5)) {
            return true;
        }
        return false;
    }

}
