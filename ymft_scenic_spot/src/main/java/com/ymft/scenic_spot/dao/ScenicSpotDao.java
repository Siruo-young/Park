package com.ymft.scenic_spot.dao;

import com.ymft.domain.scenic_spot.ScenicSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ScenicSpotDao extends JpaRepository<ScenicSpot, Integer>, JpaSpecificationExecutor<ScenicSpot> {
    ScenicSpot findByScenicSpotId(String scenicSpotId);
}
