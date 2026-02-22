package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CoEnterprise;
import com.ymft.scenic_spot.dao.CoEnterpriseDao;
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
public class CoEnterpriseService {

    @Autowired
    private CoEnterpriseDao coEnterpriseDao;

    /**
     * 添加合作企业
     *
     * @param coEnterprise
     */
    public void add(CoEnterprise coEnterprise) {
        //默认的状态
        coEnterpriseDao.save(coEnterprise);
    }

    /**
     * 更新合作企业
     * 1.参数：CoEnterprise
     * 2.根据id查询合作企业对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(CoEnterprise coEnterprise) {
        coEnterpriseDao.save(coEnterprise);
    }


    /**
     * 删除合作企业
     */
    public void deleteById(Integer id) {
        coEnterpriseDao.deleteById(id);
    }

    /**
     * 根据id查询合作企业
     */
    public CoEnterprise findById(Integer id) {
        return coEnterpriseDao.findById(id).get();
    }

    /**
     * 查询合作企业列表
     */
    public List<CoEnterprise> findAll() {
        return coEnterpriseDao.findAll();
    }

    public Page<CoEnterprise> findSearch(CoEnterprise coEnterprise, Pagination pagination) {
        Specification<CoEnterprise> specification = new Specification<CoEnterprise>() {
            @Override
            public Predicate toPredicate(Root<CoEnterprise> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (coEnterprise != null) {
                    if (!StringUtils.isEmpty(coEnterprise.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + coEnterprise.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + coEnterprise.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getType())) {
                        predicate.getExpressions().add(cb.like(root.get("type").as(String.class), "%" + coEnterprise.getType() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getAddress())) {
                        predicate.getExpressions().add(cb.like(root.get("address").as(String.class), "%" + coEnterprise.getAddress() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getLicenseNo())) {
                        predicate.getExpressions().add(cb.like(root.get("licenseNo").as(String.class), "%" + coEnterprise.getLicenseNo() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getLinkMan())) {
                        predicate.getExpressions().add(cb.like(root.get("linkMan").as(String.class), "%" + coEnterprise.getLinkMan() + "%"));
                    }
                    if (!StringUtils.isEmpty(coEnterprise.getLinkPhone())) {
                        predicate.getExpressions().add(cb.like(root.get("linkPhone").as(String.class), "%" + coEnterprise.getLinkPhone() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return coEnterpriseDao.findAll(specification, pageRequest);
    }
}
