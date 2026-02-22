package com.ymkj.property.service;

import com.ymkj.property.dao.AuthorizeDao;
import com.ymkj.property.entity.Authorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: banban
 * @Date: 2019/8/28 17:02
 */
@Service
public class AuthorizeService {

    @Autowired
    private AuthorizeDao authorizeDao;


    /**
     * 保存授权记录
     *
     * @param authorize 授权实体类
     * @return
     */
    public Authorize save(Authorize authorize) {
        return authorizeDao.save(authorize);
    }


    /**
     * 获取该被授权用户的授权信息
     *
     * @param visitId 被授权人的id
     * @return
     */
    public Authorize getByVisiterId(Integer visitId) {
        return authorizeDao.getByVisiterId(visitId);
    }

}
