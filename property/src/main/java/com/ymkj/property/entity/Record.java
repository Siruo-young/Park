package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-25 14:37
 */
@Data
@Entity
@Table(name = "record")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Record {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 访问人的id
     */
    private Integer visitId;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 体温
     */
    private String temp;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 人脸机唯一标识
     */
    private String serialNumber;

    /**
     * 通行时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 通行位置
     */
    private String recordAddress;

    /**
     * 通行照片
     */
    private String photo;

    /**
     * 通行类型（0常驻 1访客 2认证对比）
     */
    private Integer recordType;

    /**
     * 对应的公司或房东的propertyId
     */
    private String thirdPropertyId;

    /**
     * 人脸机进出方向(0：不区分  1：进口  2： 出口)
     */
    private String direction;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 访问人
     */
    @Transient
    private String visitName;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.createAt = this.updateAt = new Date();
    }

    /**
     * 触发jpa update代码需要执行的逻辑
     */
    @PreUpdate
    public void preUpdate() {
        this.updateAt = new Date();
    }

}
