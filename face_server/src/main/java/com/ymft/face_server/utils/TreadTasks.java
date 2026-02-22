package com.ymft.face_server.utils;

import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.Record;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.service.FaceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Slf4j
@Component
public class TreadTasks {


    @Autowired
    private FaceMachineStatus faceMachineStatus;

    @Autowired
    private FaceService faceService;

    @Autowired
    private ApplicationCompanyService applicationCompanyService;

    @Async
    public void push(String serialNumber, Record record) {
        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
        if (faceInfo != null && faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
            log.info("推送消息：" + record.getId());
            ApplicationCompany company = applicationCompanyService.findById(faceInfo.getAppId());
            AppPushUtils.pushRecord(company, record);
        }
    }



}
