package com.ymkj.property.service;

import com.ymkj.property.dao.ElevatorDao;
import com.ymkj.property.entity.Elevator;
import com.ymkj.property.entity.response.Pagination;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;

/**
 * @Author: jianshuai
 * @Date: 2020-02-26 13:46
 */
@Service
public class ElevatorService {

    @Autowired
    private ElevatorDao elevatorDao;

    public Elevator save(Elevator elevator) {
        return elevatorDao.save(elevator);
    }

    public Elevator update(Integer id, Elevator elevator) {
        elevator.setId(id);
        return save(elevator);
    }

    public void delete(Integer id) {
        elevatorDao.deleteById(id);
    }

    public Page<Elevator> findList(String sn, String name, Integer building, Integer number, Integer propertyId, Pagination pagination) {

        Specification<Elevator> specification = (root, query, cb) -> {
            //增加筛选条件
            Predicate predicate = cb.conjunction();
            if (!StringUtils.isEmpty(sn)) {
                predicate.getExpressions().add(cb.like(root.get("sn").as(String.class), "%" + sn + "%"));
            }
            if (!StringUtils.isEmpty(name)) {
                predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + name + "%"));
            }
            if (building != null) {
                predicate.getExpressions().add(cb.equal(root.get("building").as(Integer.class), building));
            }
            if (number != null) {
                predicate.getExpressions().add(cb.equal(root.get("number").as(Integer.class), number));
            }
            if (propertyId != null) {
                predicate.getExpressions().add(cb.equal(root.get("propertyId").as(Integer.class), propertyId));
            }
            return predicate;
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return elevatorDao.findAll(specification, pageable);
    }

    public Elevator findById(Integer id) {
        boolean present = elevatorDao.findById(id).isPresent();
        if (present){
            return elevatorDao.findById(id).get();
        }else {
            return null;
        }
    }
}
