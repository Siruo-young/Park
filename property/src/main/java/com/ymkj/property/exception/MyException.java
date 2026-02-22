package com.ymkj.property.exception;

import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import lombok.Getter;

/**
 * @author zhengyue
 * @data 2019-03-15 16:46
 */
@Getter
public class MyException extends Exception {

    private Integer code;

    private String message;

    MyException() {
        super();
    }
    public MyException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public MyException(ResponseCode code) {
        super(code.reasonPhrase());
        this.code = code.code();
        this.message = code.reasonPhrase();
    }

    public MyException(ResponseBase base) {
        super(base.getMessage());
        this.code = base.getCode();
        this.message = base.getMessage();
    }

}
