package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/30 14:17
 */
@Data
@Entity
@Table(name = "holidays")
public class Holidays {

    //节假日表

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "holidayName",
            columnDefinition = ("varchar(30) COMMENT '节假日名称'"))
    private String holidayName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "holidayBeginTime",
            columnDefinition = ("datetime COMMENT '节假日开始时间'"))
    private Date holidayBeginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "holidayEndTime",
            columnDefinition = ("datetime COMMENT '节假日结束时间'"))
    private Date holidayEndTime;

    @Column(name = "adjustDay",
            columnDefinition = ("varchar(255) COMMENT '调休日期用逗号分隔'"))
    private String adjustDay;

    @Column(name = "dayOffNum",
            columnDefinition = "bigint(2) COMMENT '放假天数'")
    private Integer dayOffNum;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.createAt = new Date();
    }

}
