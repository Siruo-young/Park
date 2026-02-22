package com.ymft.face_server.dao;

import com.ymft.face_server.entity.face.FaceInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhengyue
 * @data 2019-07-01 18:26
 */
public interface FaceServiceDao extends JpaRepository<FaceInfo, Integer>,JpaSpecificationExecutor<FaceInfo> {

    FaceInfo getBySerialNumber(String serialNumber);

    @Transactional
    @Modifying
    @Query("update FaceInfo f set f.status=?2 where f.serialNumber=?1")
    int updateStatusBySerialNumber(String serialNumber, Integer status);

    @Transactional
    @Modifying
    @Query("update FaceInfo f set f.appId=?2 where f.serialNumber=?1")
    int updateAppIdBySerialNumber(String serialNumber, Integer appId);
}
