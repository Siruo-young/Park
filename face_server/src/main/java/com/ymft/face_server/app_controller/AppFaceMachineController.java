package com.ymft.face_server.app_controller;

import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.service.FaceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-23 15:25
 */
@Slf4j
@Api(tags = "人脸机管理")
@RestController
@RequestMapping("/app/face_machine")
public class AppFaceMachineController {
    @Autowired
    private FaceService faceService;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;

    /**
     * 绑定人脸机
     *
     * @param request
     * @param serialNumber
     * @return
     */
    @ApiOperation(value = "绑定人脸机")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestParam String serialNumber) {
        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
        if (faceInfo == null) {
            log.info("人脸机未连接！请将人脸机接入网络");
            return ResponseBase.expectationFailed("人脸机未连接！请将人脸机接入网络");
        }
        //人脸机已绑定
        if (faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
            ApplicationCompany company = applicationCompanyService.findById(faceInfo.getAppId());
            log.info("人脸机已被[" + company.getCompanyName() + "]添加");
            return ResponseBase.expectationFailed("人脸机已被[" + company.getCompanyName() + "]添加");
        }
        //人脸机未绑定
        if (faceInfo.getAppId() == null || faceInfo.getAppId() == 0) {
            Integer appId = (Integer) request.getAttribute("appId");
            faceService.updateAppIdBySerialNumber(serialNumber, appId);
            return ResponseBase.success(faceInfo);
        } else {
            return ResponseBase.expectationFailed("人脸机已被添加");
        }

    }

    /**
     * 取消绑定
     *
     * @param request
     * @param serialNumber
     * @return
     */
    @ApiOperation(value = "取消绑定")
    @RequestMapping(method = RequestMethod.DELETE)
    public ResponseBase remove(HttpServletRequest request, @RequestParam String serialNumber) {
        String phone = request.getHeader("phone");
        log.info(phone + ":取消绑定");
        faceService.updateAppIdBySerialNumber(serialNumber, 0);
        return ResponseBase.success();
    }

    @ApiOperation(value = "查看绑定人脸机列表")
    @RequestMapping("/getFachineStatus")
    public ResponseBase getStatus(@RequestParam String serialNumber) {
        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
        ApplicationCompany company = null;
        if (faceInfo != null) {
            company = applicationCompanyService.findById(faceInfo.getAppId());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("faceInfo", faceInfo);
        map.put("company", company);
        return ResponseBase.success(map);
    }


}
