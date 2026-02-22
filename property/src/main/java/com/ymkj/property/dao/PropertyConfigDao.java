package com.ymkj.property.dao;

import com.ymkj.property.entity.PropertyConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface PropertyConfigDao extends JpaRepository<PropertyConfig, Integer>,JpaSpecificationExecutor<PropertyConfig> {

    /**
     * 根据物业id 获取物业配置信息
      * @param propertyId
     * @return
     */
    PropertyConfig findByPropertyId(Integer propertyId);


}
