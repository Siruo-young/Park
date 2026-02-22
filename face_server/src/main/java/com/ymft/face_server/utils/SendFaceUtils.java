package com.ymft.face_server.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.face.Passenger;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.PassengerServer;
import com.ymft.face_server.service.WebMsgService;
import com.ymft.face_server.webscoket.MsgType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author zhengyue
 * @data 2019-07-02 16:23
 */
@Component
public class SendFaceUtils {

    public static String faceFormat = "yyyy/MM/dd HH:mm:ss";

    public enum Sex {
        man, woman;
    }
    @Autowired
    private PassengerServer passengerServer;
    @Autowired
    private WebMsgService webMsgService;

    /**
     * 添加白名单
     * @return
     */
    public ResponseBase addWhiteList(String[] serialNumbers, String name, Sex sex, String cardId, Date start, Date end, String imgUrl) {
        return addFace(serialNumbers, name, sex, cardId, start, end, imgUrl, 1,null,null);
    }

    /**
     * 添加黑名单
     * @return
     */
    public ResponseBase addBlacklist(String[] serialNumbers, String name, Sex sex, String cardId, Date start, Date end, String imgUrl) {
        return addFace(serialNumbers, name, sex, cardId, start, end, imgUrl, 2,null,null);
    }

    /**
     * 添加人脸信息
     * @return
     */
    public ResponseBase addFace(String[] serialNumbers, String name, Sex sex, String cardId, Date start, Date end, String imgUrl, Integer type,String dataTime,String userId) {
        String uuid = null;
        if (userId!=null){
            uuid = userId;
        }else {
            uuid = UUID.randomUUID().toString();
        }
//        String startTime = DateUtils.dateFormat(start, faceFormat);
//        String endTime = DateUtils.dateFormat(end, faceFormat);
//        String validityTime = startTime + "-" + endTime;
        Passenger passenger = new Passenger();
        passenger.setSex(sex.name());
        passenger.setName(name);
        passenger.setCardId(cardId);
        passenger.setPhoto(imgUrl);
        passenger.setType(type);
        passenger.setUserId(uuid);
        try {
            return passengerServer.savePassenger(serialNumbers, passenger,dataTime);
        } catch (FaceException e) {
            return ResponseBase.expectationFailed(e.getMessage());
        }
    }

    /**
     * 删除人脸信息
     * @return
     */
    public void delFace(String[] serialNumbers, String userId) throws FaceException {
        for (String serialNumber: serialNumbers) {
            WebMsg webMsg = new WebMsg();
            webMsg.setAction(MsgType.delete.name());
            webMsg.setStatus(0);
            webMsg.setCreateTime(new Date());
            webMsg.setSerialNumber(serialNumber);
            JSONArray data = new JSONArray();
            JSONObject users = new JSONObject();
            users.put("UserID", userId);
            data.add(users);
            webMsg.setData(data);
            webMsgService.saveAndSendMsg(webMsg);
        }
    }

    /**
     * 删除所有人脸信息
     * @return
     */
    public void delFaceAll(String[] serialNumbers) throws FaceException {
        for (String serialNumber: serialNumbers) {
            WebMsg webMsg = new WebMsg();
            webMsg.setAction(MsgType.deleteAll.name());
            webMsg.setStatus(0);
            webMsg.setCreateTime(new Date());
            webMsg.setSerialNumber(serialNumber);
            webMsgService.saveAndSendMsg(webMsg);
        }
    }

    /**
     * 检查人脸机在线状态
     * @return
     */
    public void getStatus(String serialNumber) throws FaceException {
        WebMsg webMsg = new WebMsg();
        webMsg.setAction(MsgType.regist.name());
        webMsg.setCreateTime(new Date());
        webMsg.setSerialNumber(serialNumber);
        webMsg.setStatus(1);
        webMsgService.saveAndSendMsg(webMsg);
    }

    /**
     * 发送开闸信息
     * @return
     */
    public void openGate(String serialNumber) throws FaceException {
        WebMsg webMsg = new WebMsg();
        webMsg.setAction(MsgType.open.name());
        webMsg.setStatus(0);
        webMsg.setCreateTime(new Date());
        webMsg.setSerialNumber(serialNumber);
        webMsgService.saveAndSendMsg(webMsg);
    }


}
