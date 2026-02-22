package com.ymft.face_server;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@EnableRetry
@CrossOrigin
@SpringBootApplication
@EnableEurekaClient
@EnableFeignClients//开启feigns
@EnableScheduling
@EnableAsync//启用异步
@EnableRabbit
public class FaceServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FaceServerApplication.class, args);
	}



}
