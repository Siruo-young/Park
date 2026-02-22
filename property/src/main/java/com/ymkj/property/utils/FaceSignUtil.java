package com.ymkj.property.utils;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.utils.faceUtil.HttpTool;
import com.ymkj.property.utils.faceUtil.MD5;
import com.ymkj.property.utils.faceUtil.Untils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.*;

/**
 * @Author: lemon
 * @Date: 2020/2/24 10:51
 */
@Slf4j
@Component
public class FaceSignUtil {

    //人脸机开发秘钥
    private static String key = "134a2673dddb4f0b902bf0d1a4039429";

    /**
     * 人脸机加签处理
     */
    public static String getSignContent(Map<String, Object> paramters) throws IOException {
        //拼接字符串
        List<String> list = new ArrayList<>(paramters.size());
        for (Map.Entry<String, Object> parameter : paramters.entrySet()) {
            String value = null;
            if (parameter.getValue() instanceof JSONObject) {
                value = parameter.getValue().toString();
            } else {
                value = (String) parameter.getValue();
            }
            if (StringUtils.isEmpty(value) || !StringUtils.contains(parameter.getKey(), "sign")) {
                list.add(parameter.getKey() + "=" + value);
            }
        }
        Collections.sort(list);

        byte[] bytes = StringUtils.join(list, '&').getBytes("UTF-8");
        String sign = new String(bytes);
        sign += "&key=";
        sign += key;
        System.out.println(sign);
        //加密
        String ened = MD5.md5(sign);
        String s = ened.toUpperCase();
        return s;
    }
}
