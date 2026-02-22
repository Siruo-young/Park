package com.ymkj.property.service;

import com.ymkj.property.dao.CheckRulesDao;
import com.ymkj.property.entity.CheckRules;
import com.ymkj.property.entity.response.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/24 14:40
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class CheckRulesService {

    @Autowired
    private CheckRulesDao checkRulesDao;

    /**
     * 根据物业id或公司id查询考勤规则
     *
     * @param propertyId
     * @return
     */
    public List<CheckRules>  getByPropertyId(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return checkRulesDao.getByPropertyId(propertyId,pageable);
    }

    /**
     * 修改考勤规则
     */
    public CheckRules save(CheckRules checkClass) {
        return checkRulesDao.save(checkClass);
    }

    /**
     * 删除考勤规则
     * @param id
     */
    public void deleteById(Integer id){
        checkRulesDao.deleteById(id);
    }

    public CheckRules getById(Integer id){
        return checkRulesDao.getById(id);
    }

}
