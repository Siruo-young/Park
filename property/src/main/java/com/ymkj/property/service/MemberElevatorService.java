package com.ymkj.property.service;

import com.ymkj.property.dao.AppMemberElevatorDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: jianshuai
 * @Date: 2020-02-27 09:41
 */
@Service
public class MemberElevatorService {

    @Autowired
    private AppMemberElevatorDao appMemberElevatorDao;

}
