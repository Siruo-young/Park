package com.ymft.face_server.dao;

import com.ymft.face_server.entity.face.PushRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: lemon
 * @Date: 2019/10/10 15:43
 */
public interface PushRecordDao extends JpaRepository<PushRecord, Integer>, JpaSpecificationExecutor<PushRecord> {
}
