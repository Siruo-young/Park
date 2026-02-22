package com.ymft.face_server.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.PushRecord;
import com.ymft.face_server.entity.face.Record;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.service.PushRecordService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-28 16:10
 */
@Slf4j
@Component
public class AppPushUtils {

    @Autowired
    private ApplicationCompanyService applicationCompanyService;


    @Autowired
    private PushRecordService pushRecordService;

    private static final String RECORD_URI = "/record";

    private static final String STATUS_URI = "/status";

    /**
     * 推送通行记录
     *
     * @param company
     * @param record
     */
    public static void pushRecord(ApplicationCompany company, Record record) {
        String data = JSON.toJSONString(record);
        AppPushUtils appPushUtils = new AppPushUtils();
        appPushUtils.push(company, RECORD_URI, data);
    }

    /**
     * 推送人脸机状态
     *
     * @param company
     * @param faceInfo
     */
    public static void pushStatus(ApplicationCompany company, FaceInfo faceInfo) {
        String data = JSON.toJSONString(faceInfo);
        AppPushUtils appPushUtils = new AppPushUtils();
        appPushUtils.push(company, STATUS_URI, data);
    }

    @Autowired
    private AmqpTemplate amqpTemplate;

    /**
     * 推送消息，保存到消息队列
     */
    private void pushAfter(ApplicationCompany company, String uri, String json) {
         Map<String,Object> map = new HashMap<>();
         map.put("companyId",company.getId().toString());
         map.put("uri",uri);
        map.put("json",json);
        JSONObject jsona = new JSONObject(map);
        log.info("发送消息内容"+jsona.toString());
        AMQComponent amqComponent = new AMQComponent();
        amqComponent.send(jsona.toString());
    }

    /**
     * 监听消息队列，保存并处理
     */
    @RabbitListener(queues ="pushQueue")
    public  void receiveQueue(String msg) {
        log.info("接受到消息:"+msg);
        JSONObject json = JSONObject.parseObject(msg);
        Map<String,Object> map = (Map<String,Object>)json;
        ApplicationCompany byId = applicationCompanyService.findById(Integer.parseInt(map.get("companyId").toString()));
        push(byId,map.get("uri").toString(),map.get("json").toString());
    }

    //创建一个队列，每次接受到消息之后直接把该消息的id放到队列中，循环处理队列中的每一项，根据id获取该条信息，判断上次发送推送时间，
    //判断是否达到最大推送次数，达到最大推送次数，将这条数据删除队列

    /**
     * 推送消息
     *
     * @param company
     * @param json
     */
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 300000L, multiplier = 2))
    public void push(ApplicationCompany company, String uri, String json) {
        if (company != null) { Map<String, String> keys = AES.getKey(company.getPhone());
            String cipherText = "";
            try {
                cipherText = AES.encrypt(json, keys.get("key"));
            } catch (Exception e) {
                log.error("加密异常：" + e);
            }
            keys.remove("key");
            try {
                log.info("向" + company.getCompanyName() + "推送，keys=" + keys + ";cipherText=" + cipherText);
                log.info("httpUrl:" + company.getUrl() + uri + "?cipherText=" + cipherText);
                log.info("keys:" + keys);

                String result = HttpClientUtil.sendPostContainHeaders(company.getUrl() + uri + "?cipherText=" + cipherText, keys);
//                String result1 = "cipherText="+cipherText+"&keys="+keys;
//                HttpRequestUtil httpClientUtil = new  HttpRequestUtil();
//                httpClientUtil.sendXmlPost(company.getUrl(),result1);
                log.info("向" + company.getCompanyName() + "推送返回：" + result);
            } catch (FaceException e) {
                log.error("向" + company.getCompanyName() + "推送发生异常：" + e);
            }
        }

    }

}
