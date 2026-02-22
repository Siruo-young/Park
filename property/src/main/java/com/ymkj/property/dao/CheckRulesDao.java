package com.ymkj.property.dao;

import com.ymkj.property.entity.CheckRules;
import com.ymkj.property.entity.FaceMachine;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/24 14:35
 */
public interface CheckRulesDao extends JpaRepository<CheckRules, Integer>, JpaSpecificationExecutor<CheckRules> {

    List<CheckRules> getByPropertyId(Integer propertyId, Pageable pageable);

    void deleteById(Integer id);

    CheckRules getById(Integer id);

}
