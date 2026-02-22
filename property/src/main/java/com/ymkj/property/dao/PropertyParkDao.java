package com.ymkj.property.dao;

import com.ymkj.property.entity.PropertyPark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2020/2/24 16:25
 */
public interface PropertyParkDao extends JpaRepository<PropertyPark, Integer>, JpaSpecificationExecutor<PropertyPark> {

    List<PropertyPark> getByPropertyId(Integer propertyId);

    PropertyPark getByParkId(String parkId);


}
