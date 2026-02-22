package com.ymkj.property.entity.response;

import com.ymkj.property.exception.MyException;
import lombok.Data;
import org.apache.commons.lang.StringUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class ResponseBase implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 返回消息代码
     */
    private Integer code;
    /**
     * 返回消息
     */
    private String message;
    /**
     * 返回数据
     */

    private Object data;

    public ResponseBase() {

    }

    public ResponseBase(ResponseCode responseCode) {
        this.code = responseCode.code;
        this.message = responseCode.reasonPhrase;
    }

    public ResponseBase(MyException e) {
        this.code = e.getCode();
        this.message = e.getMessage();
    }

    public ResponseBase(ResponseCode responseCode, String msg) {
        this.code = responseCode.code;
        if (StringUtils.isNotBlank(msg)) {
            this.message = msg;
        } else {
            this.message = responseCode.reasonPhrase;
        }
    }

    /**
     * 成功返回
     * @return
     */
    public static ResponseBase success() {
        ResponseBase base = new ResponseBase(ResponseCode.SUCCESS);
        return base;
    }

    /**
     * 失败返回
     * @return
     */
    public static ResponseBase expectationFailed(String msg) {
        ResponseBase base = new ResponseBase(ResponseCode.EXPECTATION_FAILED, msg);
        return base;
    }

    /**
     * 成功返回
     * @return
     */
    public static ResponseBase success(Object data) {
        ResponseBase base = new ResponseBase(ResponseCode.SUCCESS);
        base.data = data;
        return base;
    }

    /**
     * 成功返回
     * @return
     */
    public static ResponseBase success(String name, Object value) {
        ResponseBase base = new ResponseBase(ResponseCode.SUCCESS);
        Map<String, Object> data = new HashMap<String, Object>(1);
        data.put(name, value);
        base.data = data;
        return base;
    }

    /**
     * 重定向
     * @param url
     * @return
     */
    public static ResponseBase redirect(String url,Integer ifVisit) {
        ResponseBase base = null;
        if (ifVisit==1){
            //说明是访客
            base = new ResponseBase(ResponseCode.VISITREDIRECT);
        }else if (ifVisit==3){
            base = new ResponseBase(ResponseCode.NEWVISITREDIRECT);
        }else {
            base = new ResponseBase(ResponseCode.REDIRECT);
        }
        base.data = url;
        return base;
    }

}
