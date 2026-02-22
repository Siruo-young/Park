package com.ymkj.property.dao;

import com.ymkj.property.entity.app.AppMemberElevator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: jianshuai
 * @Date: 2020-02-27 09:39
 */
public interface AppMemberElevatorDao extends JpaRepository<AppMemberElevator,Integer>, JpaSpecificationExecutor<AppMemberElevator> {
}
