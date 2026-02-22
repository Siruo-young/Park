package com.ymft.face_server.interceptor;

import com.alibaba.fastjson.JSON;
import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.service.ApplicationCompanyService;
import com.ymft.face_server.utils.SignUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-23 15:26
 */
@Slf4j
@Component
public class AppInterceptor implements HandlerInterceptor {

    @Autowired
    private ApplicationCompanyService applicationCompanyService;

    /**
     * preHandle方法是进行处理器拦截用的，顾名思义，该方法将在Controller处理之前进行调用，SpringMVC中的Interceptor拦截器是链式的，可以同时存在
     * 多个Interceptor，然后SpringMVC会根据声明的前后顺序一个接一个的执行，而且所有的Interceptor中的preHandle方法都会在
     * Controller方法调用之前调用。SpringMVC的这种Interceptor链式结构也是可以进行中断的，这种中断方式是令preHandle的返
     * 回值为false，当preHandle的返回值为false的时候整个请求就结束了。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object arg2) throws Exception {
        String phone = request.getHeader("phone");
        Enumeration<String> enu = request.getParameterNames();
        Map<String, String> data = new HashMap<String, String>();
        String sign = "";
        while (enu.hasMoreElements()) {
            String paraName = (String) enu.nextElement();
            if ("sign".equalsIgnoreCase(paraName)) {
                sign = request.getParameter(paraName);
            } else {
                data.put(paraName, request.getParameter(paraName));
            }
        }
        ApplicationCompany company = applicationCompanyService.findByPhone(phone);
        if (company == null || StringUtils.isBlank(company.getPrivateKey())) {
            return writeResponseBase(response, ResponseBase.expectationFailed("该手机号尚未注册！"));
        }
        if (company.getStatus() == null || company.getStatus() == 0) {
            return writeResponseBase(response, ResponseBase.expectationFailed("该账号已被停用！"));
        }
        String mySign = SignUtils.generateSignature(data, company.getPrivateKey(), SignUtils.SignType.HMACSHA256);
        log.info("数据：" + data);
        log.info("秘钥:" + company.getPrivateKey());
        log.info("mySign=" + mySign);
        log.info("sign=" + sign);
        if (StringUtils.isNotBlank(mySign) && mySign.equalsIgnoreCase(sign)) {
            request.setAttribute("appId", company.getId());
            return true;
        } else {
            return writeResponseBase(response, ResponseBase.expectationFailed("签名错误！"));
        }
    }

    public static void main(String[] args) {
        Map<String, String> data = new HashMap<String, String>();
        data.put("serialNumber","C13051E01212162");
        try {
            String mySign = SignUtils.generateSignature(data, "f76e0075-d26b-419f-87db-269352263622", SignUtils.SignType.HMACSHA256);
            System.out.println(mySign);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 这个方法只会在当前这个Interceptor的preHandle方法返回值为true的时候才会执行。postHandle是进行处理器拦截用的，它的执行时间是在处理器进行处理之
     * 后，也就是在Controller的方法调用之后执行，但是它会在DispatcherServlet进行视图的渲染之前执行，也就是说在这个方法中你可以对ModelAndView进行操
     * 作。这个方法的链式结构跟正常访问的方向是相反的，也就是说先声明的Interceptor拦截器该方法反而会后调用，这跟Struts2里面的拦截器的执行过程有点像,
     * 只是Struts2里面的intercept方法中要手动的调用ActionInvocation的invoke方法，Struts2中调用ActionInvocation的invoke方法就是调用下一个Interceptor
     * 或者是调用action，然后要在Interceptor之前调用的内容都写在调用invoke之前，要在Interceptor之后调用的内容都写在调用invoke方法之后。
     */
    @Override
    public void postHandle(HttpServletRequest arg0, HttpServletResponse arg1, Object arg2, ModelAndView arg3)
            throws Exception {
//		System.out.println("这是请求执行后，视图渲染前执行的");

    }

    /**
     * 该方法也是需要当前对应的Interceptor的preHandle方法的返回值为true时才会执行。该方法将在整个请求完成之后，也就是DispatcherServlet渲染了视图执行，
     * 这个方法的主要作用是用于清理资源的，当然这个方法也只能在当前这个Interceptor的preHandle方法的返回值为true时才会执行。
     */
    @Override
    public void afterCompletion(HttpServletRequest arg0, HttpServletResponse arg1, Object arg2, Exception arg3)
            throws Exception {
//		System.out.println("这是api视图渲染后执行的");
    }

    /**
     * 写出数据
     *
     * @param response
     * @param base
     * @return
     */
    public static boolean writeResponseBase(HttpServletResponse response, ResponseBase base) {
        ServletOutputStream out = null;
        try {
            out = response.getOutputStream();
            OutputStreamWriter ow = new OutputStreamWriter(out, "UTF-8");
            ow.write(JSON.toJSONString(base));
            ow.flush();
            ow.close();
        } catch (IOException e) {
            log.error("写出数据异常：" + e);
        }
        return false;
    }

}
