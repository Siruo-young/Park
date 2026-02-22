package com.ymkj.property.entity.response;

import lombok.Builder;

/**
 * 常用返回码整理
 * 2017年10月12日15:33:32
 *
 * @author zheng
 */
public enum ResponseCode {

    /**
     * 执行成功
     */
    SUCCESS(200, "执行成功"),

    /**
     * 用户被注册
     */
    CREATED(201, "用户被注册"),

    /**
     * 重定向redirect
     */
    REDIRECT(302, "需要重定向"),

    /**
     * 重定向redirect
     */
    VISITREDIRECT(301, "需要重定向访客"),

    /**
     * 重定向redirect
     */
    NEWVISITREDIRECT(303, "新访客重定向访客"),

    /**
     * 参数错误
     */
    BAD_REQUEST(400, "参数错误"),

    /**
     * 未登录
     */
    UNAUTHORIZED(401, "未登录"),


    /**
     * 没有权限
     */
    ERROR_BROWSER(402, "不支持的浏览器"),

    /**
     * 没有权限
     */
    FORBIDDEN(403, "没有权限"),

    /**
     * 操作失败
     */
    EXPECTATION_FAILED(417, "操作失败"),

    /**
     * 系统异常
     */
    SERVER_ERROR(500, "系统异常"),

    /**
     * 用户名或密码错误
     */
    BAD_CREDENTIALS(1002, "用户名或密码错误"),

    /**
     * 用户被锁定
     */
    USER_LOCKED(1003, "用户被锁定"),

    /**
     * 用户不存在
     */
    NOTUSER(1004, "该用户不存在"),

    /**
     * 访客记录不存在
     */
    NOAUTHORITY(1006, "访问记录不存在，请重新输入"),

    /**
     * 用户登录过期
     */
    REDENTIALS_Expired(1005, "您的账户登录过期,请重新登录"),

    /**
     * 人脸机序号不存在
     */
    NOSUCKSERIAL(1008, "人脸机序号有误，请重新输入"),

    /**
     * 人脸机序号不存在
     */
    NODOORLIST(1009, "该用户暂无门禁"),
    ;
    public int code;

    public String reasonPhrase;

    ResponseCode() {

    }

    ResponseCode(int code, String reasonPhrase) {
        this.code = code;
        this.reasonPhrase = reasonPhrase;
    }

    public int code() {
        return code;
    }

    public String reasonPhrase() {
        return reasonPhrase;
    }

}
