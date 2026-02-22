package com.ymft.scenic_spot;

import com.ymft.common.utils.IdWorker;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.context.annotation.Bean;

//1.配置springboot的包扫描
@SpringBootApplication(scanBasePackages = "com.ymft")
//2.配置jpa注解的扫描
@EntityScan(basePackages = {"com.ymft.domain.scenic_spot", "com.ymft.domain.ticket"})
@EnableEurekaClient
public class ScenicSpotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScenicSpotApplication.class, args);
    }

    @Bean
    public IdWorker idWorker() {
        return new IdWorker();
    }

}
