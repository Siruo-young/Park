package com.ymft.face_server.exception;

import lombok.Getter;

/**
 * @author zhengyue
 * @data 2019-03-15 16:46
 */
@Getter
public class FaceException extends Exception {

    private Integer code;

    private String message;

    FaceException() {
        super();
    }
    public FaceException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

}
