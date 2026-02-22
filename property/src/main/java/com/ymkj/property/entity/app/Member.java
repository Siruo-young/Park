package com.ymkj.property.entity.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.utils.SexUtils;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-01 14:17
 */
@Data
@Entity
@Table(name = "app_member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 属于哪个用户id
     */
    private Integer userId;

    /**
     * 发起人的appUserId，对应personApply的userId
     */
    private Integer initiatorId;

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
     * 允许通行的 人脸机id
     */
    private String faceIds;

    @Column(name = "job",
            columnDefinition = ("varchar(30) COMMENT '员工所属部门'"))
    private String job;

    /**
     * 性别(0男 1女)
     */
    private Integer sex;

    /**
     * 人脸机保存的该成员的id
     */
    private String faceMachineId;

    /**
     * 该member对应的appUser表的id
     */
    private Integer appUserId;

    /**
     * 是否考勤人员,0需要，1不需要
     */
    private Integer ifNeedCheck;

    /**
     * 对应班次Id
     */
    private Integer checkClassId;

    /**
     * 对应班次名称
     */
    private String checkClassName;

    /**
     * 对应考勤规则
     */
    private Integer checkRules;

    /**
     * 录入时间
     */
    private String addCheckDate;
    /**
     * 考勤规则名称
     */
    private String checkRuleName;

    /**
     * 获取性别
     * @return
     */
    public String gainSexName() {
//        性别（0男 1女）
        return SexUtils.getSex(sex);
    }
    /**
     * 联系方式
     */
    private String phone;
    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 该业主的的父id
     */
    private Integer fatherPropertyId;


    /**
     * 身份证照片
     */
    private String idCardPhoto;

    /**
     * 是否已经认证
     */
    private String ifAuth;


    /**
     * 允许通行的 人脸机的名字
     */
    @Transient
    private String faceMachineNames;

    /**
     * 开始时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /**
     * 结束时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 关系（由后台获取）
     */
    private Integer related;

    public String gainNickname() {
        if (name == null) {
            return "无名氏";
        }
        String surname = name.substring(0, 1);
        if (sex == null) {
            return surname + "**";
        } else if (sex == 0) {
            return surname + "先生";
        } else if (sex == 1) {
            return surname + "女士";
        } else {
            return surname + "**";
        }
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
