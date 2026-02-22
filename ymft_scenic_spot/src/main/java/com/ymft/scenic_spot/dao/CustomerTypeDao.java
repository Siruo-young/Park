package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerTypeDao extends JpaRepository<CustomerType, Integer>, JpaSpecificationExecutor<CustomerType> {
}
