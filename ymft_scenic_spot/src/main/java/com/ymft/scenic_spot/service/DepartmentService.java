package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Department;
import com.ymft.scenic_spot.dao.DepartmentDao;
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
public class DepartmentService {

    @Autowired
    private DepartmentDao departmentDao;

    /**
     * 添加部门
     *
     * @param department
     */
    public void add(Department department) {
        //默认的状态
        departmentDao.save(department);
    }

    /**
     * 更新部门
     * 1.参数：Department
     * 2.根据id查询部门对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Department department) {
        departmentDao.save(department);
    }


    /**
     * 删除部门
     */
    public void deleteById(Integer id) {
        departmentDao.deleteById(id);
    }

    /**
     * 根据id查询部门
     */
    public Department findById(Integer id) {
        return departmentDao.findById(id).get();
    }

    /**
     * 查询部门列表
     */
    public List<Department> findAll(String scenicSpotId) {
        return departmentDao.findAllByScenicSpotId(scenicSpotId);
    }

    public Page<Department> findSearch(Department department, Pagination pagination) {
        Specification<Department> specification = new Specification<Department>() {
            @Override
            public Predicate toPredicate(Root<Department> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (department != null) {
                    if (!StringUtils.isEmpty(department.getScenicSpotId())) {
                        predicate.getExpressions().add(cb.equal(root.get("scenicSpotId").as(String.class), department.getScenicSpotId()));
                    }
                    if (!StringUtils.isEmpty(department.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + department.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(department.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + department.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(department.getManagerName())) {
                        predicate.getExpressions().add(cb.like(root.get("managerName").as(String.class), "%" + department.getManagerName() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.ASC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return departmentDao.findAll(specification, pageRequest);
    }
}
