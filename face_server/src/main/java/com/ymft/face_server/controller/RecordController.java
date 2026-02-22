package com.ymft.face_server.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymft.common.utils.IdWorker;
import com.ymft.face_server.entity.face.Record;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.feign_client.PropertyConnection;
import com.ymft.face_server.service.RecordService;
import com.ymft.face_server.utils.Base64Util;
import com.ymft.face_server.utils.DateUtils;
import com.ymft.face_server.utils.PushProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: lemon
 * @Date: 2020/2/24 14:00
 */
@Slf4j
@RestController
@RequestMapping("/record")
public class RecordController {

    @Autowired
    private PushProperty pushProperty;

    @Autowired
    private RecordService recordService;
    @Autowired
    private PropertyConnection propertyConnection;


    @RequestMapping("/record")
    public void record(@RequestParam(value = "id") String id, @RequestParam(value = "time") String time,
                       @RequestParam(value = "name") String name, @RequestParam(value = "sex") String sex,
                       @RequestParam(value = "nation") String nation, @RequestParam(value = "idNum") String idNum,
                       @RequestParam(value = "birthday") String birthday, @RequestParam(value = "address") String address,
                       @RequestParam(value = "depart") String depart, @RequestParam(value = "validStart") String validStart,
                       @RequestParam(value = "inout") String inout, @RequestParam(value = "openType") String openType,
                       @RequestParam(value = "resultStatus") String resultStatus, @RequestParam(value = "scenePhoto") String scenePhoto,
                       @RequestParam(value = "userPhoto") String userPhoto, @RequestParam(value = "personTemperature", required = false) String personTemperature) {
        String sexx = "";
        if (sex.equals("man")) {
            sexx = "0";
        } else {
            sexx = "1";
        }
        IdWorker idWorker = new IdWorker();
        long recordId = idWorker.nextId();
        Record record = new Record();
        record.setSerialNumber(address);
        record.setRecordId(String.valueOf(recordId));
        record.setUserId(id);
        record.setName(name);
        record.setSex(sex);
        record.setCardId(idNum);
        record.setPersonTemperature(personTemperature);
        record.setTime(DateUtils.stringToDate(time, "yyyy-MM-dd HH:mm:ss"));
        record.setResult(true);
        String direct = "";
        record.setDirection(direct);
        String photo = "";
        try {
            photo = Base64Util.saveImageForRecord(scenePhoto);
        } catch (Exception e) {
            log.error("保存图片失败：" + e);
        }
        record.setPhoto(photo);
        recordService.addRecord(record);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("serialNumber", address);
        jsonObject1.put("name", name);
        jsonObject1.put("sex", sexx);
        jsonObject1.put("cardId", idNum);
        jsonObject1.put("time", time);
        jsonObject1.put("photo", photo);
        jsonObject1.put("temp", personTemperature);
        String jsonData = jsonObject1.toJSONString();
        //异步推送记录到物业后台
        pushProperty.sendToProperty(jsonData);
        //异步推送给大屏
        Map<String, Object> map = new HashMap<>();
        map.put("imageUrl", photo);
        map.put("cardId", idNum);
        map.put("name", name);
        map.put("channel", address);
        map.put("timestamp", System.currentTimeMillis());
        map.put("serialNumber", address);
        pushProperty.sendToScreen(map);

    }

    /**
     * 查询该人员是否可用通行
     */
    @ApiOperation(value = "查询该人员是否可用通行")
    @RequestMapping(value = "/openOrNot", method = RequestMethod.POST)
    public ResponseBase through(@RequestParam String cardId) {
        return ResponseBase.success();
    }


    @SuppressWarnings({"unchecked"})
    @RequestMapping(value = "/newFaceRecord", method = RequestMethod.POST)
    public void newFaceRecord(@RequestBody String body) throws Exception {

        log.info("body:{}" + body);
        if (StringUtils.isBlank(body)) return;
        JSONObject jsonObject = JSONObject.parseObject(body);
        if (jsonObject == null ) return;

        IdWorker idWorker = new IdWorker();
        long recordId = idWorker.nextId();
        Record record = new Record();
        record.setRecordId(String.valueOf(recordId));
        record.setUserId(jsonObject.getString("id"));
        record.setName(jsonObject.getString("name"));
        record.setCardId(jsonObject.getString("idNum"));
        record.setSerialNumber(jsonObject.getString("mac"));
        String sex = jsonObject.getString("sex");
        if ("男".equalsIgnoreCase(sex)){
            record.setSex("0");
        }else if ("女".equalsIgnoreCase(sex)){
            record.setSex("1");
        }
        record.setPersonTemperature(jsonObject.getString("Temp"));
        record.setTime(new Date());
        record.setResult(true);
        record.setDirection(jsonObject.getString("inout"));
        String photo = null;
        try {
            photo = Base64Util.base64ToImage("data:image/jpg;base64,"+jsonObject.getString("scenePhoto"));
            log.info("photo:{}"+photo);
        } catch (Exception e) {
            log.info("请求物业失败");
        }
        record.setPhoto(photo);
        recordService.addRecord(record);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("name", jsonObject.getString("name"));
        jsonObject1.put("cardId", jsonObject.getString("idNum"));
        jsonObject1.put("photo", photo);
        String jsonData = jsonObject1.toJSONString();
        //异步推送记录到物业后台
        pushProperty.sendNewToProperty(jsonData);
        //异步推送给大屏
        Map<String, Object> map = new HashMap<>();
        map.put("imageUrl", photo);
        map.put("cardId", jsonObject.getString("idNum"));
        map.put("name", jsonObject.getString("name"));
        map.put("timestamp", System.currentTimeMillis());
        map.put("channel", "new");
        map.put("serialNumber", "new");
        pushProperty.sendToScreen(map);
    }

    /**
     * 派出所专用接口
     *
     * @param req
     * @param map2
     * @throws Exception
     */
    @SuppressWarnings({"unchecked"})
    @RequestMapping(value = "/faceRecord", method = RequestMethod.POST)
    public void faceRecord(HttpServletRequest req, @RequestParam(required = false) Map map2) throws Exception {

        String firstDate = (String) map2.keySet().iterator().next();
        String[] scenePhotos = firstDate.split("scenePhoto");
        String s = scenePhotos[0].replaceAll(",\"resultStatus\":1,\"", "}");
        String ss = s.replaceAll(",\"resultStatus\":0,\"", "}");
        JSONObject jsonObject4 = JSONObject.parseObject(ss);

        IdWorker idWorker = new IdWorker();
        long recordId = idWorker.nextId();
        Record record = new Record();
        record.setRecordId(String.valueOf(recordId));
        record.setUserId((String) jsonObject4.get("id"));
        record.setName((String) jsonObject4.get("name"));
        record.setCardId((String) jsonObject4.get("idNum"));
        record.setTime(new Date());
        record.setResult(true);
        String direct = "";
        record.setDirection(direct);
        String photo = null;
        try {
            photo = propertyConnection.getPhoto((String) jsonObject4.get("name"));
        } catch (Exception e) {
            log.info("请求物业失败");
        }
        record.setPhoto(photo);
        recordService.addRecord(record);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("name", (String) jsonObject4.get("name"));
        jsonObject1.put("cardId", (String) jsonObject4.get("idNum"));
        jsonObject1.put("photo", photo);
        String jsonData = jsonObject1.toJSONString();
        //异步推送记录到物业后台
        pushProperty.sendNewToProperty(jsonData);
    }

}
