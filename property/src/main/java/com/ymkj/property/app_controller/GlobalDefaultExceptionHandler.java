package com.ymkj.property.app_controller;

import com.ymkj.property.entity.response.ResponseBase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;

/**
 * 1、新建一个class，这里取名为GlobalDefaultExceptionHandler
 * 2、在class上添加注解@ControllerAdvice
 * 3、在class中添加一个方法
 * 4、在方法上添加@ExceptionHandler拦截相应的异常信息
 * 5、如果返回的是view--方法的返回值是ModelAndView;
 * 6、若果返回的是String或者是Json数据，name需要在方法上添加@ResponseBody
 */
@Slf4j
@ControllerAdvice
public class GlobalDefaultExceptionHandler {
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseBase defaultExceptionHandler(HttpServletRequest servletRequest, Exception e) throws UnsupportedEncodingException {
        String method = servletRequest.getMethod();
        log.info("错误信息：" + e.getMessage());
        log.info("方法请求方式：" + method);
        log.info("方法接口名："+ servletRequest.getRequestURI());
        log.info("对不起，服务器异常了!!!");
        return ResponseBase.expectationFailed("对不起，当前操作人数过多，请稍后重试。");

    }
}

