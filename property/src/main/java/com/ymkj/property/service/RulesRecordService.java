package com.ymkj.property.service;

import com.ymkj.property.dao.RulesRecordDao;
import com.ymkj.property.entity.RulesRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/11/1 9:47
 */
@org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
@Service
@Transactional
public class RulesRecordService {

    @Autowired
    private RulesRecordDao rulesRecordDao;

    /**
     * 根据公司id获取该公司的规则
     * @param companyId
     * @return
     */
    public List<RulesRecord> getByCompanyId(Integer companyId){
        return rulesRecordDao.getByCompanyId(companyId);
    }






}
