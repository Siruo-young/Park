package com.ymft.face_server.entity.face;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-10 11:05
 */
@Data
@Entity
@Table(name = "record")
public class Record {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 人脸机序列号
     */
    private String serialNumber;

    /**
     * 记录id 用于清除人脸机内部记录
     */
    private String recordId;

    /**
     * 人员id （若人证对比通过的则无此信息）
     */
    private String userId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 体温
     */
    private String personTemperature;

    /**
     * 性别(0男1女)
     */
    private String sex;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 时间
     */
    private Date time;

    /**
     * 认证结果 false认证失败 true认证成功
     */
    private Boolean result;

    /**
     * 相似度
     */
    private Integer similarity;

    /**
     * 图片地址
     */
    private String photo;

    /**
     * 人脸机进出方向(0：不区分  1：进口  2： 出口)
     */
    private String direction;



}
