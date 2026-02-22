package com.ymkj.property.handler;

import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 自定义的公共异常处理器
 * 1.声明异常处理器
 * 2.对异常统一处理
 */
@ControllerAdvice
public class BaseExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ResponseBase error(HttpServletRequest request, HttpServletResponse response, Exception e) {
        e.printStackTrace();
        if (e.getClass() == MyException.class) {
            //类型转型
            MyException ce = (MyException) e;
            ResponseBase base = new ResponseBase();
            base.setCode(ce.getCode());
            base.setMessage(ce.getMessage());
            return base;
        } else {
            ResponseBase base = new ResponseBase(ResponseCode.SERVER_ERROR);
            return base;
        }
    }
}
