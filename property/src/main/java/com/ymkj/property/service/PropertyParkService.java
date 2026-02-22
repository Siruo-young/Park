package com.ymkj.property.service;

import com.ymkj.property.dao.PropertyParkDao;
import com.ymkj.property.entity.PropertyPark;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2020/2/24 16:27
 */
@Service
@Transactional
public class PropertyParkService {

    @Autowired
    private PropertyParkDao propertyParkDao;

    /**
     * 通过物业id查询停车场
     *
     * @param propertyId
     * @return
     */
    public List<PropertyPark> getByPropertyId(Integer propertyId) {
        return propertyParkDao.getByPropertyId(propertyId);
    }

    /**
     * 通过车场id查询车场
     *
     * @param parkingId
     * @return
     */
    public PropertyPark getByParkingId(String parkingId) {
        return propertyParkDao.getByParkId(parkingId);
    }

    /**
     * 保存车场信息
     *
     * @param propertyPark
     * @return
     */
    public PropertyPark save(PropertyPark propertyPark) {
        return propertyParkDao.save(propertyPark);
    }

    /**
     * 删除车场信息
     *
     * @return
     */
    public void delete(Integer id) {
        propertyParkDao.deleteById(id);
    }

}
