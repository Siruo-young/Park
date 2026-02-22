package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CoEnterpriseType;
import com.ymft.scenic_spot.dao.CoEnterpriseTypeDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.List;

@Service
public class CoEnterpriseTypeService {

    @Autowired
    private CoEnterpriseTypeDao coEnterpriseTypeDao;

    /**
     * 添加企业类型
     *
     * @param coEnterpriseType
     */
    public void add(CoEnterpriseType coEnterpriseType) {
        //默认的状态
        coEnterpriseTypeDao.save(coEnterpriseType);
    }

    /**
     * 更新企业类型
     * 1.参数：CoEnterpriseType
     * 2.根据id查询企业类型对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(CoEnterpriseType coEnterpriseType) {
        coEnterpriseTypeDao.save(coEnterpriseType);
    }


    /**
     * 删除企业类型
     */
    public void deleteById(Integer id) {
        coEnterpriseTypeDao.deleteById(id);
    }

    /**
     * 根据id查询企业类型
     */
    public CoEnterpriseType findById(Integer id) {
        return coEnterpriseTypeDao.findById(id).get();
    }

    /**
     * 查询企业类型列表
     */
    public List<CoEnterpriseType> findAll() {
        return coEnterpriseTypeDao.findAll();
    }

    public Page<CoEnterpriseType> findSearch(CoEnterpriseType coEnterpriseType, Pagination pagination) {
        Specification<CoEnterpriseType> specification = new Specification<CoEnterpriseType>() {
            @Override
            public Predicate toPredicate(Root<CoEnterpriseType> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (coEnterpriseType != null) {
                    if (!StringUtils.isEmpty(coEnterpriseType.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + coEnterpriseType.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterpriseType.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + coEnterpriseType.getName() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.ASC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return coEnterpriseTypeDao.findAll(specification, pageRequest);
    }
}
