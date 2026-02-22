package com.ymft.face_server.utils;

import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.HeartRecord;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.feign_client.PropertyConnection;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.service.FaceService;
import com.ymft.face_server.service.HeartRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: lemon
 * @Date: 2019/11/26 14:33
 */
@Slf4j
@Component
public class PushProperty {

    @Autowired
    private PropertyConnection propertyConnection;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;
    @Autowired
    private FaceService faceService;
    @Autowired
    private HeartRecordService heartRecordService;


    //推送给物业服务
    @Async
    public void sendToProperty(String record) {
        propertyConnection.saveRecord(record);
    }

    @Async
    public void sendNewToProperty(String record) {
        propertyConnection.newSaveRecord(record);
    }

    //推送给大屏
    @Async
    public void sendToScreen(Map<String, Object> map) {
        String serialNumber = (String) map.get("serialNumber");
        String propertyName = propertyConnection.getPropertyDetail(serialNumber);
        HeartRecord bySerialNumber = heartRecordService.getBySerialNumber(serialNumber);
        if (propertyName.equals("其他")) {

            if (bySerialNumber == null) {
                propertyName = "新人脸机";
            } else {
                FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
                Integer appId = faceInfo.getAppId();
                if (appId != null) {
                    ApplicationCompany byId = applicationCompanyService.findById(appId);
                    propertyName = byId.getCompanyName();
                }
            }
        }
        map.put("PropertyName", propertyName);
        map.put("direction",1);
        try {
            HttpUtils.sendPost("http://daping.ymqct.com:8015/person", map);
        } catch (FaceException e) {
            e.printStackTrace();
        }
    }

}
