package com.ymkj.property.config;

import com.ymkj.property.interceptor.AppInterceptor;
import com.ymkj.property.interceptor.AppOpenIdInterceptor;
import com.ymkj.property.interceptor.LoginInterceptor;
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
    AppOpenIdInterceptor appOpenIdInterceptor;
    @Autowired
    AppInterceptor appInterceptor;

    @Value("${custom.card.disc}")
    private String disc;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //指向外部目录
        registry.addResourceHandler("img//**").addResourceLocations("file:" + "/face/imgProperty/");
        registry.addResourceHandler("/MP_verify_nqCBCJEsHZHDJrEl.txt").addResourceLocations("classpath:static/MP_verify_nqCBCJEsHZHDJrEl.txt");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/user", "/login/**", "/push/**", "/img/**", "/faceManager/**", "/app/**", "/MP_verify_nqCBCJEsHZHDJrEl.txt","/app/member/relation","/doc.html")
                .excludePathPatterns("/swagger-resources/**", "/webjars/**", "/v2/**", "/swagger-ui.html/**", "/record/saveRecord","/record/newSaveRecord","/record/faceRecord","/record/getPropertyDetail", "/app/pay/wx_chat_notive_url","/upload/**","/app/user/clearMember","/property/test","/largescreen/**","/personApply/getPhoto")   //排除swagger
        ;
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/faceMachine/**")
                .excludePathPatterns("/app/thirdManager/getPropertyDetail","/upload/**","/app/user/clearMember","/app/member/relation","/property/test","/personApply/getPhoto")
        ;
        registry.addInterceptor(appOpenIdInterceptor)
                .addPathPatterns("/app/page/home").addPathPatterns("/app/page/visiteHome")
                .excludePathPatterns("/app/user/clearSession","/upload/**","/app/user/clearMember","/app/member/relation","/personApply/getPhoto")
        ;
        registry.addInterceptor(appInterceptor)
                .addPathPatterns("/app/**")
                .excludePathPatterns("/app/page/home")
                .excludePathPatterns("/app/visitor/**")
                .excludePathPatterns("/app/user/getByUserId")
                .excludePathPatterns("/app/pay/wx_chat_notive_url")
                .excludePathPatterns("/app/thirdManager/getTotalPropertyList")
                .excludePathPatterns("/app/thirdManager/getPropertyDetail")
                .excludePathPatterns("/app/user/clearSession","/upload/**","/app/user/clearMember","/app/member/relation");
        ;

    }

}
