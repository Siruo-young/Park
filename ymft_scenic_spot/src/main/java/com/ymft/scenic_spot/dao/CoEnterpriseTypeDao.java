package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.CoEnterpriseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CoEnterpriseTypeDao extends JpaRepository<CoEnterpriseType, Integer>, JpaSpecificationExecutor<CoEnterpriseType> {
}
