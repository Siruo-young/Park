package com.ymkj.property.interceptor;

import com.alibaba.fastjson.JSON;
import com.ymft.common.utils.HttpUtils;
import com.ymkj.property.dao.PropertyDao;
import com.ymkj.property.dao.TokenDao;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.login.Token;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.utils.DateUtils;
import lombok.extern.log4j.Log4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-04-09 13:10
 */
@Log4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Value("${custom.login.outtime}")
    Integer outTime;

    @Autowired
    private TokenDao tokenDao;
    @Autowired
    private PropertyDao propertyDao;

    /**
     * preHandle方法是进行处理器拦截用的，顾名思义，该方法将在Controller处理之前进行调用，SpringMVC中的Interceptor拦截器是链式的，可以同时存在
     * 多个Interceptor，然后SpringMVC会根据声明的前后顺序一个接一个的执行，而且所有的Interceptor中的preHandle方法都会在
     * Controller方法调用之前调用。SpringMVC的这种Interceptor链式结构也是可以进行中断的，这种中断方式是令preHandle的返
     * 回值为false，当preHandle的返回值为false的时候整个请求就结束了。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object arg2) throws Exception {
        String tokenStr = request.getHeader("Authorization");//从请求头中获取数据
        response.setHeader("Content-type", "text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String ipAddress = HttpUtils.getIpAddress(request);
        if (StringUtils.isBlank(ipAddress)) {//判断ip是否为空
            log.warn("请求被拦截:未获取到ip地址!");
            ResponseBase base = new ResponseBase(ResponseCode.BAD_REQUEST, "未获取到ip地址!");
            out.print(JSON.toJSONString(base));
            return false;
        }
        if (StringUtils.isBlank(tokenStr)) {//判断token为空时则取cookie中获取
            tokenStr = HttpUtils.getCookieValue("token", request);
        }
        if (StringUtils.isBlank(tokenStr)) {//如果token为空,则返回false
            ResponseBase base = new ResponseBase(ResponseCode.UNAUTHORIZED);
            out.print(JSON.toJSONString(base));
            return false;
        }
        Token token = tokenDao.findTopByTokenOrderByIdDesc(tokenStr);//获取现有token
        if (token == null) {
            Token oldToken = tokenDao.findTopByOldTokenOrderByIdDesc(tokenStr);//获取之前的token
            ResponseBase base = null;
            if (oldToken != null) {
                String msg = "您的账户在:" + DateUtils.dateFormatCommonly(oldToken.getLastRequestDate())
                        + " 被:" + oldToken.getIp() + "登录，如果不是本人登录，请立即更改密码。";
                base = new ResponseBase(ResponseCode.REDENTIALS_Expired, msg);
            } else {
                base = new ResponseBase(ResponseCode.UNAUTHORIZED);
            }
            out.print(JSON.toJSONString(base));
            return false;
        } else {
            long dTime = new Date().getTime() - token.getLastRequestDate().getTime();
            if (dTime > outTime * 60 * 1000) {
                ResponseBase base = new ResponseBase(ResponseCode.REDENTIALS_Expired);
                out.print(JSON.toJSONString(base));
                return false;
            } else {
                Property property = propertyDao.findById(token.getPropertyId()).get();
                if (property == null) {
                    ResponseBase base = new ResponseBase(ResponseCode.REDENTIALS_Expired, "物业不存在！");
                    out.print(JSON.toJSONString(base));
                    return false;
                } else if (property.getStatus() == 0) {
                    ResponseBase base = new ResponseBase(ResponseCode.REDENTIALS_Expired, "该物业已被停用！");
                    out.print(JSON.toJSONString(base));
                    return false;
                }
                token.setLastRequestDate(new Date());
                tokenDao.save(token);//更新最后访问时间
                request.setAttribute("userId", token.getUserId());
                request.setAttribute("propertyId", token.getPropertyId());
                request.setAttribute("username", token.getUsername());
                request.setAttribute("roleId", token.getRoleId());
                response.reset();//不加reset 会报错误:getWriter() has already been called for this response
                return true;
            }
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
