package com.ymkj.property.utils;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.FaceException;
import com.ymkj.property.utils.faceUtil.HttpTool;
import com.ymkj.property.utils.faceUtil.MD5;
import com.ymkj.property.utils.faceUtil.Untils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: lemon
 * @Date: 2020/2/25 9:21
 */
@Component
@Slf4j
public class FaceNewSendUtil {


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
    //@Value("${custom.newface.appid}")
    private String appid = "mj564674071ffe6929";
    //人员授权
    @Value("${custom.newface.personAuthorization}")
    private String personAuthorization;
    //删除人员
    @Value("${custom.newface.deleteFace}")
    private String deleteFace;


    //人脸机开发秘钥
    private static String key = "134a2673dddb4f0b902bf0d1a4039429";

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
    public ResponseBase add(String serialNumbers,
                            String name,
                            String sex,
                            String cardId,
                            String start,
                            String end,
                            String imgUrl,
                            Integer type,
                            String userId) throws FaceException {

        JSONObject jsonObject = new JSONObject();
        long currentTimeMillis = System.currentTimeMillis();

        String sexx = "2";
        if (sex.equals("男")) {
            sexx = "1";
        }
        jsonObject.put("appid", appid);
        jsonObject.put("timestemp", currentTimeMillis);
        //生成人员编号
        String userIds = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        JSONObject content = new JSONObject();
        content.put("Personnel_Name", name);
        content.put("Personnel_No", userIds);
        content.put("Personnel_IDCard", cardId);
        content.put("Personnel_GroupName", "研发组");
        content.put("Personnel_Status", 2);
        content.put("Personnel_Type", 1);
        content.put("Personnel_Sex", sexx);
        content.put("Personnel_StartDate", start);
        content.put("Personnel_EffDate", end);
        content.put("Personnel_Enable", 1);

        String urlBase64 = null;
        try {
            urlBase64 = UrlToBase64.encodeImageToBase64(new URL(imgUrl));
        } catch (Exception e) {
            e.printStackTrace();
        }
        String encode = null;
        try {
            encode = URLEncoder.encode(urlBase64, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        content.put("Personnel_Photo", encode);
        jsonObject.put("data", content.toJSONString());
        Map<String, String> map = new HashMap<>();
        map.put("appid", appid);
        map.put("timestemp", String.valueOf(currentTimeMillis));
        map.put("data", content.toJSONString());
        String linkString = Untils.createLinkString(map) + "&key=" + key;
        String ened = MD5.md5(linkString).toUpperCase();
        jsonObject.put("sign", ened);
        log.info("签名:" + ened);
        log.info("排序后的值：" + linkString);
        log.info("请求数据：" + jsonObject.toJSONString());
        String addresult = HttpTool.doPost("http://dooropenapi.ymiot.net/Api/Personnel/insert.do", jsonObject.toJSONString());
        log.info("新增人员结果：" + addresult);
        //进行人员授权操作
        JSONObject addPersonResult = JSONObject.parseObject(addresult);
        String code = (String) addPersonResult.get("code");
        if (code.equals("1")) {
            //新增成功，开始执行授权逻辑
            JSONObject jsonObjectAuth = new JSONObject();
            jsonObjectAuth.put("appid", appid);
            jsonObjectAuth.put("timestemp", currentTimeMillis);
            jsonObjectAuth.put("personnelno", userIds);
            jsonObjectAuth.put("deviceno", serialNumbers);
            Map<String, String> mapAuth = new HashMap<>();
            mapAuth.put("appid", appid);
            mapAuth.put("timestemp", String.valueOf(currentTimeMillis));
            mapAuth.put("personnelno", userIds);
            mapAuth.put("deviceno", serialNumbers);
            String linkStringAuth = Untils.createLinkString(mapAuth) + "&key=" + key;
            String enedAuth = MD5.md5(linkStringAuth).toUpperCase();
            jsonObjectAuth.put("sign", enedAuth);
            String addresultAuth = HttpTool.doPost("http://dooropenapi.ymiot.net/Api/Personnel/auth.do", jsonObjectAuth.toJSONString());

            JSONObject authResult = JSONObject.parseObject(addresultAuth);
            String code1 = (String) authResult.get("code");
            if (code1.equals("1")) {
                ResponseBase responseBase = new ResponseBase();
                responseBase.setCode(200);
                responseBase.setMessage(userIds);
                return responseBase;
            } else {
                return ResponseBase.expectationFailed("添加失败");
            }
        } else {
            //添加失败
            return ResponseBase.expectationFailed("添加失败");
        }
    }

    /**
     * 删除员工
     */
    public ResponseBase deletePerson(String deviceNo, String personNo) {
        //先删除人员授权
        JSONObject jsonObjectAuth = new JSONObject();
        jsonObjectAuth.put("appid", appid);
        jsonObjectAuth.put("timestemp", String.valueOf(System.currentTimeMillis()));
        jsonObjectAuth.put("personnelno", personNo);
        jsonObjectAuth.put("deviceno", deviceNo);
        Map<String, String> mapAuth = new HashMap<>();
        mapAuth.put("appid", appid);
        mapAuth.put("timestemp", String.valueOf(System.currentTimeMillis()));
        mapAuth.put("personnelno", personNo);
        mapAuth.put("deviceno", deviceNo);
        String linkString = Untils.createLinkString(mapAuth) + "&key=" + key;
        String ened = MD5.md5(linkString).toUpperCase();
        jsonObjectAuth.put("sign", ened);
        String addresult = HttpTool.doPost("http://dooropenapi.ymiot.net/Api/Personnel/deleteauth.do", jsonObjectAuth.toJSONString());
        JSONObject authResult = JSONObject.parseObject(addresult);
        String code1 = (String) authResult.get("code");
        if (code1.equals("1")) {
            //删除成功，则删除人员列表
            JSONObject deletePerson = new JSONObject();
            deletePerson.put("appid", appid);
            deletePerson.put("timestemp", String.valueOf(System.currentTimeMillis()));
            deletePerson.put("personnelno", personNo);
            Map<String, String> deleteMap = new HashMap<>();
            deleteMap.put("appid", appid);
            deleteMap.put("timestemp", String.valueOf(System.currentTimeMillis()));
            deleteMap.put("personnelno", personNo);
            String deletelinkString = Untils.createLinkString(mapAuth) + "&key=" + key;
            String deleteSign = MD5.md5(deletelinkString).toUpperCase();
            deletePerson.put("sign", deleteSign);
            System.out.println(jsonObjectAuth.toJSONString());
            String deleteResult = HttpTool.doPost("http://dooropenapi.ymiot.net/Api/Personnel/delete.do", jsonObjectAuth.toJSONString());
            JSONObject delete = JSONObject.parseObject(deleteResult);
            String deleteCode = (String) delete.get("code");
            if (deleteCode.equals("1")) {
                return ResponseBase.success();
            } else {
                return ResponseBase.expectationFailed("编辑失败，请稍后再试");
            }
        } else {
            //删除失败
            return ResponseBase.expectationFailed("编辑失败，请稍后再试");
        }
    }


    //测试添加人脸
    @Test
    public void testAdd() {
        ResponseBase adda = null;
        try {
            adda = add("200226097102C", "班班", "男", "110956199905052625",
                    "2019-01-07 00:00:00", "2021-01-07 00:00:00",
                    "http://47.99.205.18:9001/img/8aa47fbf-02bb-42e2-83be-362346a90ca1.jpg", null, null);
            System.out.println(adda.getMessage());
            System.out.println(adda.getCode());
        } catch (FaceException e) {
            System.out.println("添加错误");
        }

    }

    /**
     * 开闸
     *
     * @param serialNumber
     * @returngetStatus
     */
    public ResponseBase open(String serialNumber) throws FaceException, IOException {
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
    public ResponseBase delete(String serialNumbers, String userId) throws FaceException, IOException {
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
        jsonObject.put("sign", signContent);

        String result = HttpClientUtil.sendPostOfJson(deleteFace, jsonObject.toJSONString());
        JSONObject jsonObject3 = JSONObject.parseObject(result);
        if (jsonObject3.get("resultcode").equals("1")) {
            return ResponseBase.success();
        } else {
            return ResponseBase.expectationFailed("删除失败，请检查网络！");
        }

    }


}
