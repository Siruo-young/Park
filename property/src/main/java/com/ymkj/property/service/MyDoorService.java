package com.ymkj.property.service;

import com.netflix.discovery.converters.Auto;
import com.ymkj.property.dao.MyDoorDao;
import com.ymkj.property.entity.app.MyDoor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-09 15:59
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class MyDoorService {
    @Autowired
    private MyDoorDao myDoorDao;

    /**
     * 根据memberId查询能够通行的门禁
     * @param memberId
     * @return
     */
    public List<MyDoor> findByMember(Integer memberId) {
        return myDoorDao.findAllByMemberId(memberId);
    }

    /**
     * 保存门禁信息
     * @param myDoor
     * @return
     */
   public MyDoor save(MyDoor myDoor){
       return myDoorDao.save(myDoor);
   }
}
