package com.ymkj.property.aspect;


import com.alibaba.fastjson.JSON;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 使用AOP统一处理Web请求日志
 */
@Aspect
@Component
public class WebControllerAop {

    //info、debug、error、warn、trane
    //比如在这里定义了INFO级别，则应用程序中所有DEBUG级别的日志信息将不被打印出来。
    // 程序会打印高于或等于所设置级别的日志，设置的日志等级越高，打印出来的日志就越少。

    private static final Logger log = LoggerFactory.getLogger(WebControllerAop.class);

    /**
     * 指定切点
     * 匹配 com.example.demo.controller包及其子包下的所有类的所有方法
     */
    @Pointcut("execution(public * com.ymkj.property.controller.*.*(..))")
    public void webLog() {
    }

    /**
     * 前置通知，方法调用前被调用
     *
     * @param joinPoint
     */
    @Before("webLog()")
    public void doBefore(JoinPoint joinPoint) {

//        log.info("我是前置通知!!!");
//        //获取目标方法的参数信息
//        Object[] obj = joinPoint.getArgs();
//        Signature signature = joinPoint.getSignature();
//        //代理的是哪一个方法
//        log.info("方法：" + signature.getDeclaringTypeName()+"."+signature.getName());
//
//        //AOP代理类的类（class）信息
//        signature.getDeclaringType();
//        MethodSignature methodSignature = (MethodSignature) signature;
//        String[] strings = methodSignature.getParameterNames();
//        log.info("参数名：" + Arrays.toString(strings));
//        log.info("参数值ARGS : " + Arrays.toString(joinPoint.getArgs()));
//        // 接收到请求，记录请求内容
//        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
//        HttpServletRequest req = attributes.getRequest();
//        // 记录下请求内容
//        log.debug("请求URL : " + req.getRequestURL().toString());
//        log.debug("HTTP_METHOD : " + req.getMethod());
//        log.debug("IP : " + req.getRemoteAddr());
//        System.out.println("CLASS_METHOD : " + joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());

    }


    /**
     * 处理完请求返回内容
     *
     * @param ret
     * @throws Throwable
     */
    @AfterReturning(returning = "ret", pointcut = "webLog()")
    public void doAfterReturning(Object ret) throws Throwable {
        // 处理完请求，返回内容

    }


    /**
     * 后置异常通知
     *
     * @param jp
     */
    @AfterThrowing("webLog()")
    public void throwss(JoinPoint jp) {
        System.out.println("方法异常时执行.....");
    }


    /**
     * 后置最终通知,final增强，不管是抛出异常或者正常退出都会执行
     *
     * @param jp
     */
    @After("webLog()")
    public void after(JoinPoint jp) {

    }


    /**
     * 环绕通知,环绕增强，相当于MethodInterceptor
     *
     * @param pjp
     * @return
     */
    @Around("webLog()")
    public Object arround(ProceedingJoinPoint pjp) throws Throwable{
        // 获取执行方法的类的名称（包名加类名）
        String className = pjp.getTarget().getClass().getName();
        String name = Thread.currentThread().getName();
        // 获取实例和方法
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        // 记录日志
        log.info(name+":"+className + "." + method.getName() + "() 执行");
//        Object[] args = pjp.getArgs();
//        log.info(name+":"+"Params\t===》\t" + JSON.toJSONString(args));
//        // 执行方法获取返回值
//        Object proceed = pjp.proceed();
//        // 记录日志
//        log.info(name+":"+"Returns\t===》\t" + JSON.toJSONString(proceed));

        try {
            Object o = pjp.proceed();
            return o;
        } catch (Throwable e) {
            e.printStackTrace();
            return null;
        }
    }



}
