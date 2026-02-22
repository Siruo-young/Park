package com.ymft.face_server.utils;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.io.IOException;
import java.util.*;

/**
 * @Author: lemon
 * @Date: 2020/2/24 10:51
 */
@Component
public class FaceSignUtil {

    //人脸机开发秘钥
    private static String key = "644e7b96967640bfb1bf70ff3f17afcd";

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
            System.out.println("单项值为：" + value);
            if (StringUtils.isEmpty(value) || !StringUtils.contains(parameter.getKey(), "sign")) {
                list.add(parameter.getKey() + "=" + value);
            }
        }
        Collections.sort(list);
        byte[] bytes = StringUtils.join(list, '&').getBytes("UTF-8");
        String sign = new String(bytes);
        sign += "&key=";
        sign += key;
        //加密
        return DigestUtils.md5DigestAsHex(sign.getBytes());
    }


    public static void main(String[] args) throws IOException {

        //获取sign签名
        byte[] content = null;
        Map<String, Object> map = new HashMap<>();
        map.put("version", "v1.0");
        map.put("appid", "ymd68a1559cee4ab13");
        map.put("deviceno", "ffayhd1q");
        map.put("rand", "0.123456789");
        String sign = null;
        String signContent = getSignContent(map);
        System.out.println(signContent);
    }

    @Test
    public void aa() {
        String stringSignTemp = "appid=ymd68a1559cee4ab13&deviceno=ffayhd1q&rand=0.123456789&version=v1.0&key=644e7b96967640bfb1bf70ff3f17afcd";
        //对密码进行 md5 加密

        //String sign = MD5(stringSignTemp).toUpperCase();
        String md5Password = DigestUtils.md5DigestAsHex(stringSignTemp.getBytes());

        String sign = md5Password.toUpperCase();


        System.out.println(sign);

    }

}
