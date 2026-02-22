package com.ymft.face_server.service;

import com.ymft.face_server.dao.ApplicationCompanyDao;
import com.ymft.face_server.entity.ApplicationCompany;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhengyue
 * @data 2019-08-23 14:48
 */
@Service
public class ApplicationCompanyService {

    @Autowired
    private ApplicationCompanyDao applicationCompanyDao;

    /**
     * 添加应用方
     * @param applicationCompany
     * @return
     */
    public ApplicationCompany addApplicationCompany(ApplicationCompany applicationCompany) {
        return applicationCompanyDao.save(applicationCompany);
    }

    /**
     * 根据手机号 查询应用公司信息
     * @param phone
     * @return
     */
    public ApplicationCompany findByPhone(String phone) {
        return applicationCompanyDao.findByPhone(phone);
    }

    /**
     * 根据id 查询应用方信息
     * @param appId
     * @return
     */
    public ApplicationCompany findById(Integer appId) {
        return applicationCompanyDao.findById(appId).get();
    }

}
