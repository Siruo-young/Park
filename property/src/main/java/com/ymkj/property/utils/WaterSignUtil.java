package com.ymkj.property.utils;

import com.ymkj.property.utils.faceUtil.Untils;
import org.springframework.util.DigestUtils;

import java.util.Map;

/**
 * @Author: lemon
 * @Date: 2020/3/10 15:49
 */
public class WaterSignUtil {

    private static final String app_key = "JrqUDAEaJ69qBWN1l46ttB0G7B6VqRZh";

    private static final String app_id = "saGYXMhqryMStTrL";


    public static String getSign(Map<String, String> map) {
        map.put("nonce_str", NonceStrUtil.generateNonceStr());
        map.put("app_id", app_id);
        String result = Untils.createLinkString(map) + "&key=" + app_key;
        String md5Password = DigestUtils.md5DigestAsHex(result.getBytes()).toUpperCase();
        return md5Password;
    }


}
