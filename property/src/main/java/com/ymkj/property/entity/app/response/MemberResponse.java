package com.ymkj.property.entity.app.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-08-09 14:36
 */
@Data
@AllArgsConstructor
public class MemberResponse {

    /**
     * id
     */
    private Integer id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 照片
     */
    private String photo;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 性别(0男 1女)
     */
    private Integer sex;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 关系（由后台获取）
     */
    private String related;

    public MemberResponse() {
    }
}
