package com.ymkj.property.service;

import com.ymkj.property.dao.RelationDao;
import com.ymkj.property.entity.app.Relation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-08 17:25
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class RelationService {

    @Autowired
    private RelationDao relationDao;

    /**
     * 获取所有关系
     * @return
     */
    public List<Relation> findAll() {
        return relationDao.findAll();
    }
}
