package com.ymkj.property.utils;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.response.ResponseBase;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStreamWriter;

/**
 * @author zhengyue
 * @data 2019-08-16 15:31
 */
@Slf4j
public class OutStreamWriteUtils {

    /**
     * 写出数据
     * @param response
     * @param base
     * @return
     */
    public static void write(HttpServletResponse response, ResponseBase base) {
        response.setContentType("application/json;charset=utf-8");
        try {
            ServletOutputStream out = response.getOutputStream();
            OutputStreamWriter ow = new OutputStreamWriter(out,"UTF-8");
            ow.write(JSONObject.toJSONString(base));
            ow.flush();
            ow.close();
        } catch (Exception e) {
            log.error("写出数据异常" + e);
        }
    }

}
