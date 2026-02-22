package com.ymkj.property.dao;

import com.ymkj.property.entity.HelpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/5 14:46
 */
public interface HelpRecordDao extends JpaRepository<HelpRecord, Integer>, JpaSpecificationExecutor<HelpRecord> {

    HelpRecord getById(Integer id);

}
