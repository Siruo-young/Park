package com.ymkj.property.utils;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
public class TestSignUtil {

    private final static String FIELD_SIGN = "sign";
    /**
     * 签名
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static String generateSignature(Map<String, String> data, String key) throws Exception {
        Set<String> keySet = data.keySet();
        log.info("data:" + data);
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
        log.info("签名结果：" + HMACSHA256(sb.toString(), key));
        return HMACSHA256(sb.toString(), key);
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
            HashMap<String, String> data = new HashMap<>();
            data.put("type", "1");
            data.put("cardId", "140702199110107075");
            data.put("end", "2020-09-01 11:11:11");
            data.put("imgUrl", "http://183.157.15.59:8066/upload/2019-09/02/000111.png");
            data.put("start", "2019-09-01 11:11:11");
            data.put("name", "测试");
            data.put("serialNumbers", "C13051E01325275");
            data.put("sex", "女");

            String ss = TestSignUtil.generateSignature(data, "721c3111-d236-40cc-ad3c-21d4d81b3722");
            System.out.println("ss:" + ss);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


}
