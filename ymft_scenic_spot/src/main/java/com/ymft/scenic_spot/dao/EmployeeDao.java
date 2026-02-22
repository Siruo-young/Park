package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface EmployeeDao extends JpaRepository<Employee, Integer>, JpaSpecificationExecutor<Employee> {
    List<Employee> findAllByScenicSpotId(String scenicSpotId);
}
