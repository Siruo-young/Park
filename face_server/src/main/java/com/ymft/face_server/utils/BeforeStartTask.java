//package com.ymft.face_server.utils;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//
///**
// * @Author: lemon
// * @Date: 2019/10/10 17:31
// */
//@Component
//public class BeforeStartTask {
//    public BeforeStartTask(){
//        System.out.println("我最先执行");
//    }
//
//    @Autowired
//    private FaceMachineStatus faceMachineStatus;
//    /**
//     *我第三个个执行
//     */
//    @PostConstruct
//    private void init(){
//        try {
//            Thread.sleep(20000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        faceMachineStatus.getStatus();
//        System.out.println("自启动开始");
//    }
//
//
//}
