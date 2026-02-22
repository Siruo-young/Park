package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/31 9:43
 */
@Data
@Entity
@Table(name = "rules_record")
public class RulesRecord {

    //规则表

    //规则id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ruleName",
            columnDefinition = ("varchar(30) COMMENT '规则名称'"))
    private String ruleName;

    @Column(name = "companyId",
            columnDefinition = ("bigint(5) COMMENT '该条规则的归属公司,对应property表的主键id'"))
    private Integer companyId;


    @Column(name = "ifOpen",
            columnDefinition = "bigint(2) COMMENT '该条规则是否开启，0开启，1关闭'")
    private Integer ifOpen;

    /**
     * 适用对象
     */
    @Column(name = "usedObject",
            columnDefinition = "bigint(2) COMMENT '适用对象，0全体成员，1指定对象'")
    private Integer usedObject;

    @Column(name = "staffList",
            columnDefinition = "varchar(100) COMMENT '指定对象情况下员工id集合'")
    private String staffList;

    /**
     * 工作日设置
     */
    @Column(name = "workType",
            columnDefinition = "bigint(2) COMMENT '工作日设置，0按周设置 1自定义'")
    private Integer workType;

    //按周设置下配置
    @Column(name = "weekDayList",
            columnDefinition = "varchar(100) COMMENT '按周设置下的list'")
    private String weekDayList;

    @Column(name = "addExtraDay",
            columnDefinition = "varchar(100) COMMENT '增加日期'")
    private String addExtraDay;

    //自定义情况下的配置
    @Column(name = "workDayList",
            columnDefinition = "varchar(100) COMMENT '工作日期'")
    private String workDayList;

    /**
     * 考勤时间设置
     */
    //上班时间
    @Column(name = "workBeginTime",
            columnDefinition = "varchar(100) COMMENT '上班时间'")
    private String workBeginTime;

    @Column(name = "clockInBeginTime",
            columnDefinition = "varchar(100) COMMENT '打卡开始时间'")
    private String clockInBeginTime;

    //是否开启迟到计算
    @Column(name = "ifOpenLate",
            columnDefinition = "bigint(2) COMMENT '是否开启迟到，0开启 1未开启'")
    private Integer ifOpenLate;

    //开启迟到下的配置
    @Column(name = "allowLateMinute",
            columnDefinition = "bigint(2) COMMENT '迟到多少分算正常'")
    private Integer allowLateMinute;

    @Column(name = "absenteeism",
            columnDefinition = "bigint(2) COMMENT '迟到多少分算旷工'")
    private Integer absenteeism;

    //下班设置
    @Column(name = "OnWorkBeginTime",
            columnDefinition = "varchar(100) COMMENT '下班时间'")
    private String OnWorkBeginTime;

    @Column(name = "clockInEndTime",
            columnDefinition = "varchar(100) COMMENT '打卡结束时间'")
    private String clockInEndTime;

    //是否开启迟到计算
    @Column(name = "ifOpenEarly",
            columnDefinition = "bigint(2) COMMENT '是否开启早退，0开启 1未开启'")
    private Integer ifOpenEarly;

    //开启早退下的配置
    @Column(name = "earlyAllowMinute",
            columnDefinition = "bigint(2) COMMENT '早退多少分算正常'")
    private Integer earlyAllowMinute;

    @Column(name = "earlyAbsenteeism",
            columnDefinition = "bigint(2) COMMENT '早退多少分算旷工'")
    private Integer earlyAbsenteeism;

    @Column(name = "ifOpenElastomer",
            columnDefinition = "bigint(2) COMMENT '是否开启弹性工时，0开启，1关闭'")
    private Integer ifOpenElastomer;

    //弹性工时下工作时长
    @Column(name = "workHours",
            columnDefinition = "bigint(2) COMMENT '工作时长'")
    private Integer workHours;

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

}
