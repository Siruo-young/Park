package com.ymft.face_server.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.Record;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.feign_client.PropertyConnection;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.service.FaceService;
import com.ymft.face_server.service.RecordService;
import com.ymft.face_server.utils.*;
import com.ymft.face_server.webscoket.MessageProcessing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sun.util.resources.ga.LocaleNames_ga;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-07-05 10:33
 */
@Slf4j
@RestController
@RequestMapping("/message")
public class MessageProcessingController {
    @Autowired
    private MessageProcessing messageProcessing;
    @Autowired
    private RecordService recordService;
    @Autowired
    private FaceService faceService;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;
    @Autowired
    private PropertyConnection propertyConnection;
    @Autowired
    private TreadTasks treadTasks;
    @Autowired
    private PushProperty pushProperty;

    /**
     * webscoket 请求返回
     * @param msgId
     * @param code
     * @param action
     * @param error
     * @param data
     * @return
     */
    @RequestMapping("/processing")
    public ResponseBase processing(@RequestParam(value = "SerialNumber") String serialNumber,
                                   @RequestParam(value = "MsgID") Integer msgId,
                                   @RequestParam(value = "Code") Integer code,
                                   @RequestParam(value = "Action") String action,
                                   @RequestParam(value = "Error", required = false) String error,
                                   @RequestParam(value = "Data", required = false) String data) throws FaceException {
        messageProcessing.messageProcessing(serialNumber, code, msgId, action, data, error);
        return ResponseBase.success();
    }


    @RequestMapping("/record")
    public String record(@RequestParam(value = "SerialNumber") String serialNumber, @RequestParam(value = "RecoID") String recordId,
                         @RequestParam(value = "UserID") String userId, @RequestParam(value = "Name") String name,
                         @RequestParam(value = "Sex") String sex, @RequestParam(value = "CardID") String cardId,
                         @RequestParam(value = "Type") Integer type, @RequestParam(value = "Time") String time,
                         @RequestParam(value = "Result") Boolean result, @RequestParam(value = "Similarity") Integer similarity,
                         @RequestParam(value = "CamPhoto") String camPhoto,@RequestParam(value = "Direction") String direction,
                         @RequestParam(value = "personTemperature") String personTemperature) {
        String sexx = "";
        if (sex.equals("man")){
            sexx = "0";
        }else {
            sexx = "1";
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("RecoID", recordId);
        Record record = new Record();
        record.setSerialNumber(serialNumber);
        record.setRecordId(recordId);
        record.setUserId(userId);
        record.setName(name);
        record.setSex(sex);
        record.setCardId(cardId);
        record.setPersonTemperature(personTemperature);
        record.setType(type);
        record.setTime(DateUtils.stringToDate(time, "yyyy-MM-dd HH:mm:ss"));
        record.setResult(result);
        record.setSimilarity(similarity);
        String direct = "";
        if (direction.equals("1")){
         direct = "进口";
        }else if (direction.equals("2")){
            direct = "出口";
        }else {
            direct = "不区分";
        }
        record.setDirection(direct);
        String photo = "";
        try {
            photo = Base64Util.saveImageForRecord(camPhoto);
        } catch (Exception e) {
            log.error("保存图片失败：" + e);
        }
        record.setPhoto(photo);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("serialNumber",serialNumber);
        jsonObject1.put("name",name);
        jsonObject1.put("sex",sexx);
        jsonObject1.put("cardId",cardId);
        jsonObject1.put("type",type);
        jsonObject1.put("time",time);
        jsonObject1.put("photo",photo);
        jsonObject1.put("direction",direction);
        String jsonData = jsonObject1.toJSONString();
        //异步推送记录到物业后台
        pushProperty.sendToProperty(jsonData);
        //异步推送给大屏
        Map<String,Object> map = new HashMap<>();
        map.put("imageUrl",photo);
        map.put("cardId",userId);
        map.put("name",name);
        map.put("channel",serialNumber);
        map.put("timestamp",System.currentTimeMillis());
        map.put("serialNumber",serialNumber);
        map.put("direction",direction);
        pushProperty.sendToScreen(map);

        try {
            recordService.addRecord(record);
            jsonObject.put("Result", true);
            jsonObject.put("Msg", "成功");
        } catch (Exception e) {
            log.error("通行记录保存失败：" + e);
            jsonObject.put("Result", false);
            jsonObject.put("Msg", "通行记录保存失败：" + e);
        }
        //异步推送给知坤
        treadTasks.push(serialNumber,record);
        return jsonObject.toJSONString();
    }


}
