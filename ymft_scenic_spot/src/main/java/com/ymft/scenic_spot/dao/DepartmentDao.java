package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DepartmentDao extends JpaRepository<Department, Integer>, JpaSpecificationExecutor<Department> {
    List<Department> findAllByScenicSpotId(String scenicSpotId);
}
