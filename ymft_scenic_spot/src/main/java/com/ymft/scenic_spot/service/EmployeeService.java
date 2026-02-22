package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Employee;
import com.ymft.scenic_spot.dao.EmployeeDao;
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
public class EmployeeService {

    @Autowired
    private EmployeeDao employeeDao;

    /**
     * 添加员工
     *
     * @param employee
     */
    public void add(Employee employee) {
        //默认的状态
        employeeDao.save(employee);
    }

    /**
     * 更新员工
     * 1.参数：Employee
     * 2.根据id查询员工对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Employee employee) {
        employeeDao.save(employee);
    }


    /**
     * 删除员工
     */
    public void deleteById(Integer id) {
        employeeDao.deleteById(id);
    }

    /**
     * 根据id查询员工
     */
    public Employee findById(Integer id) {
        return employeeDao.findById(id).get();
    }

    /**
     * 查询员工列表
     */
    public List<Employee> findAll(String scenicSpotId) {
        return employeeDao.findAllByScenicSpotId(scenicSpotId);
    }

    public Page<Employee> findSearch(Employee employee, Pagination pagination) {
        Specification<Employee> specification = new Specification<Employee>() {
            @Override
            public Predicate toPredicate(Root<Employee> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (employee != null) {
                    if (!StringUtils.isEmpty(employee.getScenicSpotId())) {
                        predicate.getExpressions().add(cb.equal(root.get("scenicSpotId").as(String.class), employee.getScenicSpotId()));
                    }
                    if (!StringUtils.isEmpty(employee.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + employee.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(employee.getDepartmentName())) {
                        predicate.getExpressions().add(cb.like(root.get("departmentName").as(String.class), "%" + employee.getDepartmentName() + "%"));
                    }
                    if (!StringUtils.isEmpty(employee.getJobName())) {
                        predicate.getExpressions().add(cb.like(root.get("jobName").as(String.class), "%" + employee.getJobName() + "%"));
                    }
                    if (!StringUtils.isEmpty(employee.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + employee.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(employee.getPhone())) {
                        predicate.getExpressions().add(cb.like(root.get("phone").as(String.class), "%" + employee.getPhone() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return employeeDao.findAll(specification, pageRequest);
    }
}
