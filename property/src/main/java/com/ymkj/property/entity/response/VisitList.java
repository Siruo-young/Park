package com.ymkj.property.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-03-04 15:26
 */
@Data
@AllArgsConstructor
public class VisitList {

    //访问人的id
    private String visitname;

    //访问人的头像
    private String visitPhoto;

    //该条访问记录的id
    private Integer visiterId;

     //访问事由
    private String visitReason;

    //申请状态（0待审核 1已通过 2已拒绝）
    private Integer status;
}
