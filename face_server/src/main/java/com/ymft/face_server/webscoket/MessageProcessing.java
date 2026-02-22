package com.ymft.face_server.webscoket;

import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.face.HeartRecord;
import com.ymft.face_server.entity.face.Record;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.*;
import com.ymft.face_server.utils.FaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-05 9:57
 */
@Slf4j
@Component
public class MessageProcessing {
    @Autowired
    private WebMsgService webMsgService;
    @Autowired
    private FaceService faceService;
    @Autowired
    private PassengerServer passengerServer;
    @Autowired
    private RecordService recordService;
    @Autowired
    private HeartRecordService heartRecordService;


    /**
     * 对信息进行处理
     *
     * @param serialNumber
     * @param message
     */
    public void messageProcessing(String serialNumber, String message) throws FaceException {
        JSONObject jsonObject = JSONObject.parseObject(message);
        Integer msgID = jsonObject.getInteger("MsgID");
        Integer code = jsonObject.getInteger("Code");
        String action = jsonObject.getString("Action");
        String data = jsonObject.getString("Data");
        String error = jsonObject.getString("Error");
        messageProcessing(serialNumber, code, msgID, action, data, error);
    }

    /**
     * 对信息进行处理
     *
     * @param serialNumber
     * @param code
     * @param msgID
     * @param action
     * @param data
     * @param error
     */
    public void messageProcessing(String serialNumber, Integer code, Integer msgID, String action, String data, String error) throws FaceException {
        if (action.equals("heartbeat")) {
            //log.info("收到人脸机:" + serialNumber + "消息," + action);
            WebMsg webMsg = new WebMsg();
            webMsg.setAction("heartbeat");
            JSONObject users = new JSONObject();
            users.put("Result", "true");
            webMsg.setData(users);
            webMsg.setId((int) (Math.random() * 900 + 100));
            //保存或更新心跳消息
            HeartRecord bySerialNumber = heartRecordService.getBySerialNumber(serialNumber);
            if (bySerialNumber==null){
                HeartRecord heartRecord = new HeartRecord();
                heartRecord.setSerialNumber(serialNumber);
                heartRecord.setUpdateAt(new Date());
                heartRecordService.save(heartRecord);
            }else {
                bySerialNumber.setUpdateAt(new Date());
                heartRecordService.save(bySerialNumber);
            }
            try {
                WebSocketServer.sendInfo(serialNumber, webMsg);
                return;
            } catch (IOException e) {
                log.error("往"+serialNumber+"人脸机，发送数据失败！"+e.getMessage());
            }
        }
        if (MsgType.record.name().equalsIgnoreCase(action)) {
            JSONObject json = JSONObject.parseObject(data);
            Record record = FaceUtils.getRecord(json);
            recordService.addRecord(record);
            try {
                WebSocketServer.sendInfo(serialNumber, new WebMsg());
            } catch (IOException e) {
                log.error("往"+serialNumber+"人脸机，发送数据失败！"+e.getMessage());
            }
        } else if (code != null && code == 1000) {
            WebMsg webMsg = webMsgService.getWebMsg(msgID);
            webMsg.setStatus(2);
            webMsg.setStatusMsg("成功");
            webMsgService.save(webMsg);
            dataProcessing(action, data);
        } else {
            WebMsg webMsg = webMsgService.getWebMsg(msgID);
            webMsg.setStatus(4);
            webMsg.setStatusMsg(error);
            webMsgService.save(webMsg);
        }
    }

    /**
     * 对数据进行处理
     *
     * @param action
     * @param data
     */
    public void dataProcessing(String action, String data) {

        if (MsgType.regist.name().equalsIgnoreCase(action)) {
            FaceInfo faceInfo = JSONObject.parseObject(data, FaceInfo.class);
            faceService.save(faceInfo);
        } else if (MsgType.add.name().equalsIgnoreCase(action)) {
            JSONObject json = JSONObject.parseObject(data);
            passengerServer.passengerConfirm(json.getString("UserID"),
                    json.getBooleanValue("Result"), json.getString("Msg"));
        } else if (MsgType.delete.name().equalsIgnoreCase(action)) {
            JSONObject json = JSONObject.parseObject(data);
            passengerServer.deletePassenger(json.getString("UserID"), json.getBoolean("Result"), json.getString("Msg"));
        } else if (MsgType.deleteAll.name().equalsIgnoreCase(action)) {
            log.info("删除人脸机信息成功");
        } else if (MsgType.settings.name().equalsIgnoreCase(action)) {

        } else if (MsgType.record.name().equalsIgnoreCase(action)) {
            JSONObject json = JSONObject.parseObject(data);
            Record record = FaceUtils.getRecord(json);
            recordService.addRecord(record);
        } else if (MsgType.open.name().equalsIgnoreCase(action)) {
            log.info("开闸成功！");
        } else {
            log.warn("非法的action：" + action);
        }
    }


}
