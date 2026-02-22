package com.ymft.face_server.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.utils.FaceSignUtil;
import com.ymft.face_server.utils.HttpClientUtil;
import com.ymft.face_server.utils.UrlToBase64;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: lemon
 * @Date: 2020/2/25 9:21
 */
@Slf4j
@RestController
@RequestMapping("/facenew")
public class FaceNewController {


    //删除人脸
    @Value("${custom.newface.deleteenvir}")
    private String deleteenvir;
    //添加人脸
    @Value("${custom.newface.addenvir}")
    private String addenvir;
    //远程开门
    @Value("${custom.newface.openenvir}")
    private String openenvir;
    //开发者应用ID
    @Value("${custom.newface.appid}")
    private String appid;
    //人员授权
    @Value("${custom.newface.personAuthorization}")
    private String personAuthorization;
    //删除人员
    @Value("${custom.newface.deleteFace}")
    private String deleteFace;


    /**
     * 添加人脸
     *
     * @param serialNumbers
     * @param name
     * @param sex
     * @param cardId
     * @param start
     * @param end
     * @param imgUrl
     * @return
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResponseBase add(@RequestParam(value = "serialNumbers") String serialNumbers,
                            @RequestParam(value = "name") String name,
                            @RequestParam(value = "sex") String sex,
                            @RequestParam(value = "cardId") String cardId,
                            @RequestParam(value = "start", required = false) String start,
                            @RequestParam(value = "end", required = false) String end,
                            @RequestParam(value = "imgUrl") String imgUrl,
                            @RequestParam(value = "type") Integer type,
                            @RequestParam(value = "userId", required = false) String userId) throws FaceException {

        JSONObject jsonObject = new JSONObject();
        long currentTimeMillis = System.currentTimeMillis();

        jsonObject.put("appid", appid);
        jsonObject.put("timestemp", currentTimeMillis);
        //生成人员编号
        String userIds = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        JSONObject content = new JSONObject();
        content.put("Personnel_Name", name);
        content.put("Personnel_No", userIds);
        content.put("Personnel_IDCard", cardId);
        content.put("Personnel_Status", 2);
        content.put("Personnel_StartDate", start);
        content.put("Personnel_Type", 1);
        content.put("Personnel_Sex", sex);
        content.put("Personnel_EffDate", end);
        content.put("Personnel_Enable", 1);
        String urlBase64 = null;
        try {
            urlBase64 = UrlToBase64.encodeImageToBase64(new URL(imgUrl));
        } catch (Exception e) {
            e.printStackTrace();
        }
        content.put("Personnel_Photo", urlBase64);
        Map<String, Object> map = new HashMap<>();
        map.put("appid", appid);
        map.put("timestemp", currentTimeMillis);
        map.put("data", content.toJSONString());
        String sign = null;
        try {
            sign = FaceSignUtil.getSignContent(map);
        } catch (IOException e) {
            e.printStackTrace();
        }
        jsonObject.put("sign", sign);
        String addresult = null;
        try {
            addresult = HttpClientUtil.sendPostOfJson(addenvir, jsonObject.toJSONString());
        } catch (FaceException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject1 = JSONObject.parseObject(addresult);
        long currentTimeMillis1 = System.currentTimeMillis();
        if (jsonObject1.get("resultcode").equals("1")) {
            //添加人脸成功，开始执行授权逻辑
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("appid", appid);
            jsonObject2.put("timestemp", currentTimeMillis1);
            jsonObject2.put("personnelno", userIds);
            jsonObject2.put("deviceno", serialNumbers);

            Map<String, Object> map1 = new HashMap<>();
            map1.put("appid", appid);
            map1.put("timestemp", currentTimeMillis1);
            map1.put("personnelno", userIds);
            map1.put("deviceno", serialNumbers);

            String sign2 = null;
            try {
                sign2 = FaceSignUtil.getSignContent(map1);
            } catch (IOException e) {
                e.printStackTrace();
            }
            jsonObject2.put("sign", sign2);
            String authresult = null;
            try {
                authresult = HttpClientUtil.sendPostOfJson(personAuthorization, jsonObject2.toJSONString());
            } catch (FaceException e) {
                e.printStackTrace();
            }
            JSONObject jsonObject3 = JSONObject.parseObject(authresult);

            if (jsonObject3.get("resultcode").equals("1")) {
                //说明下发成功
                return ResponseBase.success(userIds);
            } else {
                return ResponseBase.expectationFailed("添加失败，请稍后再试");
            }
        } else {
            return ResponseBase.expectationFailed("添加失败，请稍后再试");
        }

    }

    /**
     * 开闸
     *
     * @param serialNumber
     * @returngetStatus
     */
    @RequestMapping("/open")
    public ResponseBase open(@RequestParam(value = "serialNumber") String serialNumber) throws FaceException, IOException {
        JSONObject jsonObject = new JSONObject();
        long currentTimeMillis = System.currentTimeMillis();
        jsonObject.put("timestemp", currentTimeMillis);
        jsonObject.put("appid", appid);
        jsonObject.put("deviceno", serialNumber);
        JSONObject content = new JSONObject();
        content.put("Device_AppID", appid);
        content.put("Device_No", serialNumber);
        jsonObject.put("data", content);
        Map<String, Object> map = new HashMap<>();
        map.put("timestemp", currentTimeMillis);
        map.put("appid", appid);
        map.put("deviceno", serialNumber);
        map.put("data", content);
        String signContent = FaceSignUtil.getSignContent(map);
        jsonObject.put("sign", signContent);
        String result = HttpClientUtil.sendPostOfJson(personAuthorization, jsonObject.toJSONString());
        JSONObject jsonObject3 = JSONObject.parseObject(result);
        if (jsonObject3.get("resultcode").equals("1")) {
            return ResponseBase.success();
        } else {
            return ResponseBase.expectationFailed("请检查网络！");
        }
    }

    /**
     * 删除人脸
     *
     * @param serialNumbers
     * @param userId
     * @return
     */
    @RequestMapping("/delete")
    public ResponseBase delete(@RequestParam(value = "serialNumbers") String serialNumbers,
                               @RequestParam(value = "userId") String userId) throws FaceException, IOException {
        long currentTimeMillis = System.currentTimeMillis();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("appid", appid);
        jsonObject.put("timestemp", currentTimeMillis);
        jsonObject.put("personnelno", userId);
        jsonObject.put("deviceno", serialNumbers);

        Map<String, Object> map = new HashMap<>();
        map.put("appid", appid);
        map.put("timestemp", currentTimeMillis);
        map.put("personnelno", userId);
        map.put("deviceno", serialNumbers);
        String signContent = FaceSignUtil.getSignContent(map);
        jsonObject.put("sign",signContent);

        String result = HttpClientUtil.sendPostOfJson(deleteFace, jsonObject.toJSONString());
        JSONObject jsonObject3 = JSONObject.parseObject(result);
        if (jsonObject3.get("resultcode").equals("1")) {
            return ResponseBase.success();
        } else {
            return ResponseBase.expectationFailed("删除失败，请检查网络！");
        }

    }


}
