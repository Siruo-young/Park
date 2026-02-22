package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.Information;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InformationDao extends JpaRepository<Information, Integer>, JpaSpecificationExecutor<Information> {
}
