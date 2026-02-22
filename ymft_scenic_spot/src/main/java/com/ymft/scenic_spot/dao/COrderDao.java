package com.ymft.scenic_spot.dao;

import com.ymft.domain.ticket.COrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface COrderDao extends JpaRepository<COrder, Integer>, JpaSpecificationExecutor<COrder> {
    List<COrder> findAllByScenicSpotId(String scenicSpotId);
}
