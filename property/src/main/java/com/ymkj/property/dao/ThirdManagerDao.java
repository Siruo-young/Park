package com.ymkj.property.dao;

import com.ymkj.property.entity.ThirdManager;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/14 9:22
 */
public interface ThirdManagerDao extends JpaRepository<ThirdManager, Integer>, JpaSpecificationExecutor<ThirdManager> {


    /**
     * 根据物业id查询
     * @param propertyId
     * @return
     */
    List<ThirdManager> getByPropertyIdAndApplyRoleOrderByIdDesc(Integer propertyId, Integer roleId, Pageable pageable);

    ThirdManager getById(Integer id);

    List<ThirdManager> getByUserIdOrderByIdDesc(Integer appuserId);

}
