package com.ymft.face_server.utils;

import com.ymft.face_server.entity.face.HeartRecord;
import com.ymft.face_server.service.FaceService;
import com.ymft.face_server.service.HeartRecordService;
import com.ymft.face_server.webscoket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/10 17:31
 */
@Slf4j
@Component
@EnableScheduling
public class FaceMachineStatus {

    @Autowired
    private FaceService faceService;

    @Autowired
    private HeartRecordService heartRecordService;

    /**
     * 后台一直执行，递归调用
     */
    @Scheduled(cron = "0 0/2 * * * ?")
    public void getStatus() {
            //进入后台任务：获取人脸机状态
            log.info("************后台任务开始****************");
            List<HeartRecord> allFaceMachine = heartRecordService.findAll();
            for (HeartRecord heartRecord : allFaceMachine) {
                Date updateAt = heartRecord.getUpdateAt();
                //判断更新时间和当前时间相差的秒数
                long a = (System.currentTimeMillis() - updateAt.getTime()) / 1000;
                //大于20秒说明该人脸机已掉线
                if (a > 75) {
                    log.info("循环处理-人脸机：" + heartRecord.getSerialNumber() + "离线");
                    //推送消息,更新人脸机状态
                    faceService.updateStatusBySerialNumber(heartRecord.getSerialNumber(), 0);
                    //删除人脸机缓存
                    WebSocketServer.remove(heartRecord.getSerialNumber());
                } else {
                    log.info("循环处理-人脸机：" + heartRecord.getSerialNumber() + "在线");
                }
            }
            log.info("后台正常运行人脸机列表:{}", WebSocketServer.faceMachineList());
            log.info("************后台任务结束****************");
            try {
                Thread.sleep(120000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
    }

}
