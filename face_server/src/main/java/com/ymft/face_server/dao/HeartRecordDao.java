package com.ymft.face_server.dao;

import com.ymft.face_server.entity.face.HeartRecord;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/11 11:28
 */
public interface HeartRecordDao extends JpaRepository<HeartRecord, Integer>, JpaSpecificationExecutor<HeartRecord> {

    HeartRecord getBySerialNumber(String serialNumber);

    @Query("select h from HeartRecord h")
    List<HeartRecord> findTotal();


}
