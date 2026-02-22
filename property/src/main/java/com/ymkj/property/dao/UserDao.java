package com.ymkj.property.dao;

import com.ymkj.property.entity.login.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-03-15 13:47
 */
public interface UserDao extends JpaRepository<User, Integer>,JpaSpecificationExecutor<User> {

    User findTopByPhoneOrderByIdDesc(String phone);

}
