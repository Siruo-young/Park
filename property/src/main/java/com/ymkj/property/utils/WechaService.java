package com.ymkj.property.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Maps;
//import dev.parking.bean.WxpayBackDto;
//import dev.parking.exception.PassedException;
//import dev.parking.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import weixin.popular.api.*;
import weixin.popular.bean.message.message.TextMessage;
import weixin.popular.bean.message.templatemessage.TemplateMessage;
import weixin.popular.bean.message.templatemessage.TemplateMessageItem;
import weixin.popular.bean.paymch.*;
import weixin.popular.bean.sns.SnsToken;
import weixin.popular.bean.ticket.Ticket;
import weixin.popular.bean.token.Token;
import weixin.popular.bean.user.User;
import weixin.popular.client.LocalHttpClient;
import weixin.popular.support.ExpireKey;
import weixin.popular.support.expirekey.DefaultExpireKey;
import weixin.popular.util.JsUtil;
import weixin.popular.util.PayUtil;
import weixin.popular.util.SignatureUtil;
import weixin.popular.util.XMLConverUtil;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 发送模板工具类
 */
@Slf4j
@Service
public class WechaService {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Cache<String, Object> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(110, TimeUnit.MINUTES)
            .build();
    private static ExpireKey expireKey = new DefaultExpireKey();
    private static long timestamp = System.currentTimeMillis() / 1000;
    private static String nonceStr = UUID.randomUUID().toString().replace("-", "");


    @Value("${wechat.appid}")
    private String appid;
    @Value("${wechat.appsecret}")
    private String appsecret;
    @Value("${wechat.mchid}")
    private String hzymMchid;

    private Token getAccessToken() {
            String key = "access_token" + appid;
            Token token = (Token) cache.getIfPresent(key);
            if (null == token) {
                token = TokenAPI.token(appid, appsecret);
                cache.put(key, token);
            }
            return token;
    }


    public void messageTemplateSend(String templateId, String openid, LinkedHashMap<String, TemplateMessageItem> data) {
        TemplateMessage tm = new TemplateMessage();
        tm.setTemplate_id(templateId);
        tm.setTouser(openid);
        tm.setData(data);
        MessageAPI.messageTemplateSend(getAccessToken().getAccess_token(), tm);
    }

    public void sendCheckMsg(){

    }



//    public static void main(String[] args) {
//        String templateId = null;
//        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
//        templateId = "35Dkklm_9GIHP5fuEer8O2bPoOTZJGF3_7X1O7cLuwM";
//        TemplateMessageItem first = new TemplateMessageItem("尊敬的车主，您好：您的申请已通过", "#000");
//        data.put("first", first);
//        TemplateMessageItem tmi1 = new TemplateMessageItem(car.getCarno(), "#173177");
//        data.put("keyword1", tmi1);
//        TemplateMessageItem tmi2 = new TemplateMessageItem(park.getParkingName(), "#173177");
//        data.put("keyword2", tmi2);
//        TemplateMessageItem tmi3 = new TemplateMessageItem("前" + rule.getFree() / 60 + "分钟免费，" +
//                rule.getOnePrice() + "元/小时，封顶" + rule.getMaxPrice() + "元", "#173177");
//        data.put("keyword3", tmi3);
//        TemplateMessageItem tmi4 = new TemplateMessageItem(DateUtil.getDateTime(intime), "#173177");
//        data.put("keyword4", tmi4);
//        TemplateMessageItem remark = new TemplateMessageItem("欢迎入场~", "#173177");
//        data.put("remark", remark);
//        wechaService.messageTemplateSend(templateId, openid, data);
//    }



}
