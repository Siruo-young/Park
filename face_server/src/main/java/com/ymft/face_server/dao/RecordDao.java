package com.ymft.face_server.dao;

import com.ymft.face_server.entity.face.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-07-10 13:21
 */
public interface RecordDao extends JpaRepository<Record, Integer>,JpaSpecificationExecutor<Record> {
}
