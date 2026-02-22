package com.ymkj.property.entity.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author: banban
 * @Date: 2019/9/2 10:28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecordDetail {


    //访问人的姓名
    private String visitname;

    //访问人的手机号码
    private String visitPhone;

    //访问时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date visitTime;

    //访问地点
    private String visitPlace;

    //访问地点
    private String visitPhoto;



}
