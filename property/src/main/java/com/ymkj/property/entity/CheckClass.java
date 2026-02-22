package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/12/24 9:26
 */
@Builder
@ToString
@Data
@Entity
@Table(name = "checkclass")
@NoArgsConstructor
@AllArgsConstructor
public class CheckClass {

    /**
     * 考勤班次表
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "userId",
            columnDefinition = ("bigint(8) COMMENT 'app_user的ID'"))
    private Integer userId;

    @Column(name = "propertyId",
            columnDefinition = "bigint(5) COMMENT '物业id'")
    private Integer propertyId;

    @Column(name = "checktitle",
            columnDefinition = ("varchar(255) COMMENT '排班名称'"))
    private String checktitle;

    @Column(name = "signOnTime",
            columnDefinition = ("varchar(255) COMMENT '签到时间'"))
    private String signOnTime;

    @Column(name = "signOnBeginTime",
            columnDefinition = ("varchar(255) COMMENT '签到起始时间'"))
    private String signOnBeginTime;

    @Column(name = "signOnEndTime",
            columnDefinition = ("varchar(255) COMMENT '签到结束时间'"))
    private String signOnEndTime;

    @Column(name = "signOutTime",
            columnDefinition = ("varchar(255) COMMENT '签退时间'"))
    private String signOutTime;

    @Column(name = "signOutBeginTime",
            columnDefinition = ("varchar(255) COMMENT '签退起始时间'"))
    private String signOutBeginTime;

    @Column(name = "signOutEndTime",
            columnDefinition = ("varchar(255) COMMENT '签退结束时间'"))
    private String signOutEndTime;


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
