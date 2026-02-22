package com.ymft.face_server.service;

import com.ymft.face_server.dao.RecordDao;
import com.ymft.face_server.entity.face.Record;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhengyue
 * @data 2019-07-10 13:22
 */
@Slf4j
@Service
public class RecordService {

    @Autowired
    private RecordDao recordDao;

    /**
     * 添加通行记录
     *
     * @param record
     */
    public void addRecord(Record record) {
        recordDao.save(record);
    }


}
