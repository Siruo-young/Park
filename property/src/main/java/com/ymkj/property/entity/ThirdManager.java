package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/12 16:20
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "thirdManager")
public class ThirdManager {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "userId",
            columnDefinition = ("bigint(5) COMMENT 'app_user的ID'"))
    private Integer userId;

    @Column(name = "propertyId",
            columnDefinition = "bigint(5) COMMENT '所申请的物业id'")
    private Integer propertyId;

    @Column(name = "applyRole",
            columnDefinition = "bigint(2) COMMENT '申请角色，4企业(商业型)，5家庭(社区型)'")
    private Integer applyRole;

    @Column(name = "cardId",
            columnDefinition = "bigint(30) COMMENT '身份证号码'")
    private String cardId;

    @Column(name = "name",
            columnDefinition = ("varchar(255) COMMENT '公司名称/户主姓名'"))
    private String name;

    @Column(name = "legalPerson",
            columnDefinition = ("varchar(50) COMMENT '法人姓名'"))
    private String legalPerson;

    @Column(name = "headPhoto",
            columnDefinition = ("varchar(255) COMMENT '法人照片'"))
    private String headPhoto;

    /**
     * 法人身份证照片
     */
    @Column(name = "legalPerIdCard",
            columnDefinition = ("varchar(255) COMMENT '法人身份证照片'"))
    private String legalPerIdCard;

    @Column(name = "phone",
            columnDefinition = ("varchar(50) COMMENT '联系方式'"))
    private String phone;

    @Column(name = "area",
            columnDefinition = ("varchar(500) COMMENT '省市区'"))
    private String area;

    @Column(name = "address",
            columnDefinition = ("varchar(500) COMMENT '物业详细地址'"))
    private String address;

    @Column(name = "dataPhoto",
            columnDefinition = ("varchar(255) COMMENT '凭证，入住相关资料照片或房产证照片'"))
    private String dataPhoto;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    @Column(name = "status",
            columnDefinition = "bigint(5) COMMENT '申请状态，0待审核 1已通过 2已拒绝'")
    private Integer status;

    @Column(name = "reason",
            columnDefinition = ("varchar(255) COMMENT '拒绝原因（若同意则为空）'"))
    private String reason;

    @Column(name = "branchList",
            columnDefinition = ("varchar(255) COMMENT '部门列表'"))
    private String branchList;

    /**
     * 总面积
     */
    @Column(name = "totalArea",
            columnDefinition = ("varchar(255) COMMENT '总面积'"))
    private  String totalArea;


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

    public ThirdManager(PersonApply personApply){

    }

    /**
     * 幢
     */
    private String building;
    /**
     * 层
     */
    private String floor;

}
