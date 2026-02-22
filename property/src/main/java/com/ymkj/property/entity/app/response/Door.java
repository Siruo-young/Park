package com.ymkj.property.entity.app.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-05 17:52
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Door {

    private Integer id;

    /**
     * 门禁名称
     */
    private String name;
    /**
     * 门禁位置
     */
    private String position;

    /**
     * 允许通行开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;

    /**
     * 允许通行结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;


}
