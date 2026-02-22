package com.ymkj.property.dao;

import com.ymkj.property.entity.CheckClass;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/24 14:33
 */
public interface CheckClassDao extends JpaRepository<CheckClass, Integer>, JpaSpecificationExecutor<CheckClass> {

    List<CheckClass> getByPropertyId(Integer propertyId, Pageable pageable);

    CheckClass getById(Integer checkClassId);

}
