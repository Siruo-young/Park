package com.ymkj.property.service;

import com.ymkj.property.dao.PersonApplyDao;
import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.app.response.ApplyEasyInfo;
import com.ymkj.property.entity.response.Pagination;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 10:18
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class PersonApplyService {

    @Autowired
    private PersonApplyDao personApplyDao;

    /**
     * 查找符合条件的列表
     *
     * @param phone
     * @param name
     * @param status
     * @param cardId
     * @param pagination
     * @return
     */
    public Page<PersonApply> findList(String phone, String name, Integer status, String cardId, Integer propertyId, Pagination pagination) {
        Specification<PersonApply> specification = (Specification<PersonApply>) (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();//所有的断言
            if (StringUtils.isNotBlank(phone)) {
                Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + phone + "%");
                predicates.add(likeName);
            }
            if (StringUtils.isNotBlank(name)) {
                Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                predicates.add(likeName);
            }
            if (status != null) {
                Predicate likeName = criteriaBuilder.equal(root.get("status").as(Integer.class), status);
                predicates.add(likeName);
            }
            if (StringUtils.isNotBlank(cardId)) {
                Predicate likeName = criteriaBuilder.like(root.get("cardId").as(String.class), "%" + cardId + "%");
                predicates.add(likeName);
            }
            Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
            predicates.add(likeName);

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return personApplyDao.findAll(specification, pageable);
    }

    /**
     * 根据id 获取对象
     *
     * @param id
     * @return
     */
    public PersonApply getPersonApplyById(Integer id) {
        return personApplyDao.findById(id).get();
    }

    /**
     * 添加或者修改 申请信息
     *
     * @param personApply
     * @return
     */
    public PersonApply addOrUpdate(PersonApply personApply) {
        return personApplyDao.save(personApply);
    }


    /**
     * 门禁申请列表
     *
     * @param userId
     * @param pagination
     * @return
     */
    public List<ApplyEasyInfo> findListByUserId(Integer userId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return personApplyDao.findListByUserId(userId, pageable);
    }

    /**
     * 根据id 获取详细申请信息
     *
     * @param id
     * @return
     */
    public PersonApply getOneById(Integer id) {
        return personApplyDao.findById(id).get();
    }

    /**
     * 根据成员id获取人员信息
     *
     * @param memberId
     * @return
     */
    public PersonApply getByMemberId(Integer memberId) {
        return personApplyDao.getByMemberId(memberId);
    }

    public List<PersonApply> getApplyList(Integer propertyId, Integer roleId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return personApplyDao.getByPropertyIdAndApplyRoleIdOrderByIdDesc(propertyId, roleId, pageable);
    }

    /**
     * 查询该房东或公司下的待审核的人员列表
     *
     * @param propertyId
     * @return
     */
    public List<PersonApply> getByPropertyId(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return personApplyDao.getByPropertyIdAndCheckStatus(propertyId, 0, pageable);
    }

    /**
     * 查询该用户提交的申请
     *
     * @param appUserId
     * @return
     */
    public PersonApply getByAppUserIdOrderByIdDesc(Integer appUserId) {

        List<PersonApply> list = personApplyDao.getByAppUserIdOrderByIdDesc(appUserId);
        if (list.size() == 0) {
            return null;
        } else {
            return list.get(0);
        }

    }

    /**
     * 根据姓名获取人员photo
     */
    public PersonApply getByName(String name) {
     return personApplyDao.getByName(name);
    }


}
