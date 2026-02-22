package com.ymkj.property.entity.app.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-05 15:28
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplyEasyInfo {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 头像
     */
    private String photo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 申请状态（0待审核 1已通过 2已拒绝）
     */
    private Integer status;


}
