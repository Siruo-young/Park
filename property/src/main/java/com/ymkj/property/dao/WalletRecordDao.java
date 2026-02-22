package com.ymkj.property.dao;

import com.ymkj.property.entity.app.WalletRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * @Author: lemon
 * @Date: 2019/9/26 10:04
 */
public interface WalletRecordDao extends JpaRepository<WalletRecord, Integer>, JpaSpecificationExecutor<WalletRecord> {

    /**
     * 更新钱包余额
     * @param userId 用户id
     * @param balance 余额
     * @return
     */
    @Modifying
    @Query("update WalletRecord f set f.balance=?2 where f.userId=?1")
    int updateBanlance(Integer userId, Integer balance);

    /**
     * 更新钱包余额
     * @param orderNum 用户id
     * @param status 状态
     * @return
     */
    @Modifying
    @Query("update WalletRecord f set f.status=?2 where f.orderNum=?1")
    int updateByOrOrderNum(String orderNum, Integer status);

    /**
     * 根据用户id查询用户钱包
     * @param userId
     * @return
     */
    WalletRecord getByUserIdAndStatus(Integer userId,Integer status);

    WalletRecord getByOrderNum(String orderNum);

}
