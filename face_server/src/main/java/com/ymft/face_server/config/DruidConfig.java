package com.ymft.face_server.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-02-20 15:23
 */
@Configuration
public class DruidConfig {

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")//配置druid数据源 额外属性
    public DataSource druid() {
        return new DruidDataSource();
    }

    /**
     * 配置druid监控 配置一个管理后台的Servlet
     * @return
     */
    @Bean
    public ServletRegistrationBean statViewServlet() {
        ServletRegistrationBean bean = new ServletRegistrationBean(new StatViewServlet(), "/druid/*");
        Map<String, String> params = new HashMap<String, String>();
        params.put("loginUsername", "ymkj");//登录druid的用户名
        params.put("loginPassword", "druid");//登录druid的密码
//        params.put("allow", "");//允许谁登录，默认允许所有
//        params.put("deny", "");//拒绝谁登录
        bean.setInitParameters(params);
        return bean;
    }

    /**
     * 配置一个web监控的filter
     * @return
     */
    @Bean
    public FilterRegistrationBean webStatFilter() {
        FilterRegistrationBean filter = new FilterRegistrationBean();
        filter.setFilter(new WebStatFilter());
        filter.setUrlPatterns(Arrays.asList("/*"));
        Map<String, String> params = new HashMap<String, String>();
        params.put("exclusions", "*.js,*.css,druid/*");//登录druid的用户名
        filter.setInitParameters(params);
        return filter;
    }


}
