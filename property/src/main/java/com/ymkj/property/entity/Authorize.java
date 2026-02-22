package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: banban
 * @Date: 2019/8/28 16:36
 */
@Data
@Entity
@Table(name = "authorize")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Authorize {

    //授权表
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "visiterId",
            columnDefinition = ("bigint(10) COMMENT '访客id'"))
    private Integer visiterId;

    @Column(name = "authorizeId",
            columnDefinition = ("bigint(10) COMMENT '授权人id'"))
    private Integer authorizeId;

    @Column(name = "propertyId",
            columnDefinition = ("bigint(10) COMMENT '物业id'"))
    private Integer propertyId;

    @Column(name = "authorizeDetail",
            columnDefinition = ("varchar(1000) COMMENT '所授权门禁'"))
    private String authorizeDetail;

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
