package com.ymkj.property.dao;

import com.ymkj.property.entity.Blacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface BlacklistDao extends JpaRepository<Blacklist, Integer>,JpaSpecificationExecutor<Blacklist> {


    /**
     * 根据身份证号码查询信息
     * @param cardId
     * @return
     */
    Blacklist getByCardId(String cardId);

}
