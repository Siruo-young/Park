package com.ymkj.property.service;

import com.ymkj.property.dao.OfficialAccountsDao;
import com.ymkj.property.entity.OfficialAccounts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: lemon
 * @Date: 2019/10/23 9:41
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class OfficialAccountsService {

    @Autowired
    private OfficialAccountsDao officialAccountsDao;


    /**
     * 根据appid查询用户信息
     *
     * @param appid
     * @return
     */
    public OfficialAccounts getByWechatAppid(String appid) {
        return officialAccountsDao.getByWechatAppid(appid);
    }

    /**
     * 根据物业查询用户信息
     *
     * @param propertyId
     * @return
     */
    public OfficialAccounts getByPropertyId(Integer propertyId) {
        return officialAccountsDao.getByPropertyId(propertyId);
    }

    /**
     * 保存物业公众号信息
     * @param officialAccounts
     * @return
     */
    public OfficialAccounts save(OfficialAccounts officialAccounts){
        return officialAccountsDao.save(officialAccounts);
    }

}
