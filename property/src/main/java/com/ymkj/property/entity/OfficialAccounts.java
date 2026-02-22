package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/23 9:36
 */
@Data
@Entity
@Table(name = "officialAccounts")
public class OfficialAccounts {

    //物业的公众号配置表
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "propertyId",
            columnDefinition = "bigint(10) COMMENT '物业id'")
    private Integer propertyId;

    @Column(name = "wechatAppid",
            columnDefinition = ("varchar(30) COMMENT '商户appid'"))
    private String wechatAppid;

    @Column(name = "wechatAppsecret",
            columnDefinition = ("varchar(30) COMMENT '秘钥'"))
    private String wechatAppsecret;

    @Column(name = "acceptInviteCode",
            columnDefinition = ("varchar(100) COMMENT '邀请已接受模板id'"))
    private String acceptInviteCode;

    @Column(name = "checkStatusCode",
            columnDefinition = ("varchar(100) COMMENT '审核进度通知模板id'"))
    private String checkStatusCode;

    @Column(name = "visitAcceptCode",
            columnDefinition = ("varchar(100) COMMENT '给被访问人发送消息模板id'"))
    private String visitAcceptCode;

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
