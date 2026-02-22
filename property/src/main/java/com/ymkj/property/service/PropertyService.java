package com.ymkj.property.service;

import com.ymkj.property.dao.PropertyDao;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.app.EasyProperty;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceManager;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-07 15:35
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class PropertyService {

    @Autowired
    private PropertyDao propertyDao;
    @Autowired
    private FaceManager faceManager;

    /**
     * 保存property
     *
     * @param property
     * @return
     */
    public Property save(Property property) {
        return propertyDao.save(property);
    }

    /**
     * 保存property
     */
    public ResponseBase saveFaceAndProperty(Property property) throws MyException {

        ResponseBase base = faceManager.addPropertyFace(property);
        if (base.getCode() == 200) {
            propertyDao.save(property);
            return ResponseBase.success();
        } else {
            return base;
        }
    }

    /**
     * 删除物业
     *
     * @param id
     */
    public void delete(Integer id) {
        propertyDao.deleteById(id);
    }

    /**
     * 根据 id 获取物业详细信息
     *
     * @param id
     * @return
     */
    public Property getOne(Integer id) {
        return propertyDao.getById(id);
    }

    /**
     * 根据条件获取列表
     *
     * @param name
     * @param address
     * @param status
     * @param pagination
     * @return
     */
    public Page<Property> findList(String name, String address, Integer status, Integer roleId, Integer parentId, String phone, Integer propertyId, Pagination pagination) {
        Specification<Property> specification = new Specification<Property>() {
            //int deleted = 1;
            @Override
            public Predicate toPredicate(Root<Property> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(address)) {
                    Predicate likeName = criteriaBuilder.like(root.get("address").as(String.class), "%" + address + "%");
                    predicates.add(likeName);
                }
                if (status != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("status").as(Integer.class), status);
                    predicates.add(likeName);
                }
                if (roleId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("roleId").as(Integer.class), roleId);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(phone)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("phone").as(String.class), phone);
                    predicates.add(likeName);
                }
                if (parentId != null){
                    Predicate likeName = criteriaBuilder.equal(root.get("parentId").as(Integer.class), parentId);
                    predicates.add(likeName);
                }


                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return propertyDao.findAll(specification, pageable);
    }

    /**
     * 根据手机号查询物业
     *
     * @param phone
     * @return
     */
    public Property findOneByPhoto(String phone) {
        return propertyDao.findByPhone(phone);
    }

    /**
     * 查询所有物业
     */
    public List<EasyProperty> findAllByUse(Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return propertyDao.findAllByUse(pageable);
    }

    /**
     * 根据手机号查询物业
     *
     * @param phone
     * @return
     */
    public Property getByPhone(String phone) {
        return propertyDao.getByPhone(phone);
    }

    /**
     * 查询该物业旗下的子类型
     *
     * @param parentId
     * @param role
     * @return
     */
    public List<Property> getByParentIdAndRoleId(Integer parentId, Integer role) {
        return propertyDao.getByParentIdAndSubTypeRole(parentId, role);
    }

    public Page<Property> findAllProperty(String name, String legalName, Integer parentId, Integer roleId, Pagination pagination) {
        Specification<Property> specification = new Specification<Property>() {
            @Override
            public Predicate toPredicate(Root<Property> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();

                if (StringUtils.isNotBlank(name)) {
                    predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + name + "%"));
                }
                if (StringUtils.isNotBlank(legalName)) {
                    predicate.getExpressions().add(cb.like(root.get("legalName").as(String.class), legalName));
                }
                if (roleId != null) {
                    predicate.getExpressions().add(cb.equal(root.get("roleId").as(String.class), roleId.toString()));
                }
                if (parentId != null) {
                    predicate.getExpressions().add(cb.equal(root.get("parentId").as(String.class), parentId.toString()));
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return propertyDao.findAll(specification, pageRequest);
    }

    public void delete(Property property) {
        propertyDao.delete(property);
    }

    public List<Property> findAll(){
        return propertyDao.findAll();
    }

    public List<Property> getByCheckWork(Integer checkWork){
        return propertyDao.getByCheckWork(checkWork);
    }
    /**
     * 根据企业名称和户主姓名查询是否真实
     *
     * @param companyName
     * @return
     */
    public Property getByCompanyName(String companyName) {
        return propertyDao.getByCompanyName(companyName);
    }

    public List<Integer> getByParentId(Integer parentId) {
        return propertyDao.getByParentId(parentId);
    }

}
