package com.ymkj.property.entity.request;

import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-08-02 16:10
 */
@Data
public class PersonDoorApply {

    /**
     * 申请通行的人脸机ids
     */
    private String faceIds;

    /**
     * 申请通行的成员id
     */
    private Integer memberId;

}
