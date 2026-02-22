package com.ymkj.property.service;

import com.ymkj.property.dao.CheckMemDetailDao;
import com.ymkj.property.entity.response.CheckMemDetail;
import com.ymkj.property.entity.response.Pagination;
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
 * @Author: lemon
 * @Date: 2019/12/31 13:30
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class CheckMemDetailService {

    @Autowired
    private CheckMemDetailDao checkMemDetailDao;

    /**
     * 根据公司员工查询考勤
     *
     * @param propertyId
     * @return
     */
    public List<CheckMemDetail> getByPropertyId(Integer propertyId) {
        return checkMemDetailDao.getByPropertyId(propertyId);
    }

    public List<CheckMemDetail> findAll() {
        return checkMemDetailDao.findAll();
    }

    public CheckMemDetail save(CheckMemDetail checkMemDetail) {
        return checkMemDetailDao.save(checkMemDetail);
    }


    /**
     * 根据条件查询黑名单列表
     *
     * @return
     */
    public Page<CheckMemDetail> findList(String startTime, String endTime, String job, String keyword,Integer propertyId ,Pagination pagination) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfmat = new SimpleDateFormat("yyyy-MM-dd");
        Specification<CheckMemDetail> specification = new Specification<CheckMemDetail>() {
            @Override
            public Predicate toPredicate(Root<CheckMemDetail> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(job)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("job").as(String.class), job);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(keyword)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("name").as(String.class), keyword);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(keyword)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("phone").as(String.class), keyword);
                    predicates.add(likeName);
                }
                if (propertyId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
                    try {
                        predicates.add(criteriaBuilder.between(root.get("statisticsData"),
                                sdfmat.parse(sdfmat.format(sdf.parse(startTime).getTime())),
                                sdfmat.parse(sdfmat.format(sdf.parse(endTime).getTime()))));
                    } catch (ParseException e) {
                        log.info("格式化时间出错");
                    }
                }

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        //Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return checkMemDetailDao.findAll(specification, pageable);
    }

}
