package com.ymkj.property.dao;

import com.ymkj.property.entity.RulesRecord;
import com.ymkj.property.entity.app.Relation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/11/1 9:44
 */
public interface RulesRecordDao extends JpaRepository<RulesRecord, Integer>, JpaSpecificationExecutor<RulesRecord> {


    /**
     * 根据公司id获取该公司的规则
     * @param companyId
     * @return
     */
    List<RulesRecord> getByCompanyId(Integer companyId);


}
