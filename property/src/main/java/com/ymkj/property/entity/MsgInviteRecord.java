package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/12/10 14:57
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Data
@Entity
@Table(name = "inviteRecord")
public class MsgInviteRecord {

    /**
     * 短信邀请记录表
     */
    @Id
    @Column(name = "id",
            columnDefinition = "bigint(20) COMMENT 'ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appUserId",
            columnDefinition = "bigint(255) COMMENT '用户对应的appUserId'")
    private Integer appUserId;

    @Column(name = "inviteName",
            columnDefinition = ("varchar(100) COMMENT '被邀请人姓名'"))
    private String inviteName;

    @Column(name = "sex",
            columnDefinition = ("bigint(2) COMMENT '被邀请人姓名,0男，1女'"))
    private Integer sex;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    @Column(name = "invitePhone",
            columnDefinition = ("varchar(30) COMMENT '被邀请人电话'"))
    private String invitePhone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "inviteTime",
            columnDefinition = ("datetime COMMENT '邀请时间'"))
    private Date inviteTime;

    @Column(name = "inviteThing",
            columnDefinition = ("varchar(30) COMMENT '邀请事由'"))
    private String inviteThing;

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
        this.updateAt = this.createAt = this.inviteTime = new Date() ;
    }


}
