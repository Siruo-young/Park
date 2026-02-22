package com.ymkj.property.service;

import com.ymkj.property.dao.VisitorDao;
import com.ymkj.property.entity.Visitor;
import com.ymkj.property.entity.response.AuthorizList;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.RecordDetail;
import com.ymkj.property.entity.response.VisitList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 16:20
 */
@Transactional(rollbackFor = Exception.class)
@Service
@Slf4j
public class VisitorService {
    @Autowired
    private VisitorDao visitorDao;

    /**
     * 根据条件获取访客列表
     *
     * @param cardId
     * @param name
     * @param sex
     * @param phone
     * @param personId
     * @param pagination
     * @return
     */
    public Page<Visitor> findList(String startTime, String endTime, String cardId, String name, Integer sex, String phone, Integer personId, Integer propertyId, Integer parentPropertyId, Pagination pagination) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfmat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Specification<Visitor> specification = new Specification<Visitor>() {
            @Override
            public Predicate toPredicate(Root<Visitor> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(cardId)) {
                    Predicate likeName = criteriaBuilder.like(root.get("cardId").as(String.class), "%" + cardId + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                if (sex != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("sex").as(Integer.class), sex);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(phone)) {
                    Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + phone + "%");
                    predicates.add(likeName);
                }
                if (personId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("personId").as(Integer.class), personId);
                    predicates.add(likeName);
                }
                if (propertyId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                    predicates.add(likeName);
                }

                if (parentPropertyId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("parentPropertyId").as(Integer.class), parentPropertyId);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
                    try {
                        predicates.add(criteriaBuilder.between(root.get("createAt"),
                                sdfmat.parse(sdfmat.format(sdf.parse(startTime).getTime())),
                                sdfmat.parse(sdfmat.format(sdf.parse(endTime).getTime()))));
                    } catch (ParseException e) {
                        log.info("格式化时间出错");
                    }
                }

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return visitorDao.findAll(specification, pageable);
    }

    /**
     * 根据id 获取访客信息
     *
     * @param id
     * @return
     */
    public Visitor getVisitorById(Integer id) {
        return visitorDao.findById(id).get();
    }

    /**
     * 从访客表中删除
     *
     * @param id
     */
    public void deleteVisitorById(Integer id) {
        visitorDao.deleteById(id);
    }

    /**
     * 保存访客记录
     *
     * @param visitor
     * @return
     */
    public Visitor save(Visitor visitor) {
        return visitorDao.save(visitor);
    }

    /**
     * 根据userId和id 查询访客信息
     *
     * @param userId
     * @param id
     * @return
     */
    public Visitor getVisitorByUserIdAndId(Integer userId, Integer id) {
        return visitorDao.findByUserIdAndId(userId, id);
    }

    /**
     * 根据被访人id查询被访记录
     *
     * @param userId     被访人id
     * @param pagination 分页
     * @return 返回实体列表
     */
    public List<VisitList> getByUserIdOrderByIdDesc(Integer userId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return visitorDao.getByUserIdOrderByIdDesc(userId, pageable);
    }


    /**
     * 根据访问id查询访问记录详情
     *
     * @param visitId
     * @return
     */
    public Visitor getById(Integer visitId) {
        return visitorDao.getById(visitId);
    }

    /**
     * 根据授权人id查询授权列表
     *
     * @param authorityId 授权人id
     * @return
     */
    public List<AuthorizList> getAuthorizeList(Integer authorityId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return visitorDao.getAuthorizeList(authorityId, pageable);
    }

    /**
     * 查询访客通行记录
     *
     * @param userId
     * @return
     */
    public List<RecordDetail> getRecordDetail(Integer userId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return visitorDao.getRecordDetail(userId, pageable);
    }

    /**
     * 根据身份证号码查询手机号
     *
     * @param cardId 身份证号码
     * @return
     */
    public String getPhoneByCardId(String cardId) {
        return visitorDao.getPhone(cardId).getPhoto();
    }

    /**
     * 查询公司或房东下人脸机的通行记录
     *
     * @param propertyId
     * @return
     */
    public List<RecordDetail> getRecordList(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return visitorDao.getRecordList(propertyId, pageable);
    }

    /**
     * 查询该小区下特定时间的访客记录
     *
     * @param data
     * @param propertyId
     * @return
     */
    public List<Visitor> getByProperty(Integer data, Integer propertyId) {
        return visitorDao.getByProperty(data, propertyId);
    }

    public Visitor getByName(String name) {
        return visitorDao.getByName(name);
    }

}
