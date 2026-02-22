package com.ymkj.property.dao;

import com.ymkj.property.entity.Elevator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: jianshuai
 * @Date: 2020-02-26 13:45
 */
public interface ElevatorDao extends JpaRepository<Elevator,Integer>, JpaSpecificationExecutor<Elevator> {
}
