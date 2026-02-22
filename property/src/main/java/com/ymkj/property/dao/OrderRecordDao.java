package com.ymkj.property.dao;

import com.ymkj.property.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @Author: lemon
 * @Date: 2020/2/24 9:56
 */
public interface OrderRecordDao extends JpaRepository<OrderRecord, Integer>, JpaSpecificationExecutor<OrderRecord> {

    OrderRecord getByOrderNum(String orderNum);

}
