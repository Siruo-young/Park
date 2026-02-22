package com.ymft.face_server.webscoket;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.service.FaceService;
import com.ymft.face_server.service.WebMsgService;
import com.ymft.face_server.utils.AMQComponent;
import com.ymft.face_server.utils.TreadTasks;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * @author zhengyue
 * @data 2019-07-04 10:36
 */
@Slf4j
@Component
@ServerEndpoint("/websocket/{param}")
public class WebSocketServer {
    private static WebMsgService webMsgService;
    private static FaceService faceService;
    private static MessageProcessing messageProcessing;

    @Autowired
    public void setWebMsgService(WebMsgService webMsgService) {
        this.webMsgService = webMsgService;
    }
    @Autowired
    public void setFaceService(FaceService faceService) {
        this.faceService = faceService;
    }
    @Autowired
    public void setMessageProcessing(MessageProcessing messageProcessing) {
        this.messageProcessing = messageProcessing;
    }

    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static  int onlineCount = 0;

    public static CopyOnWriteArraySet<WebSocketServer> getSchdulingWebSocketSet() {
        return schdulingWebSocketSet;
    }

    public static ConcurrentHashMap<String, WebSocketServer> getWebSocketSet() {
        return webSocketSet;
    }

    /**
     * concurrent包的线程安全Map，用来存放每个客户端对应的MyWebSocket对象。
     */
    private static ConcurrentHashMap<String, WebSocketServer> webSocketSet = new ConcurrentHashMap<String, WebSocketServer>();
    //用于定时任务
    private static CopyOnWriteArraySet<WebSocketServer> schdulingWebSocketSet = new CopyOnWriteArraySet<WebSocketServer>();

    public static void remove(String serialNumber){
        webSocketSet.remove(serialNumber);
    }

    public static String faceMachineList(){
        String faceList = "";
        for (String s : webSocketSet.keySet()) {
            faceList += s + ";";
        }
        return faceList;
    }

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;

    /**
     * 当前人脸机序列号
     */
    private String serialNumber;

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam(value = "param") String serialNumber) {
        log.info("连接建立成功调用的方法");
        this.serialNumber = serialNumber;
        this.session = session;
        webSocketSet.put(serialNumber, this);
        schdulingWebSocketSet.add(this);
        addOnlineCount();         //在线数加1
        log.info("有连接接入serialNumber：" + serialNumber);
        FaceInfo faceInfo = faceService.getFaceInfo(serialNumber);
        if (faceInfo == null) {//若数据库中无此人脸机信息发送消息进行初始化
            initFace(serialNumber);
        } else {
            faceService.updateStatusBySerialNumber(serialNumber, 1);
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        log.info(serialNumber+"已断开");
        faceService.updateStatusBySerialNumber(serialNumber, 0);
        webSocketSet.remove(serialNumber);
        schdulingWebSocketSet.remove(this);
        subOnlineCount();           //在线数减1
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) throws FaceException, IOException {
        log.info("接受到人脸机" + serialNumber + "的消息：" + message);
        messageProcessing.messageProcessing(serialNumber, message);
    }
    /**
     * 发生错误
     * @param session
     * @param error
     */
    @OnError
    public void onError(Session session, Throwable error) {
//        faceService.updateStatusBySerialNumber(serialNumber, 0);
//        webSocketSet.remove(serialNumber);
//        schdulingWebSocketSet.remove(this);
        log.error(serialNumber + "人脸机webscoket连接报错:" + error);
    }

    /**
     * 服务器推送消息
     */
    public void sendMessage(WebMsg message) throws IOException {
        this.session.getBasicRemote().sendText(JSONObject.toJSONString(message),true);
    }

        /**
         * 向指定人脸机发送消息
         */
    public static void sendInfo(String serialNumber, WebMsg message) throws IOException, FaceException {
        if (message.getAction()!="heartbeat"){
            log.info("websocket向指定人脸机:"+serialNumber+"发送消息:"+message.toString());
        }

        WebSocketServer server = webSocketSet.get(serialNumber);
        if (server == null) {
            faceService.updateStatusBySerialNumber(serialNumber, 0);
            throw new FaceException(418, "人脸机已掉线！");
        }
        try {
            server.sendMessage(message);
        } catch (Exception e) {
            webSocketSet.remove(serialNumber);
            schdulingWebSocketSet.remove(serialNumber);
            faceService.updateStatusBySerialNumber(serialNumber, 0);
            throw new FaceException(418, "人脸机已掉线！");
        }
    }

    /**
     * 返回当前在线数量
     * @return
     */
    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    /**
     * 增加当前在线数量
     */
    public static synchronized void addOnlineCount() {
        WebSocketServer.onlineCount++;
    }

    /**
     * 减少当前在线数量
     */
    public static synchronized void subOnlineCount() {
        WebSocketServer.onlineCount--;
    }

    /**
     * 发送初始化信息到人脸机
     * @param serialNumber
     */
    public void initFace(String serialNumber) {
        WebMsg webMsg = new WebMsg();
        webMsg.setAction(MsgType.regist.name());
        webMsg.setCreateTime(new Date());
        webMsg.setSerialNumber(serialNumber);
        webMsg.setStatus(1);
        WebMsg webMessage = webMsgService.save(webMsg);
        try {
            sendMessage(webMessage);
        } catch (IOException e) {
            log.error("发送webMessage失败" + e);
            webMessage.setStatus(3);
            webMsgService.save(webMessage);
        }
    }



}
