package com.ymkj.property.interceptor;


import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.service.AppUserService;
import com.ymkj.property.utils.OutStreamWriteUtils;
import lombok.extern.log4j.Log4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * @author zhengyue
 * @data 2019-07-30 16:25
 */
@Log4j
@Component
public class AppInterceptor implements HandlerInterceptor {

    @Autowired
    private AppUserService appUserService;
    @Value("${custom.service.url}")
    private String serviceUrl;
    @Value("${spring.profiles.active}")
    private String active;

    /**
     * preHandle方法是进行处理器拦截用的，顾名思义，该方法将在Controller处理之前进行调用，SpringMVC中的Interceptor拦截器是链式的，可以同时存在
     * 多个Interceptor，然后SpringMVC会根据声明的前后顺序一个接一个的执行，而且所有的Interceptor中的preHandle方法都会在
     * Controller方法调用之前调用。SpringMVC的这种Interceptor链式结构也是可以进行中断的，这种中断方式是令preHandle的返
     * 回值为false，当preHandle的返回值为false的时候整个请求就结束了。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object arg2) throws Exception {
        HttpSession session = request.getSession();
        String agent = request.getHeader("User-Agent").toLowerCase();//获取浏览器标志
        if (request.getRemoteAddr().contains("192.168") && active.equalsIgnoreCase("dev")) {
            AppUser appUser = appUserService.getById(11361);
            session.setAttribute("appUser", appUser);
            return true;
        }
        if (agent.contains("micromessenger")) {//表示是微信扫码
            String openId = request.getHeader("openid");
            String propertyId = request.getHeader("propertyId");
            String ifVisitor = request.getHeader("IfVisitor");
            if (propertyId == null) {
                OutStreamWriteUtils.write(response, ResponseBase.expectationFailed("缺少物业id！"));
                return false;
            }
            if (StringUtils.isNotBlank(openId)) {
                AppUser appUser = appUserService.getByOpenidAndPropertyId(openId, Integer.parseInt(propertyId));
                if (appUser != null) {
                    session.setAttribute("appUser", appUser);
                    if (ifVisitor.equals("1") || Integer.valueOf(ifVisitor) == 1) {
                        session.setAttribute("IfVisitor", "1");
                    } else if (ifVisitor.equals("2") || Integer.valueOf(ifVisitor) == 2) {
                        session.setAttribute("IfVisitor", "2");
                    } else {
                        session.setAttribute("IfVisitor", "3");
                    }
                    return true;
                } else {
                    if (ifVisitor.equals("1") || Integer.valueOf(ifVisitor) == 1) {
                        //说明是访客
                        //说明是访客
                        session.setAttribute("IfVisitor", "1");
                        ResponseBase responseBase = ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId + "&ifVisitor=" + ifVisitor, 1);
                        log.info("code" + responseBase.getCode());
                        OutStreamWriteUtils.write(response, responseBase);
                        return false;
                    } else if (ifVisitor.equals("3") || Integer.valueOf(ifVisitor) == 3) {
                        //说明是派出所访客
                        //说明是派出所访客
                        session.setAttribute("IfVisitor", "3");
                        ResponseBase responseBase = ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId + "&ifVisitor=" + ifVisitor, 3);
                        log.info("code" + responseBase.getCode());
                        OutStreamWriteUtils.write(response, responseBase);
                        return false;
                    }
                    OutStreamWriteUtils.write(response, ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId, 2));
                    return false;
                }
            } else {
                if (ifVisitor.equals("1") || Integer.valueOf(ifVisitor) == 1) {
                    session.setAttribute("IfVisitor", "1");
                    //说明是访客
                    ResponseBase responseBase = ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId, 1);
                    log.info("code" + responseBase.getCode());
                    OutStreamWriteUtils.write(response, responseBase);
                    return false;
                } else if (ifVisitor.equals("3") || Integer.valueOf(ifVisitor) == 3) {
                    //说明是派出所访客
                    //说明是派出所访客
                    session.setAttribute("IfVisitor", "3");
                    ResponseBase responseBase = ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId + "&ifVisitor=" + ifVisitor, 3);
                    log.info("code" + responseBase.getCode());
                    OutStreamWriteUtils.write(response, responseBase);
                    return false;
                }
                OutStreamWriteUtils.write(response, ResponseBase.redirect(serviceUrl + "/app/page/home?propertyId=" + propertyId, 2));
                return false;
            }
        } else {
            ResponseBase base = new ResponseBase(ResponseCode.ERROR_BROWSER, "请使用微信扫码登录！");
            OutStreamWriteUtils.write(response, base);
            return false;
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


}
