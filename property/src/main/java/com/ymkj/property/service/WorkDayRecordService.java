package com.ymkj.property.service;

import com.ymkj.property.dao.WorkDayRecordDao;
import com.ymkj.property.entity.WorkDayRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: lemon
 * @Date: 2019/11/1 9:36
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class WorkDayRecordService {

    @Autowired
    private WorkDayRecordDao workDayRecordDao;


    public WorkDayRecord save(WorkDayRecord workDayRecord) {

        return workDayRecordDao.save(workDayRecord);

    }

    /**
     * 根据考勤日期和职员id查询当天有没有记录
     *
     * @param workDay
     * @param staffId
     * @return
     */
    public WorkDayRecord getByWorkDayAndStaffId(String workDay, Integer staffId) {
        return workDayRecordDao.getByWorkDayAndStaffId(workDay, staffId);
    }


}
