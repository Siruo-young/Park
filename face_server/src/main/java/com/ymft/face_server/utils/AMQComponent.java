package com.ymft.face_server.utils;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class AMQComponent {

    @Autowired
    private AmqpTemplate amqpTemplate;


    public  void  send(String msg) {
        System.out.println(msg);
        amqpTemplate.convertAndSend("pushQueue", msg);
    }

//    @RabbitListener(queues = "pushQueue")
//    public void receiveQueue(String msg) {
//        System.out.println("接受到：" + msg);
//        //pushQueue
//    }

    //2. 自动创建队列
//    @RabbitListener(queuesToDeclare = @Queue("pushQueue"))
//    public void process2(String message) {
//        System.out.println("接受到消息："+message);
//    }


}
