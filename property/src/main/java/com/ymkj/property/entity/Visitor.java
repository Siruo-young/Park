package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.utils.SexUtils;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-25 15:56
 */
@Data
@Entity
@Table(name = "visitor")
public class Visitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 头像地址
     */
    private String photo;

    /**
     * 来访人姓名
     */
    private String name;

    /**
     * 被访人姓名
     */
    private String visiterName;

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
     * 被访人员id
     */
    private Integer userId;

    /**
     * 访问人的appUserId
     */
    private Integer appUserId;

    /**
     * 访问事由
     */
    private String visitReason;

    /**
     * 所访问的物业id
     */
    private Integer propertyId;

    /**
     * 是否更改时间 ,true:1   false:0
     */
    private Integer isTimeChange;

    /**
     * 是否访客入口进入,1 访客入口，2，正常入口
     */
    private Integer IfVisitor;

    /**
     * 该公司或家庭所属物业
     */
    private Integer parentPropertyId;

    /**
     * 预计访问开始时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date visitBeginTime;


    /**
     * 预计访问结束时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date visitEndTime;

    /**
     * 通行记录id
     */
    private Integer recordId;

    /**
     * 申请状态（0待审核 1已通过 2已拒绝）
     */
    private Integer status;

    /**
     * 拒绝原因（若同意则为空）
     */
    private String reason;

    /**
     * 获取性别
     * @return
     */
    public String gainSexName() {
//        性别（0男 1女）
        return SexUtils.getSex(sex);
    }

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
