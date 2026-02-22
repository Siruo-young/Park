package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Customer;
import com.ymft.scenic_spot.dao.CustomerDao;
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
import java.util.Date;
import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerDao customerDao;

    /**
     * 添加游客
     *
     * @param customer
     */
    public void add(Customer customer) {
        //添加创建时间
        customer.setCreateTime(new Date());
        customerDao.save(customer);
    }

    /**
     * 更新游客
     * 1.参数：Customer
     * 2.根据id查询游客对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Customer customer) {
        customerDao.save(customer);
    }


    /**
     * 删除游客
     */
    public void deleteById(Integer id) {
        customerDao.deleteById(id);
    }

    /**
     * 根据id查询游客
     */
    public Customer findById(Integer id) {
        return customerDao.findById(id).get();
    }

    /**
     * 查询游客列表
     */
    public List<Customer> findAll() {
        return customerDao.findAll();
    }

    public Page<Customer> findSearch(Customer customer, Pagination pagination) {
        Specification<Customer> specification = new Specification<Customer>() {
            @Override
            public Predicate toPredicate(Root<Customer> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (customer != null) {
                    if (customer.getPid() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("pid").as(Integer.class), customer.getPid()));
                    }
                    if (!StringUtils.isEmpty(customer.getType())) {
                        predicate.getExpressions().add(cb.like(root.get("type").as(String.class), "%" + customer.getType() + "%"));
                    }
                    if (!StringUtils.isEmpty(customer.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + customer.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(customer.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + customer.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(customer.getPhone())) {
                        predicate.getExpressions().add(cb.like(root.get("phone").as(String.class), "%" + customer.getPhone() + "%"));
                    }
                    if (!StringUtils.isEmpty(customer.getCardId())) {
                        predicate.getExpressions().add(cb.like(root.get("cardId").as(String.class), "%" + customer.getCardId() + "%"));
                    }
                    if (customer.getStartTime() != null) {
                        predicate.getExpressions().add(cb.greaterThanOrEqualTo(root.get("startTime").as(Date.class), customer.getStartTime()));
                    }
                    if (customer.getEndTime() != null) {
                        predicate.getExpressions().add(cb.lessThanOrEqualTo(root.get("endTime").as(Date.class), customer.getEndTime()));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return customerDao.findAll(specification, pageRequest);
    }


}
