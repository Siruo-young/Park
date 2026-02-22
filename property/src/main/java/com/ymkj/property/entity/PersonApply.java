package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.entity.app.Member;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-25 9:46
 */
@Data
@Entity
@Table(name = "person_apply")
public class PersonApply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 用户id(对应用户的userId)
     */
    private Integer userId;

    /**
     * 对应appuser表的id
     */
    private Integer appUserId;

    /**
     * 申请人信息 id
     */
    private Integer memberId;

    /**
     * 身份证照片
     */
    private String idCardPhoto;

    /**
     * 头像地址
     */
    private String photo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别（0男 1女）
     */
    private Integer sex;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 申请通行的 人脸机id
     */
    private String faceIds;

    /**
     * 申请通行的 人脸机的名字
     */
    private String faceNames;

    /**
     * 申请通行的 人脸机的名字
     */
    private String facePositions;

    /**
     * 申请状态（0待审核 1已通过 2已拒绝）
     */
    private Integer status;

    /**
     * 审核状态（0审核中，1已通过 2已拒绝）
     */
    private Integer checkStatus;
    /**
     * 拒绝原因（若同意则为空）
     */
    private String reason;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 申请角色（0超级管理员公司用，1平台/经销商，2物业集团、3物业公司,4企业, 5家庭, 6，用户（公司成员或家庭成员） 7,物业员工）
     */
    private Integer applyRoleId;

    /**
     * 申请角色为用户下的propertyId
     */
    private Integer companyId;

    /**
     * 申请职位
     */
    private String job;

    /**
     * 关系（由后台获取）
     */
    @Column(name = "related",
            columnDefinition = "bigint(2) COMMENT '关系'")
    private Integer related;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.createTime = new Date();
    }


    public PersonApply() {
    }

    public PersonApply(Member member, String faceIds,String faceNames,String facePositions) {
        this.userId = member.getUserId();
        this.memberId = member.getId();
        this.photo = member.getPhoto();
        this.name = member.getName();
        this.sex = member.getSex();
        this.cardId = member.getCardId();
        this.phone = member.getPhone();
        this.facePositions=facePositions;
        this.faceIds = faceIds;
        this.status = 0;
        this.createTime = new Date();
        this.propertyId=member.getPropertyId();
        this.faceNames=faceNames;
    }
}
