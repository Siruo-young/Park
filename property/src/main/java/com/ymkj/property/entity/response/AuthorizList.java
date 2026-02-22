package com.ymkj.property.entity.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

/**
 * @Author: banban
 * @Date: 2019/8/29 14:44
 */
@Data
@AllArgsConstructor
public class AuthorizList {


    /**
     * 访问人头像地址
     */
    private String visitPhoto;

    /**
     * 访问人的姓名
     */
    private String VisitName;

    /**
     * 访问人的联系方式
     */
    private String VisitPhone;

    /**
     * 访问时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    /**
     * 被访人的姓名
     */
    private String VisiterName;

    /**
     * 访问记录id
     */
    private Integer visitId;

}
