package com.ymkj.property.service;

import com.ymkj.property.dao.ThirdManagerDao;
import com.ymkj.property.entity.ThirdManager;
import com.ymkj.property.entity.response.Pagination;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/14 9:23
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class ThirdManagerService {

    @Autowired
    private ThirdManagerDao thirdManagerDao;

    /**
     * 保存第三方记录
     *
     * @param thirdManager
     * @return
     */
    public ThirdManager save(ThirdManager thirdManager) {
        return thirdManagerDao.save(thirdManager);
    }


    /**
     * 根据物业id和申请状态查询申请列表
     *
     * @param propertyId
     * @return
     */
    public Page<ThirdManager> getByPropertyIdOrderByIdDesc(String name, String legalName, Integer status, Integer propertyId, Integer roleId, Pagination pagination) {
        Specification<ThirdManager> specification = new Specification<ThirdManager>() {
            @Override
            public Predicate toPredicate(Root<ThirdManager> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (StringUtils.isNotBlank(name)) {
                    predicate.getExpressions().add(cb.equal(root.get("name").as(String.class), name));
                }
                if (StringUtils.isNotBlank(legalName)) {
                    predicate.getExpressions().add(cb.equal(root.get("legalName").as(String.class), legalName));
                }
                if (status != null) {
                    predicate.getExpressions().add(cb.equal(root.get("status").as(String.class), status.toString()));
                }
                if (propertyId != null) {
                    predicate.getExpressions().add(cb.equal(root.get("propertyId").as(String.class), propertyId.toString()));
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return thirdManagerDao.findAll(specification, pageRequest);
    }


    public ThirdManager getById(Integer id) {
        return thirdManagerDao.getById(id);
    }


    public ThirdManager getByUserIdOrderByIdDesc(Integer appuserId) {
        List<ThirdManager>  list =thirdManagerDao.getByUserIdOrderByIdDesc(appuserId);
        if (list.size()==0){
            return null;
        }else {
            return list.get(0);
        }
    }

}
