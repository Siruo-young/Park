package com.ymkj.property.utils;

import com.alibaba.druid.support.json.JSONUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Slf4j
@Component
public class MessageSendUtil {

    @Value("${messages.url}")
    private String messageUrl;
    @Value("${messages.account}")
    private String account;
    @Value("${messages.sign}")
    private String sign;

    public boolean sendMessageToPhone(String phone,String text){
        HashMap<String, String> params = new HashMap<>();
        params.put("account",account);
        params.put("mobile",phone);
        params.put("text",text);
        params.put("sign",sign);
        params.put("extend","");

        String json = JSONUtils.toJSONString(params);

        String resposenStr = HttpClientUtil.sendPost(messageUrl, json);
        JSONObject jsonObject = JSONObject.parseObject(resposenStr);
        String code = jsonObject.getString("code");
        String msg = jsonObject.getString("msg");
        if ("0".equalsIgnoreCase(code)){
            return true;
        }else {
            log.info(code + msg);
            return false;
        }

    }

}
