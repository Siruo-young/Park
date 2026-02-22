package com.ymft.ymft_ribbon;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@Slf4j
@RestController
public class TestController {

    @Autowired
    private RestTemplate restTemplate;


    @RequestMapping("/{path}")
    public String test(@PathVariable(value = "path") String path) {
        log.info("进来了！path:" + path);
        return restTemplate.getForObject("http://ymft-company/" + path, String.class);
    }


}
