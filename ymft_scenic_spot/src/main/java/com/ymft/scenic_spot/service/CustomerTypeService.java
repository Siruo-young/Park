package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CustomerType;
import com.ymft.scenic_spot.dao.CustomerTypeDao;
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
public class CustomerTypeService {
    @Autowired
    private CustomerTypeDao customerTypeDao;

    /**
     * 添加游客类型
     *
     * @param customerType
     */
    public void add(CustomerType customerType) {
        //默认的状态
        customerTypeDao.save(customerType);
    }

    /**
     * 更新游客类型
     * 1.参数：CustomerType
     * 2.根据id查询游客类型对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(CustomerType customerType) {
        customerTypeDao.save(customerType);
    }


    /**
     * 删除游客类型
     */
    public void deleteById(Integer id) {
        customerTypeDao.deleteById(id);
    }

    /**
     * 根据id查询游客类型
     */
    public CustomerType findById(Integer id) {
        return customerTypeDao.findById(id).get();
    }

    /**
     * 查询游客类型列表
     */
    public List<CustomerType> findAll() {
        return customerTypeDao.findAll();
    }

    public Page<CustomerType> findSearch(CustomerType customerType, Pagination pagination) {
        Specification<CustomerType> specification = new Specification<CustomerType>() {
            @Override
            public Predicate toPredicate(Root<CustomerType> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (customerType != null) {
                    if (!StringUtils.isEmpty(customerType.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + customerType.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(customerType.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + customerType.getName() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return customerTypeDao.findAll(specification, pageRequest);
    }
}
