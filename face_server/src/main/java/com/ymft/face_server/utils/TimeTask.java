package com.ymft.face_server.utils;


import com.ymft.face_server.webscoket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@EnableScheduling
public class TimeTask {
    @Autowired
    private SendFaceUtils sendFaceUtils;
    //每分钟执行一次
    //@Scheduled(cron = "0/59 * * * * ?")
    public void test() {
        log.info("*********   定时任务执行   **************");
        ConcurrentHashMap<String, WebSocketServer> webSocketSet = WebSocketServer.getWebSocketSet();
        for (String s : webSocketSet.keySet()) {
            try {
                sendFaceUtils.getStatus(s);
                log.info(s + "人脸机工作正常");
            } catch (Exception e) {
                //e.printStackTrace();
                log.info("人脸机：" + s + "通讯异常");
            } finally {
                continue;
            }
        }
        log.info("/n 定时任务完成.......");
    }

}
