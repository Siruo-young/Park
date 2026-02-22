package com.ymft.face_server.utils;

import com.ymft.face_server.exception.FaceException;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.stereotype.Component;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-03-15 11:13
 */
@Slf4j
@Component
public class HttpUtils {

    /**
     * 获取cookie中的 值
     * @param cookieName
     * @param request
     * @return
     */
    public static String getCookieValue(String cookieName, HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        String cookieValue = "";
        if (cookies != null) {
            for (int i = 0; i < cookies.length; i++) {
                if (cookieName.equals(cookies[i].getName())) {
                    cookieValue = cookies[i].getValue();
                    break;
                }
            }
        }
        return cookieValue;
    }

    /**
     * 获取访问者ip地址
     * @param request
     * @return
     */
    public static String getIpAddress(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        String forwarded = request.getHeader("X-Forwarded-For");
        String realIp = request.getHeader("X-Real-IP");
        String ip = null;
        if (realIp == null) {
            if (forwarded == null) {
                ip = remoteAddr;
            } else {
                ip = remoteAddr + "/" + forwarded;
            }
        } else {
            if (realIp.equals(forwarded)) {
                ip = realIp;
            } else {
                ip = realIp + "/" + forwarded.replaceAll(", " + realIp, "");
            }
        }
        return ip;
    }

    /**
     * 发送 get请求
     * @param url
     * @param data
     * @return
     */
    public static String sendGet(String url, Map<String, Object> data) throws FaceException {
        log.info("发送GET请求URL：" + url + ";");
        String response = HttpClientUtil.sendGet(url, mapToPara(data));
        log.info("请求返回：" + response);
        return response;
    }

    /**
     * 发送post请求
     * @param url
     * @param data
     * @return
     */
    public static String sendPost(String url, Map<String, Object> data) throws FaceException {
        log.info("发送POST请求URL：" + url + ";");
        String response = HttpClientUtil.sendPost(url, data);
        log.info("请求返回：" + response);
        return response;
    }

    @Test
    public void bb(){
        Map<String,Object> map = new HashMap<>();
        map.put("imageUrl","http://47.99.205.18:9001/img/1adda198-069b-4d22-82e3-6900b1239c74.jpg");
        map.put("cardId","007");
        map.put("name","张三");
        map.put("channel","进口1");
        map.put("timestamp","1576821543548");
        try {
            HttpUtils.sendPost("http://daping.ymqct.com:8015/person",map);
        } catch (FaceException e) {
            e.printStackTrace();
        }
    }

    /**
     * 发送post请求
     * @param url
     * @param headers
     * @return
     */
    public static String sendPostContainHeaders(String url, Map<String, String> headers) throws FaceException {
        log.info("发送POST请求URL：" + url + ";");
        String response = HttpClientUtil.sendPostContainHeaders(url, headers);
        log.info("请求返回：" + response);
        return response;
    }

    /**
     * 将map 转换为 适合传送的字符串
     * @param map
     * @return
     */
    public static String mapToPara(Map<String, Object> map) {
        if (map != null) {
            StringBuffer param = new StringBuffer();
            for (String key : map.keySet()) {
                param.append(key).append("=").append(map.get(key)).append("&");
            }
            return param.substring(0, param.length() - 1);
        } else {
            return null;
        }
    }

}
