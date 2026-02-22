package com.ymkj.property.dao;

import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.app.EasyProperty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface PropertyDao extends JpaRepository<Property, Integer>, JpaSpecificationExecutor<Property> {

    Property findByPhone(String phone);

    @Query("select new com.ymkj.property.entity.app.EasyProperty(p.id,p.name,p.address) from Property p where p.roleId = 3 and status <> 0 ")
    List<EasyProperty> findAllByUse(Pageable pageable);

    List<Property> getByCheckWork(Integer checkWork);

    /**
     * 根据手机号查询物业
     *
     * @param phone
     * @return
     */
    Property getByPhone(String phone);

    Property getById(Integer propertyId);

    List<Property> getByParentIdAndSubTypeRole(Integer parentId, Integer subTypeRole);

    Property getByCompanyName(String companyName);

    List<Property> getByParentIdAndRoleId(Integer parentId, Integer role);

    @Query(value = "select fm.id from Property fm where fm.parentId in (?1)")
    List<Integer> getByParentId(Integer parentId);

}
