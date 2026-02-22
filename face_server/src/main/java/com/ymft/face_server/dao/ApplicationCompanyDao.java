package com.ymft.face_server.dao;

import com.ymft.face_server.entity.ApplicationCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-07-10 13:21
 */
public interface ApplicationCompanyDao extends JpaRepository<ApplicationCompany, Integer>,JpaSpecificationExecutor<ApplicationCompany> {

    ApplicationCompany findByPhone(String phone);

}
