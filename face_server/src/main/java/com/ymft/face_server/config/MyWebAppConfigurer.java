package com.ymft.face_server.config;

import com.ymft.face_server.interceptor.AppInterceptor;
import com.ymft.face_server.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author zhengyue
 * @data 2019-04-09 14:13
 */
@Configuration
public class MyWebAppConfigurer implements WebMvcConfigurer {

    @Autowired
    LoginInterceptor loginInterceptor;
    @Autowired
    AppInterceptor appInterceptor;
    @Value("${custom.card.disc}")
    private String disc;

    @Value("${custom.face.rootPath}")
    private String rootPath;
    //图片存放根目录下的子目录
    @Value("${custom.face.sonPath}")
    private String sonPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //指向外部目录
        registry.addResourceHandler("img//**").addResourceLocations("file:" + "/face/imgrecord/");
        //指向外部目录
        registry.addResourceHandler("faceImg//**").addResourceLocations("file:" + rootPath + sonPath);

    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(loginInterceptor)
//                .addPathPatterns("/**")
//                .excludePathPatterns("/user/**", "/login/**", "/faceServer/**", "/img/**", "/message/**", "/test/**")
//                .excludePathPatterns("/swagger-resources/**", "/webjars/**", "/v2/**", "/swagger-ui.html/**")//排除swagger
//        ;

        registry.addInterceptor(appInterceptor)
                .addPathPatterns("/app/**")
        ;

    }



}
