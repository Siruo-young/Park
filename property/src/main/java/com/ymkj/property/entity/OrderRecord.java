package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_record")
@DynamicUpdate
@DynamicInsert
public class OrderRecord implements Serializable {
    /**
     * 主键，自增(微信回调返回的订单保存表)
     */
    @Id
    @Column(name = "id",
            columnDefinition = "bigint(20) COMMENT 'ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "result_code",
            columnDefinition = ("varchar(20) COMMENT '业务结果'"))
    private String resultCode;

    @Column(name = "total_fee",
            columnDefinition = ("varchar(20) COMMENT '总金额'"))
    private String totalFee;

    @Column(name = "trade_type",
            columnDefinition = ("varchar(20) COMMENT '交易类型'"))
    private String tradeType;

    @Column(name = "prepay_id",
            columnDefinition = ("varchar(255) COMMENT'预付款id'"))
    private String prepayId;

    @Column(name = "orderNum",
            columnDefinition = ("varchar(255) COMMENT'订单号'"))
    private String orderNum;

    @Column(name = "time_end",
            columnDefinition = ("varchar(20) COMMENT 'app支付完成时间'"))
    private String timeEnd;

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
