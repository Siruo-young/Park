package com.ymkj.property.entity.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Created by lc on 2018/12/3
 * 用户钱包实体类
 */
@Data
@Entity
@Table(name = "app_wallet")
@NoArgsConstructor
@AllArgsConstructor
public class WalletRecord implements Serializable {
    /**
     * 主键，自增（用户余额表）
     */
    @Id
    @Column(name = "id",
            columnDefinition = "bigint(20) COMMENT 'ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "userId",
            columnDefinition = "bigint(255) COMMENT '用户对应的userId'")
    private Integer userId;

    @Column(name = "balance",
            columnDefinition = "bigint(60) COMMENT '用户账户余额,单位为分'")
    private Integer balance;

    @Column(name = "orderNum",
            columnDefinition = ("varchar(20) COMMENT '最后充值订单号'"))
    private String orderNum;

    @Column(name = "status",
            columnDefinition = ("bigint(2) COMMENT '充值状态，1正在充值  2充值成功  3充值失败'"))
    private Integer status;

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

    //SELECT  TIMESTAMPDIFF(DAY, a.create_at, now()) FROM record a WHERE id=51

}
