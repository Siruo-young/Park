package com.ymkj.property.dao;

import com.ymkj.property.entity.WorkDayRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: lemon
 * @Date: 2019/11/1 9:35
 */
public interface WorkDayRecordDao extends JpaRepository<WorkDayRecord, Integer>, JpaSpecificationExecutor<WorkDayRecord> {

    /**
     * 根据考勤日期和职员id查询当天有没有记录
     * @param workDay
     * @param staffId
     * @return
     */
    WorkDayRecord getByWorkDayAndStaffId(String workDay,Integer staffId);

}
