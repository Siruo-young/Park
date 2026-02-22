package com.ymft.system;

import com.ymft.common.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

//@Configuration
public class SystemConfig extends WebMvcConfigurationSupport {

    @Autowired
    private JwtInterceptor jwtInterceptor;
    @Value("${login.interceptor.enabled}")
    private Boolean enabledInterceptor;

    /**
     * 添加拦截器的配置
     */
    @Override
    protected void addInterceptors(InterceptorRegistry registry) {
        //1.添加自定义拦截器
        if (enabledInterceptor) {
            registry.addInterceptor(jwtInterceptor).
                    addPathPatterns("/**").//2.指定拦截器的url地址
                    excludePathPatterns("/sys/login", "/frame/register/**");//3.指定不拦截的url地址
        }
    }
}
