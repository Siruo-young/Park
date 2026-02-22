package com.ymft.ymft_image.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

@Configuration
public class MyWebMvcConfigurerAdapter extends WebMvcConfigurerAdapter {
    @Value("${face.rootPath}")
    private String rootPath;
    @Value("${face.sonPath}")
    private String sonPath;


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //指向外部目录
        registry.addResourceHandler("img//**").addResourceLocations("file:" + rootPath + sonPath);
        super.addResourceHandlers(registry);
    }


}
