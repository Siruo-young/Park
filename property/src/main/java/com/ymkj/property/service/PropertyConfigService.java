package com.ymkj.property.service;

import com.ymkj.property.dao.PropertyConfigDao;
import com.ymkj.property.entity.PropertyConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhengyue
 * @data 2019-08-15 18:13
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class PropertyConfigService {
    @Autowired
    private PropertyConfigDao propertyConfigDao;

    /**
     * 根据物业id 获取物业配置
     * @param propertyId
     * @return
     */
    public PropertyConfig findByPropertyId(Integer propertyId) {
        return propertyConfigDao.findByPropertyId(propertyId);
    }


}
