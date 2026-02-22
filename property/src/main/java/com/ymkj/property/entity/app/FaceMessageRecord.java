package com.ymkj.property.entity.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/22 17:44
 */

@Builder
@Data
@Entity
@Table(name = "faceMessageRecord")
@AllArgsConstructor
public class FaceMessageRecord {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "userId",
            columnDefinition = ("varchar(20) COMMENT '用户id'"))
    private String userId;


    @Column(name = "serialNumbers",
            columnDefinition = ("varchar(20) COMMENT '人脸机序列号'"))
    private String serialNumbers;

    @Column(name = "name",
            columnDefinition = ("varchar(255) COMMENT '姓名'"))
    private String name;

    @Column(name = "sex",
            columnDefinition = ("varchar(6) COMMENT '性别'"))
    private String sex;

    @Column(name = "cardId",
            columnDefinition = ("varchar(255) COMMENT '身份证号码'"))
    private String cardId;

    @Column(name = "start",
            columnDefinition = ("varchar(100) COMMENT '开始时间'"))
    private String start;

    @Column(name = "end",
            columnDefinition = ("varchar(100) COMMENT '结束时间'"))
    private String end;

    @Column(name = "imgUrl",
            columnDefinition = ("varchar(255) COMMENT '人脸照片地址'"))
    private String imgUrl;

    @Column(name = "type",
            columnDefinition = ("varchar(255) COMMENT '类型'"))
    private String type;

    @Column(name = "dateTime",
            columnDefinition = ("varchar(255) COMMENT '有效时间'"))
    private String dateTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;


}
