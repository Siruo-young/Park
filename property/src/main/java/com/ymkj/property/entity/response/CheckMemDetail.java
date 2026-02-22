package com.ymkj.property.entity.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/12/31 9:07
 */
@Builder
@ToString
@Data
@Entity
@Table(name = "checkdetails")
@NoArgsConstructor
@AllArgsConstructor
public class CheckMemDetail {

    /**
     * 打卡详情表
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "memberId",
            columnDefinition = ("bigint(8) COMMENT '对应member表的主键id'"))
    private Integer memberId;

    @Column(name = "propertyId",
            columnDefinition = ("bigint(8) COMMENT '对应property表的主键id'"))
    private Integer propertyId;

    @Column(name = "name",
            columnDefinition = ("varchar(100) COMMENT '人员姓名'"))
    private String name;

    @Column(name = "statisticsData",
            columnDefinition = ("varchar(20) COMMENT '考勤日期'"))
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statisticsData;

    @Column(name = "checkRuleName",
            columnDefinition = ("varchar(100) COMMENT '考勤规则'"))
    private String checkRuleName;

    @Column(name = "checkClassName",
            columnDefinition = ("varchar(100) COMMENT '考勤班次'"))
    private String checkClassName;

    @Column(name = "job",
            columnDefinition = ("varchar(100) COMMENT '部门'"))
    private String job;

    @Column(name = "phone",
            columnDefinition = ("varchar(100) COMMENT '手机号'"))
    private String phone;


    @Column(name = "onWorkTime",
            columnDefinition = ("varchar(100) COMMENT '上班时间'"))
    private String onWorkTime;

    @Column(name = "endWorkTime",
            columnDefinition = ("varchar(100) COMMENT '下班时间'"))
    private String endWorkTime;

    @Column(name = "signOnTime",
            columnDefinition = ("varchar(100) COMMENT '签到时间'"))
    private String signOnTime;

    @Column(name = "signEndTime",
            columnDefinition = ("varchar(100) COMMENT '签退时间'"))
    private String signEndTime;

    @Column(name = "lateTimeSec",
            columnDefinition = ("varchar(100) COMMENT '迟到时长'"))
    private String lateTimeSec;

    @Column(name = "leaveEarly",
            columnDefinition = ("varchar(100) COMMENT '早退时长'"))
    private String leaveEarly;

    @Column(name = "workTime",
            columnDefinition = ("varchar(100) COMMENT '上班时长'"))
    private String workTime;

    @Column(name = "checkStatus",
            columnDefinition = ("bigint(2) COMMENT '是否打卡异常，2异常，1正常'"))
    private Integer checkStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    /**
     * 触发jpa update代码需要执行的逻辑
     */
    @PreUpdate
    public void preUpdate() {
        this.updateAt = new Date();
    }

    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.createAt = this.updateAt = new Date();
    }


}
