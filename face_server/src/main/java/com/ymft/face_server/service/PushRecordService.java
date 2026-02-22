package com.ymft.face_server.service;

import com.ymft.face_server.dao.PushRecordDao;
import com.ymft.face_server.entity.face.PushRecord;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

/**
 * @Author: lemon
 * @Date: 2019/10/10 15:44
 */
@Slf4j
@Service
public class PushRecordService {

    @Autowired
    private PushRecordDao pushRecordDao;

    /**
     * 保存推送记录
     * @param pushRecord
     * @return
     */
    public PushRecord save(PushRecord pushRecord){
        return pushRecordDao.save(pushRecord);
    }


    private Logger logger = LoggerFactory.getLogger(getClass());

    private final int totalNum = 100000;

    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000L, multiplier = 1.5))
    public int minGoodsnum(int num) throws Exception {
        logger.info("减库存开始" + LocalTime.now());
        try {
            int i = 1 / 0;
        } catch (Exception e) {
            logger.error("illegal");
        }
        if (num <= 0) {
            throw new IllegalArgumentException("数量不对");
        }
        logger.info("减库存执行结束" + LocalTime.now());
        return totalNum - num;
    }

}
