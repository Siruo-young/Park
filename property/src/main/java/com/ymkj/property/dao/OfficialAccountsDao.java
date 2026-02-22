package com.ymkj.property.dao;

import com.ymkj.property.entity.OfficialAccounts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: lemon
 * @Date: 2019/10/23 9:40
 */
public interface OfficialAccountsDao extends JpaRepository<OfficialAccounts, Integer>, JpaSpecificationExecutor<OfficialAccounts> {


    /**
     *根据appid查询用户信息
     * @param appid
     * @return
     */
    OfficialAccounts getByWechatAppid(String appid);

    /**
     *根据物业查询用户信息
     * @param propertyId
     * @return
     */
    OfficialAccounts getByPropertyId(Integer propertyId);


}
