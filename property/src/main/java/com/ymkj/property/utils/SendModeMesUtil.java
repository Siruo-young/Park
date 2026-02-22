package com.ymkj.property.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.ymkj.property.entity.OfficialAccounts;
import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.ThirdManager;
import com.ymkj.property.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import weixin.popular.api.MessageAPI;
import weixin.popular.api.TokenAPI;
import weixin.popular.bean.message.templatemessage.TemplateMessage;
import weixin.popular.bean.message.templatemessage.TemplateMessageItem;
import weixin.popular.bean.token.Token;
import weixin.popular.support.ExpireKey;
import weixin.popular.support.expirekey.DefaultExpireKey;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @Author: lemon
 * @Date: 2019/10/23 10:07
 */
@Slf4j
@Component
public class SendModeMesUtil {

    @Autowired
    private MessageSendUtil messageSendUtil;

    @Autowired
    private OfficialAccountsService officialAccountsService;
    private static String appid;
    private static String appsecyrity;

//    private String appid = "wx1bede9bcc06ea055";
//    private String appsecyrity = "5e1e3b874dbdb0a71244a4bafcb176b4";


    @Autowired
    private ThirdManagerService thirdManagerService;
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private MemberService memberService;

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Cache<String, Object> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(110, TimeUnit.MINUTES)
            .build();
    private static ExpireKey expireKey = new DefaultExpireKey();
    private static long timestamp = System.currentTimeMillis() / 1000;
    private static String nonceStr = UUID.randomUUID().toString().replace("-", "");

    //邀请已接受通知
    //private String acceptInvite = "WsVFWHFd2mPPB2dbYKw8UTKa25TMYa0sQ5jrjXAKtgU";
    private static String acceptInvite;

    //审核进度通知
    //private String checkStatus = "jyaZHhEsBHJDBvJuwYveKFN8VER_ePh8eEDWdaiMWJw";
    private static String checkStatus ;

    //给被访问人发送消息
    //private String visitAccept = "nEuStfsKv6RMymaSdEBheh4zxd3aCvtBNah9HrAPkE8";
    private static String visitAccept ;

    private Token getAccessToken() {
        String key = "access_token" + appid;
        Token token = (Token) cache.getIfPresent(key);
        if (null == token) {
            token = TokenAPI.token(appid, appsecyrity);
            cache.put(key, token);
        }
        log.info("access_token:" + token.getAccess_token());
        return token;
    }

    @Async
    public synchronized void sendMsg(Integer propertyId, Integer applyId, String openId, String modelId, Integer ifSuccess, Integer type, String data) {
        //ifSuccess为0，表示审核通过
        //ifSuccess为1，表示审核失败
        //根据propertyId查询该物业的公众号信息
        OfficialAccounts officialConfig = officialAccountsService.getByPropertyId(propertyId);
        appid = officialConfig.getWechatAppid();
        appsecyrity = officialConfig.getWechatAppsecret();
        acceptInvite=officialConfig.getAcceptInviteCode();
        checkStatus=officialConfig.getCheckStatusCode();
        visitAccept=officialConfig.getVisitAcceptCode();
        //根据模板id不同选择不同的发送模板
        if (modelId.equals(null)) {
            //spliceCheckSuccessResult(applyId, openId, type, ifSuccess);
            return;
        } else if (modelId.equals(acceptInvite)) {
            spliceAcceptInviteResult(openId, data);
        }else if (modelId.equals(checkStatus)){

        }

    }

    @Async
    public void SendMsg(String phone, Integer ifSuccess) {
        String message = null;
        if (ifSuccess==0){
            message = "您的访问申请已同意，请悉知！";
        }else {
            message = "您的访问申请被拒绝，请悉知！";
        }
        boolean b = messageSendUtil.sendMessageToPhone(phone, message);
    }

    //公司或房东提交的申请审核进度通知（已调通）
    @Async
    public synchronized void CheckStatus(Integer propertyId,String openId,String applyName, String applyResult, String applyReason,String operator){
        OfficialAccounts officialConfig = officialAccountsService.getByPropertyId(propertyId);
        appid = officialConfig.getWechatAppid();
        appsecyrity = officialConfig.getWechatAppsecret();
        acceptInvite=officialConfig.getAcceptInviteCode();
        checkStatus=officialConfig.getCheckStatusCode();
        visitAccept=officialConfig.getVisitAcceptCode();
        spliceCheckSuccessResult(openId,applyName,applyResult,applyReason,operator);
    }

    //访问人的审核进度通知
    @Async
    public synchronized void checkStatusPush(Integer propertyId,String openId, String inviteName,Integer ifSuccess,String errorReason){
        OfficialAccounts officialConfig = officialAccountsService.getByPropertyId(propertyId);
        appid = officialConfig.getWechatAppid();
        appsecyrity = officialConfig.getWechatAppsecret();
        acceptInvite=officialConfig.getAcceptInviteCode();
        checkStatus=officialConfig.getCheckStatusCode();
        visitAccept=officialConfig.getVisitAcceptCode();
        checkStatusInform(openId,inviteName,ifSuccess,errorReason);
    }

    //访问，给被访人发送公众号消息
    @Async
    public synchronized void visitSend(Integer propertyId,String openId, String inviteName){
        OfficialAccounts officialConfig = officialAccountsService.getByPropertyId(propertyId);
        appid = officialConfig.getWechatAppid();
        appsecyrity = officialConfig.getWechatAppsecret();
        acceptInvite=officialConfig.getAcceptInviteCode();
        checkStatus=officialConfig.getCheckStatusCode();
        visitAccept=officialConfig.getVisitAcceptCode();
        spliceAcceptInviteResult(openId,inviteName);
    }

