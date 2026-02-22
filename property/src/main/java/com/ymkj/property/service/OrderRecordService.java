package com.ymkj.property.service;

import com.ymkj.property.entity.OrderRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: lemon
 * @Date: 2020/2/24 9:57
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class OrderRecordService {

    @Autowired
    private OrderRecordService orderRecordService;

    /**
     * 根据订单编号查询该笔订单
     *
     * @param orderNum
     * @return
     */
    public OrderRecord getByOrderNum(String orderNum) {
        return orderRecordService.getByOrderNum(orderNum);
    }


}
