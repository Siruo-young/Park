package com.ymft.scenic_spot.dao;

import com.ymft.domain.ticket.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RecordDao extends JpaRepository<Record, Integer>, JpaSpecificationExecutor<Record> {
}
