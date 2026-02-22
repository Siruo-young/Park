package com.ymkj.property.dao;

import com.ymkj.property.entity.app.MyDoor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface MyDoorDao extends JpaRepository<MyDoor, Integer>,JpaSpecificationExecutor<MyDoor> {

    List<MyDoor> findAllByMemberId(Integer memberId);

}
