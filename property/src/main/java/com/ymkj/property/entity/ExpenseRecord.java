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
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@Entity
@Table(name = "app_expenseRecord")
public class ExpenseRecord implements Serializable{

    /**
     * 主键，自增(用户消费记录表)
     */
    @Id
    @Column(name = "id",
            columnDefinition = "bigint(20) COMMENT 'ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_Id",
            columnDefinition = ("varchar(255) COMMENT '商户id'"))
    private String accountId;

    @Column(name = "consume",
            columnDefinition = "Double(255,2) COMMENT'消费金额'")
    private Double consume;

    @Column(name = "order_number",
            columnDefinition = "varchar(255) COMMENT'订单号'")
    private String orderNumber;

    @Column(name = "prepay_id",
            columnDefinition = "varchar(255) COMMENT'预付款id'")
    private String prepayId;

    @Column(name = "body",
            columnDefinition = "varchar(255) COMMENT'描述'")
    private String body;

    @Column(name = "cal_back_url",
            columnDefinition = "varchar(255) COMMENT'通知回调地址'")
    private String calBackUrl;

    @Column(name = "consume_type",
            columnDefinition = "bigint(2) COMMENT '扣款途径，1微信 -1支付宝'")
    private Integer consumeType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    @Column(name = "deleted",
            columnDefinition = ("bigint(2) COMMENT '是否删除，1未删除 -1已删除'"))
    private Integer deleted;



}
