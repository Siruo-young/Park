package com.ymkj.property.service;

import com.ymkj.property.dao.WalletRecordDao;
import com.ymkj.property.entity.app.WalletRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: lemon
 * @Date: 2019/9/26 10:08
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class WalletRecordService {

    @Autowired
    private WalletRecordDao walletRecordDao;

    public int updateBanlance(Integer userId, Integer balance) {
        return walletRecordDao.updateBanlance(userId, balance);
    }

    public WalletRecord getByUserId(Integer userId) {
        return walletRecordDao.getByUserIdAndStatus(userId,2);
    }

    public WalletRecord saveWallet(WalletRecord walletRecord) {
        return walletRecordDao.save(walletRecord);
    }

    public WalletRecord getByOrderNum(String orderNum) {
        return walletRecordDao.getByOrderNum(orderNum);
    }

    public int updateByOrOrderNum(String orderNum, Integer status) {
        return walletRecordDao.updateByOrOrderNum(orderNum, status);
    }

}
