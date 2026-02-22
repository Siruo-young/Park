package com.ymkj.property.dao;

import com.ymkj.property.entity.Authorize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: banban
 * @Date: 2019/8/28 16:43
 */
public interface AuthorizeDao extends JpaRepository<Authorize, Integer>, JpaSpecificationExecutor<Authorize> {

    Authorize getByVisiterId(Integer visitId);


}
