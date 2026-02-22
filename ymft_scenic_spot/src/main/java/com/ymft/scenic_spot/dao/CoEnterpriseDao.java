package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.CoEnterprise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CoEnterpriseDao extends JpaRepository<CoEnterprise, Integer>, JpaSpecificationExecutor<CoEnterprise> {
}
