package com.ymkj.property.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @Author: lemon
 * @Date: 2020/2/25 8:55
 */

@Slf4j
@Component
@EnableScheduling
public class TestSchedule {

    //@Scheduled(cron = "0/59 * * * * ?")
    public void tets(){
        System.out.println("定时任务测试");
    }


}
