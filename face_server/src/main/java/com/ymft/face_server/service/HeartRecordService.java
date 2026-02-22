package com.ymft.face_server.service;

import com.ymft.face_server.dao.HeartRecordDao;
import com.ymft.face_server.entity.face.HeartRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/11 11:29
 */
@Slf4j
@Service
public class HeartRecordService {


    @Autowired
    private HeartRecordDao heartRecordDao;

    /**
     * 保存心跳记录
     * @param heartRecord
     * @return
     */
    public HeartRecord save(HeartRecord heartRecord){
       return heartRecordDao.save(heartRecord);
    }


    /**
     * 根据序列号查询记录
     * @param serialNumber
     * @return
     */
    public HeartRecord getBySerialNumber(String serialNumber){
        return heartRecordDao.getBySerialNumber(serialNumber);
    }

    /**
     * 查询所有人脸机
     * @return
     */
    public List<HeartRecord> findAll(){
        return heartRecordDao.findAll();
    }


}
