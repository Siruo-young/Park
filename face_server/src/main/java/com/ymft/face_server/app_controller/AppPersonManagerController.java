package com.ymft.face_server.app_controller;

import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.Passenger;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.*;
import com.ymft.face_server.utils.FaceUtils;
import com.ymft.face_server.utils.SendFaceUtils;
import io.swagger.annotations.Api;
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
 * @data 2019-08-26 14:53
 */
@Slf4j
@Api(tags = "人员管理")
@RestController
@RequestMapping("/app/person")
public class AppPersonManagerController {
    @Autowired
    private SendFaceUtils sendFaceUtils;
    @Autowired
    private FaceService faceService;
    @Autowired
    private PassengerServer passengerServer;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;
    @Autowired
    private HeartRecordService heartRecordService;
    @Autowired
    private WebMsgService webMsgService;

    /**
     * 添加人脸
     *
     * @param serialNumbers
     * @param name
     * @param sex
     * @param cardId
     * @param imgUrl
     * @return
     */
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(@RequestParam(value = "serialNumbers") String serialNumbers,
                            @RequestParam(value = "name") String name,
                            @RequestParam(value = "sex") String sex,
                            @RequestParam(value = "cardId") String cardId,
                            @RequestParam(value = "imgUrl") String imgUrl,
                            @RequestParam(value = "type") Integer type,
                            @RequestParam(value = "userId", required = false) String userId,
                            @RequestParam(value = "dateTime", required = false) String dateTime) throws FaceException {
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
        }else {
            userId = UUID.randomUUID().toString();
        }
        String[] serialNumberList = serialNumbers.split(",");
        SendFaceUtils.Sex mySex = FaceUtils.getSex(sex);
        return sendFaceUtils.addFace(serialNumberList, name, mySex, cardId, null, null, imgUrl, type, dateTime, userId);
    }

    /**
     * 获取状态
     *
     * @param serialNumber
     * @return
     */
    @RequestMapping(value = "/getStatus", method = RequestMethod.GET)
    public ResponseBase getStatus(@RequestParam(value = "serialNumber") String serialNumber) throws FaceException {
//        //sendFaceUtils.getStatus(serialNumber);
//        HeartRecord bySerialNumber = heartRecordService.getBySerialNumber(serialNumber);
//        if (bySerialNumber==null){
//            return ResponseBase.expectationFailed("找不到该人脸机或人脸机版本过低");
//        }
//        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
//        //HeartRecord bySerialNumber = heartRecordService.getBySerialNumber(serialNumber);
//        Date updateAt = bySerialNumber.getUpdateAt();
//        long a = (System.currentTimeMillis() - updateAt.getTime()) / 1000;
//        ApplicationCompany byId = null;
//        Map<String, String> map = new HashMap<>();
//        if (faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
//            byId = applicationCompanyService.findById(faceInfo.getAppId());
//            map.put("binding", byId.getCompanyName());
//        }
//        if (faceInfo==null) {
//            ResponseBase responseBase = new ResponseBase();
//            responseBase.setCode(419);
//            responseBase.setMessage("找不到该人脸机");
//            return responseBase;
//        } else if (a<75){
//            return ResponseBase.success(map);
//        }else {
//            ResponseBase responseBase = new ResponseBase();
//            responseBase.setCode(418);
//            responseBase.setMessage("人脸机已掉线");
//            return responseBase;
//        }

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
    @RequestMapping(method = RequestMethod.DELETE)
    public ResponseBase delete(@RequestParam(value = "serialNumbers") String serialNumbers,
                               @RequestParam(value = "userId") String userId) throws FaceException {
        String[] serialNumberArray = serialNumbers.split(",");
        sendFaceUtils.delFace(serialNumberArray, userId);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        List<WebMsg> delete1 = webMsgService.getnewWebmsg(serialNumbers, "delete", userId);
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
    @RequestMapping(value = "/deleteAll", method = RequestMethod.DELETE)
    public ResponseBase deleteAll(@RequestParam(value = "serialNumbers") String serialNumbers) throws FaceException {
        String[] serialNumberArray = serialNumbers.split(",");
        sendFaceUtils.delFaceAll(serialNumberArray);
        return ResponseBase.success();
    }

    /**
     * 开闸
     *
     * @param serialNumber
     * @return
     */
    @RequestMapping(value = "/open", method = RequestMethod.GET)
    public ResponseBase open(@RequestParam(value = "serialNumber") String serialNumber) throws FaceException {
        sendFaceUtils.openGate(serialNumber);
        return ResponseBase.success();
    }

}
