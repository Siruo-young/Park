package com.ymkj.property.dao;

import com.ymkj.property.entity.app.RechargeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * @Author: lemon
 * @Date: 2019/9/26 9:18
 */
public interface RechargeRecordDao extends JpaRepository<RechargeRecord, Integer>, JpaSpecificationExecutor<RechargeRecord> {

    RechargeRecord getByOrderNum(String orderNum);

    @Modifying
    @Query("update RechargeRecord f set f.status=?2 where f.orderNum=?1")
    int updateStatus(String orderNum, Integer status);

}