    //走亲访友给被访人发送消息
    @Async
    public synchronized  void sendTointervied(Integer propertyId,String openId,String applyName, String applyReason,String startTime,String endTime){
        OfficialAccounts officialConfig = officialAccountsService.getByPropertyId(propertyId);
        appid = officialConfig.getWechatAppid();
        appsecyrity = officialConfig.getWechatAppsecret();
        acceptInvite=officialConfig.getAcceptInviteCode();
        checkStatus=officialConfig.getCheckStatusCode();
        visitAccept=officialConfig.getVisitAcceptCode();
        sendMagOne(openId,applyName,applyReason,startTime,endTime);
    }
    /**
     * 发送模板消息
     *
     * @param templateId
     * @param openid
     * @param data
     */
    public void messageTemplateSend(String templateId, String openid, LinkedHashMap<String, TemplateMessageItem> data) {
        TemplateMessage tm = new TemplateMessage();
        tm.setTemplate_id(templateId);
        tm.setTouser(openid);
        tm.setData(data);
        MessageAPI.messageTemplateSend(getAccessToken().getAccess_token(), tm);
    }
    /**
     * 拼接走亲访友通知模板消息
     */
    private void sendMagOne(String openId,String applyName, String applyReason,String startTime,String endTime) {

        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        TemplateMessageItem first = new TemplateMessageItem("您好，你有新的访问通知，", "#000");
        data.put("first", first);
        TemplateMessageItem tmi1 = new TemplateMessageItem(applyName, "#173177");
        data.put("keyword1", tmi1);
        TemplateMessageItem tmi2 = new TemplateMessageItem("访问", "#173177");
        data.put("keyword2", tmi2);
        TemplateMessageItem tmi3 = new TemplateMessageItem(applyReason, "#173177");
        data.put("keyword3", tmi3);
        TemplateMessageItem tmi4 = new TemplateMessageItem(startTime, "#173177");
        data.put("keyword4", tmi4);
        TemplateMessageItem tmi5 = new TemplateMessageItem(endTime, "#173177");
        data.put("keyword5", tmi5);
        TemplateMessageItem remark = new TemplateMessageItem("欢迎使用，祝您生活愉快", "#173177");
        data.put("remark", remark);
        messageTemplateSend(visitAccept, openId, data);
    }


    /**
     * 拼接审核成功通知模板消息
     */
    private void spliceCheckSuccessResult(String openId,String applyName, String applyResult, String applyReason,String operator) {

        String format = DateUtils.dateFormat(new Date(), "yyyy-MM-dd HH:mm:ss");
        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        TemplateMessageItem first = new TemplateMessageItem("你好，你的申报有新进度。", "#000");
        data.put("first", first);
        TemplateMessageItem tmi1 = new TemplateMessageItem(applyName, "#173177");
        data.put("keyword1", tmi1);
        TemplateMessageItem tmi2 = new TemplateMessageItem(applyResult, "#173177");
        data.put("keyword2", tmi2);
        TemplateMessageItem tmi3 = new TemplateMessageItem(applyReason, "#173177");
        data.put("keyword3", tmi3);
        TemplateMessageItem tmi4 = new TemplateMessageItem(operator, "#173177");
        data.put("keyword4", tmi4);
        TemplateMessageItem remark = new TemplateMessageItem("欢迎使用，祝您生活愉快", "#173177");
        data.put("remark", remark);
        messageTemplateSend(checkStatus, openId, data);
    }

    /**
     * 拼接接受邀请的模板
     */
    public void spliceAcceptInviteResult(String openId, String inviteName) {

        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        TemplateMessageItem first = new TemplateMessageItem("尊敬的客户您好，您有新的访问通知", "#000");
        data.put("first", first);
        TemplateMessageItem tmi1 = new TemplateMessageItem("访客", "#173177");
        data.put("keyword1", tmi1);
        TemplateMessageItem tmi2 = new TemplateMessageItem(inviteName, "#173177");
        data.put("keyword2", tmi2);
        TemplateMessageItem tmi3 = new TemplateMessageItem("人脸已录入", "#173177");
        data.put("keyword3", tmi3);
        TemplateMessageItem remark = new TemplateMessageItem("欢迎使用，祝您生活愉快", "#173177");
        data.put("remark", remark);
        messageTemplateSend(acceptInvite, openId, data);
    }


    /**
     * 审核进度通知
     */
    public void checkStatusInform(String openId, String inviteName,Integer ifSuccess,String errorReason) {
       String checkResult = null;
       String rejectDetail = null;
       //审核成功
       if (ifSuccess==0){
           checkResult = "成功";
       }else {
           checkResult = "失败";
           rejectDetail = errorReason;
       }

        LinkedHashMap<String, TemplateMessageItem> data = new LinkedHashMap<>();
        TemplateMessageItem first = new TemplateMessageItem("尊敬的客户您好，您的访问通知审核结果", "#000");
        data.put("first", first);
        TemplateMessageItem tmi1 = new TemplateMessageItem("访问", "#173177");
        data.put("keyword1", tmi1);
        TemplateMessageItem tmi2 = new TemplateMessageItem(checkResult, "#173177");
        data.put("keyword2", tmi2);
        TemplateMessageItem tmi3 = new TemplateMessageItem(rejectDetail, "#173177");
        data.put("keyword3", tmi3);
        TemplateMessageItem tmi4 = new TemplateMessageItem(inviteName, "#173177");
        data.put("keyword4", tmi4);
        TemplateMessageItem remark = new TemplateMessageItem("欢迎使用，祝您生活愉快", "#173177");
        data.put("remark", remark);
        messageTemplateSend(checkStatus, openId, data);
    }


}
