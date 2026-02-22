package com.ymft.face_server.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.HeartRecord;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.*;
import com.ymft.face_server.utils.FaceUtils;
import com.ymft.face_server.utils.SendFaceUtils;
import com.ymft.face_server.utils.TreadTasks;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @author zhengyue
 * @data 2019-07-11 15:00
 */
@Slf4j
@RestController
@RequestMapping("/feign")
public class FeignController {
    @Autowired
    private SendFaceUtils sendFaceUtils;
    @Autowired
    private FaceService faceService;
    @Autowired
    private TreadTasks treadTasks;
    @Autowired
    private PassengerServer passengerServer;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;
    @Autowired
    private WebMsgService webMsgService;
    @Autowired
    private HeartRecordService heartRecordService;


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
        jsonObject.put("SDate", start);
        jsonObject.put("EDate", end);
        String dateTime = jsonObject.toString();
        if (userId != null) {
            //先删除人脸
            try {
                String[] serialNumberArray = serialNumbers.split(",");
                sendFaceUtils.delFace(serialNumberArray, userId);
            } catch (Exception e) {
                log.info("第一次添加，人脸机为空，删除人脸失败");
            }
            //删除记录
            try {
                //Passenger byId = passengerServer.getById(userId);
                passengerServer.deleteByUserId(userId);
            } catch (Exception e) {
                log.info("第一次添加，人脸机为空，删除数据失败");
            }
        } else {
            userId = UUID.randomUUID().toString();
        }
        String[] serialNumberList = serialNumbers.split(",");
        SendFaceUtils.Sex mySex = FaceUtils.getSex(sex);
        ResponseBase responseBase = sendFaceUtils.addFace(serialNumberList, name, mySex, cardId, null, null, imgUrl, type, dateTime, userId);
        return responseBase;
    }

    @RequestMapping("/getAddStatus")
    public String getAddStatus(@RequestParam String userId) {
        String message = passengerServer.getById(userId).getMessage();
        return message;
    }

    /**
     * 获取状态
     *
     * @param serialNumber
     * @return
     */
    @RequestMapping(value = "/getStatus", method = RequestMethod.GET)
    public ResponseBase getStatus(@RequestParam(value = "serialNumber") String serialNumber) throws FaceException {
        sendFaceUtils.getStatus(serialNumber);
        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
        Map<String, String> map = new HashMap<>();
        if (faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
            ApplicationCompany byId = applicationCompanyService.findById(faceInfo.getAppId());
            map.put("binding", byId.getCompanyName());
        }
        if (faceInfo == null) {
            return ResponseBase.expectationFailed("找不到该人脸机");
        } else {
            return ResponseBase.success(map);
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
                               @RequestParam(value = "userId") String userId) throws FaceException {
        List<WebMsg> delete1 = webMsgService.getnewWebmsg(serialNumbers, "delete", userId);
        String[] serialNumberArray = serialNumbers.split(",");
        sendFaceUtils.delFace(serialNumberArray, userId);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        WebMsg webMsg = null;
        if (delete1 != null) {
            webMsg = delete1.get(0);
        }
        if (webMsg != null) {
            String ifSuccess = "失败";
            if (webMsg.getStatusMsg() != null) {
                ifSuccess = webMsg.getStatusMsg();
            }
            if (ifSuccess.equals("成功")) {
                return ResponseBase.success();
            } else {
                return ResponseBase.expectationFailed("删除失败，检查人脸机网络");
            }

        } else {
            return ResponseBase.expectationFailed("用户号错误");
        }

    }

    /**
     * 删除全部人脸
     *
     * @param serialNumbers
     * @return
     */
    @RequestMapping("/deleteAll")
    public ResponseBase deleteAll(@RequestParam(value = "serialNumbers") String serialNumbers) throws FaceException {
        String[] serialNumberArray = serialNumbers.split(",");
        sendFaceUtils.delFaceAll(serialNumberArray);
        return ResponseBase.success();
    }

    /**
     * 根据人脸机序列号查询心跳地址，区份新旧人脸机
     *
     * @param serialNumbers
     * @return
     */
    @RequestMapping("/getOldFaceMachine")
    public String getOldFaceMachine(@RequestParam(value = "serialNumbers") String serialNumbers) {
        HeartRecord bySerialNumber = heartRecordService.getBySerialNumber(serialNumbers);
        ResponseBase responseBase = new ResponseBase();
        if (bySerialNumber != null) {
            responseBase.setCode(201);
            return "201";
        } else {
            responseBase.setCode(202);
            return "202";
        }
    }

    /**
     * 开闸
     *
     * @param serialNumber
     * @returngetStatus
     */
    @RequestMapping("/open")
    public ResponseBase open(@RequestParam(value = "serialNumber") String serialNumber) throws FaceException {
        sendFaceUtils.openGate(serialNumber);
        return ResponseBase.success();
    }

}
