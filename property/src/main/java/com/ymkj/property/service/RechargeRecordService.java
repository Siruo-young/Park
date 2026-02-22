package com.ymkj.property.service;

import com.ymkj.property.dao.RechargeRecordDao;
import com.ymkj.property.entity.app.RechargeRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: lemon
 * @Date: 2019/9/26 9:28
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class RechargeRecordService {
    @Autowired
    private RechargeRecordDao rechargeRecordDao;

    /**
     * 保存订单信息
     *
     * @param rechargeRecord
     * @return
     */
    public RechargeRecord save(RechargeRecord rechargeRecord) {
        return rechargeRecordDao.save(rechargeRecord);
    }

    /**
     * 根据订单编号查询订单记录
     *
     * @param orderNum
     * @return
     */
    public RechargeRecord getByOrderNum(String orderNum) {
        return rechargeRecordDao.getByOrderNum(orderNum);
    }

    /**
     * 更新订单信息
     * @param orderNum
     * @param status
     * @return
     */
    public int updateStatus(String orderNum, Integer status) {
       return rechargeRecordDao.updateStatus(orderNum,status);
    }

}
