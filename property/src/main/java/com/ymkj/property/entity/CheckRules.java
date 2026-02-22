package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/12/24 11:12
 */
@Builder
@ToString
@Data
@Entity
@Table(name = "checkrules")
@NoArgsConstructor
@AllArgsConstructor
public class CheckRules {

    /**
     * 考勤规则表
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

    @Column(name = "checkPattern",
            columnDefinition = ("varchar(50) COMMENT '排班模式'"))
    private String checkPattern;

    @Column(name = "ifMonWorkDay",
            columnDefinition = "bigint(2) COMMENT '周一，0正常班，1周末'")
    private Integer ifMonWorkDay;

    @Column(name = "ifTuesWorkDay",
            columnDefinition = "bigint(2) COMMENT '周二，0正常班，1周末'")
    private Integer ifTuesWorkDay;

    @Column(name = "ifWedWorkDay",
            columnDefinition = "bigint(2) COMMENT '周三，0正常班，1周末'")
    private Integer ifWedWorkDay;

    @Column(name = "ifThuWorkDay",
            columnDefinition = "bigint(2) COMMENT '周四，0正常班，1周末'")
    private Integer ifThuWorkDay;

    @Column(name = "ifFriWorkDay",
            columnDefinition = "bigint(2) COMMENT '周五，0正常班，1周末'")
    private Integer ifFriWorkDay;

    @Column(name = "ifThurWorkDay",
            columnDefinition = "bigint(2) COMMENT '周六，0正常班，1周末'")
    private Integer ifSatWorkDay;

    @Column(name = "ifWeekWorkDay",
            columnDefinition = "bigint(2) COMMENT '周日，0正常班，1周末'")
    private Integer ifWeekWorkDay;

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
