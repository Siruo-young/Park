package com.ymkj.property.entity.request;

import io.swagger.models.auth.In;
import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-07-25 18:03
 */
@Data
public class AddBlacklist {

    /**
     * 通行记录或者访客id
     */
    private Integer id;

    /**
     * 类型（record、visitor,person）
     */
    private String type;

    /**
     * 禁止通行的人脸机 若为空则 禁止所有人脸机通行
     */
    private String faceIds;

    /**
     * 加入黑名单的原因
     */
    private String reason;


}
