package com.ymft.face_server.utils;

import com.ymft.face_server.entity.response.ResponseCode;
import com.ymft.face_server.exception.FaceException;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

/**
 * @author zhengyue
 * @data 2019-08-23 17:02
 */
@Slf4j
public class SignUtils {

    private final static String FIELD_SIGN = "sign";

    public enum SignType {
        MD5, HMACSHA256
    }

    /**
     * 签名
     *
     * @param data
     * @param key
     * @param signType
     * @return
     * @throws Exception
     */
    public static String generateSignature(final Map<String, String> data, String key, SignType signType) throws Exception {
        Set<String> keySet = data.keySet();
        log.info("data:"+data);
        String[] keyArray = keySet.toArray(new String[keySet.size()]);
        Arrays.sort(keyArray);
        StringBuilder sb = new StringBuilder();
        for (String k : keyArray) {
            if (k.equals(FIELD_SIGN)) {
                continue;
            }
            if (data.get(k).trim().length() > 0) // 参数值为空，则不参与签名
                sb.append(k).append("=").append(data.get(k).trim()).append("&");
        }
        sb.append("key=").append(key);
        if (SignType.MD5.equals(signType)) {
            return MD5(sb.toString()).toUpperCase();
        } else if (SignType.HMACSHA256.equals(signType)) {
            log.info("签名结果：" + HMACSHA256(sb.toString(), key));
            return HMACSHA256(sb.toString(), key);
        } else {
            throw new FaceException(ResponseCode.BAD_REQUEST.code, "签名发生异常！");
        }
    }

    /**
     * 生成 MD5
     *
     * @param data 待处理数据
     * @return MD5结果
     */
    public static String MD5(String data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] array = md.digest(data.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString().toUpperCase();
    }

    /**
     * 生成 HMACSHA256
     *
     * @param data 待处理数据
     * @param key  密钥
     * @return 加密结果
     * @throws Exception
     */
    public static String HMACSHA256(String data, String key) throws Exception {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] array = sha256_HMAC.doFinal(data.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString().toUpperCase();
    }

    public static void main(String[] args) {
        try {
            String s = SignUtils.HMACSHA256("cardId=140702199110107075&end=2020-09-01 11:11:11&imgUrl=http://115.204.164.140:8066/upload/2019-09/02/000111.png&name=测试&serialNumbers=C13051E01325275&sex=女&start=2019-09-01 11:11:11&type=1&key=721c3111-d236-40cc-ad3c-21d4d81b3722", "721c3111-d236-40cc-ad3c-21d4d81b3722");
            System.out.println("s:"+s);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


}
