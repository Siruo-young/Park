package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.utils.DateUtils;
import com.ymkj.property.utils.SexUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-24 16:21
 */
@Data
@Entity
@Table(name = "person")
@AllArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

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
     * 角色（0管理员 1常驻人员 2职员）
     */
    private Integer role;

    /**
     * 注册渠道（0管理员录入 1自主申请 2家庭成员 3访客）
     */
    private Integer channel;

    /**
     * 人脸机中的用户id，用于删除
     */
    private String faceUserId;

    /**
     * 允许通行的 人脸机id
     */
    private String faceIds;

    /**
     * 允许通行的 人脸机的名字
     */
    private String faceMachineNames;

    /**
     * 允许通行的 人脸机的名字
     */
    private String facePositions;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 成员id
     */
    private Integer memberId;

    /**
     * 工作职位
     */
    private String job;

    /**
     * 对应appUser表的id
     */
    private Integer appUserId;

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


    public Person() {
    }


    public Person(PersonApply personApply, String beginTime, String endTime,String faceMachineNames) {
        this.photo = personApply.getPhoto();
        this.name = personApply.getName();
        this.sex = personApply.getSex();
        this.cardId = personApply.getCardId();
        this.phone = personApply.getPhone();
        this.memberId=personApply.getMemberId();
        this.facePositions=personApply.getFacePositions();
        this.role = 1;
        this.channel = 1;
        this.faceIds = personApply.getFaceIds();
        this.beginTime = DateUtils.stringToDate(beginTime);
        this.endTime = DateUtils.stringToDate(endTime);
        this.propertyId=personApply.getPropertyId();
        this.faceMachineNames=faceMachineNames;
    }

    public String gainSexName() {
        //        性别（0男 1女）
        return SexUtils.getSex(sex);
    }
}
