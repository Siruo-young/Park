package com.ymkj.property.dao;

import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.app.response.ApplyEasyInfo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface PersonApplyDao extends JpaRepository<PersonApply, Integer>, JpaSpecificationExecutor<PersonApply> {
    @Query(value = "select new com.ymkj.property.entity.app.response.ApplyEasyInfo(pa.id, pa.photo, pa.name, pa.createTime, pa.status)" +
            " from PersonApply pa where pa.userId=?1 order by id desc ")
    List<ApplyEasyInfo> findListByUserId(Integer userId, Pageable pageable);

    PersonApply getByMemberId(Integer memberId);

    List<PersonApply> getByPropertyIdAndApplyRoleIdOrderByIdDesc(Integer propertyId, Integer roleId, Pageable pageable);

    /**
     * 查询该房东或公司下的待审核的人员列表
     *
     * @param propertyId
     * @param checkStatus
     * @return
     */
    List<PersonApply> getByPropertyIdAndCheckStatus(Integer propertyId, Integer checkStatus, Pageable pageable);


    /**
     * 查询该用户提交的申请
     *
     * @param appUserId
     * @return
     */
    List<PersonApply> getByAppUserIdOrderByIdDesc(Integer appUserId);

    /**
     * 根据姓名获取人员photo
     */
    @Query(value = "SELECT * from person_apply WHERE name = ?1 limit 1", nativeQuery = true)
    PersonApply getByName(String name);


}
