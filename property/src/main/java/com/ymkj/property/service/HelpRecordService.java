package com.ymkj.property.service;

import com.ymkj.property.dao.HelpRecordDao;
import com.ymkj.property.entity.HelpRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/5 14:47
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class HelpRecordService {

    @Autowired
    private HelpRecordDao helpRecordDao;

    public HelpRecord getById(Integer id) {
        return helpRecordDao.getById(id);
    }

    public List<HelpRecord> getAll(){
        return helpRecordDao.findAll();
    }

}
