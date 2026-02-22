package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.Park;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;

import java.util.List;

public interface ParkDao extends JpaRepository<Park, Integer>, JpaSpecificationExecutor<Park> {

    @Override
    Page<Park> findAll(@Nullable Specification<Park> specification, Pageable pageable);

    List<Park> findAllByScenicSpotId(String scenicSpotId);
}
