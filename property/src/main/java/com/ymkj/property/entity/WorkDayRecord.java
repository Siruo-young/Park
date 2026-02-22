package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/30 14:26
 */
@Data
@Entity
@Table(name = "work_day_record")
public class WorkDayRecord implements Serializable {

    //工作时间记录表

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "staffId",
            columnDefinition = "bigint(10) COMMENT '职员id，对应member表id'")
    private Integer staffId;

    @Column(name = "staffName",
            columnDefinition = ("varchar(30) COMMENT '考勤职员姓名'"))
    private String staffName;

    @Column(name = "branch",
            columnDefinition = ("varchar(30) COMMENT '部门'"))
    private String branch;

    @Column(name = "workDay",
            columnDefinition = ("varchar(30) COMMENT '考勤日期'"))
    private String workDay;

    @Column(name = "firstClockOutTime",
            columnDefinition = ("varchar(255) COMMENT '第一次考勤时间'"))
    private String firstClockOutTime;

    @Column(name = "secondClockOutTime",
            columnDefinition = ("varchar(255) COMMENT '第二次考勤时间'"))
    private String secondClockOutTime;

    @Column(name = "clockStatus",
            columnDefinition = "bigint(1) COMMENT '考勤状态，1正常 2迟到 3早退 4缺勤 5缺卡'")
    private Integer clockStatus;

    @Column(name = "clockType",
            columnDefinition = "bigint(1) COMMENT '考勤方式，1人脸机 2指纹机'")
    private Integer clockType;

    @Column(name = "workHours",
            columnDefinition = "bigint(2) COMMENT '工作时长'")
    private Integer workHours;

    @Column(name = "clockRule",
            columnDefinition = "varchar(100) COMMENT '打卡规则'")
    private String clockRule;

    @Column(name = "clockNumber",
            columnDefinition = "varchar(100) COMMENT '打卡设备编号'")
    private String clockNumber;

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
