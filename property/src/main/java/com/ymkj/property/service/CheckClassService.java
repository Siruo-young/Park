package com.ymkj.property.service;

import com.ymkj.property.dao.CheckClassDao;
import com.ymkj.property.entity.CheckClass;
import com.ymkj.property.entity.response.Pagination;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/24 14:37
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class CheckClassService {

    @Autowired
    private CheckClassDao checkClassDao;

    /**
     * 根据物业id或公司id查询考勤班次
     *
     * @param propertyId
     * @return
     */
    public List<CheckClass> getByPropertyId(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return checkClassDao.getByPropertyId(propertyId,pageable);
    }

    /**
     * 修改考勤班次
     */
    public CheckClass save(CheckClass checkClass) {
        return checkClassDao.save(checkClass);
    }

    /**
     * 删除
     */
    public void delete(Integer id){
        checkClassDao.deleteById(id);

    }

    /**
     * 根据id获取考勤详情
     * @param checkClassId
     * @return
     */
    public CheckClass getById(Integer checkClassId){
        return checkClassDao.getById(checkClassId);
    }

}
