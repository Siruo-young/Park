package com.ymft.face_server.entity.face;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;

/**
 * @author zhengyue
 * @data 2019-07-02 10:08
 */
@Data
@Entity
@Table(name = "passenger")
@ToString
@AllArgsConstructor
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JSONField(serialize = false)
    private Integer id;

    /**
     * 通行人员的唯一id 可以使用uuid 不可为空
     */
    @JSONField(name="UserID")
    private String userId;

    /**
     * 人员姓名
     */
    @JSONField(name="Name")
    private String name;

    /**
     * 人员性别(man:男 woman:女)
     */
    @JSONField(name="Sex")
    private String sex;

    /**
     * 证件号码（身份证号码，不可为空，可以随便填）
     */
    @JSONField(name="CardID")
    private String cardId;

    /**
     * 名单类型 0:黑名单 1:白名单 2:其它
     */
    @JSONField(name="Type")
    private Integer type;

    /**
     * 有效期限(2017/01/01 01:01:01-2017/12/31 23:59:59)
     */
    @JSONField(name="ValidityTime")
    private String validityTime;

    /**
     * 图片绝对链接地址
     */
    @JSONField(name="Photo")
    private String photo;

    /**
     * 人脸机状态
     */
    @JSONField(serialize = false)
    private Boolean status;

    /**
     * 错误信息
     */
    @JSONField(serialize = false)
    private String message;

    public Passenger() {
    }
}
