package com.ymkj.property.dao;

import com.ymkj.property.entity.CheckClass;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.response.CheckMemDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/31 13:28
 */
public interface CheckMemDetailDao extends JpaRepository<CheckMemDetail, Integer>, JpaSpecificationExecutor<CheckMemDetail> {

    /**
     * 根据公司员工查询考勤
     * @param propertyId
     * @return
     */
    List<CheckMemDetail> getByPropertyId(Integer propertyId);

    @Query(value = "SELECT * FROM checkdetails d WHERE DATEDIFF(d.create_at,NOW())=?1 and d.property_id=?2 ORDER BY id DESC",nativeQuery = true)
    List<CheckMemDetail> getByName(Integer data, Integer propertyId);


}
