package com.ymft.domain.ticket;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymft.domain.scenic_spot.Customer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单表
 */
@Entity
@Table(name = "c_order")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class COrder implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;

    /**
     * 所属 景区id
     */
    private String scenicSpotId;

    /**
     * 所属 景区name
     */
    private String scenicSpotName;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 买家id
     */
    private Integer buyerId;
    /**
     * 买家姓名
     */
    private String buyerName;
    /**
     * 票id
     */
    private Integer ticketId;
    /**
     * 票名字
     */
    private String ticketName;
    /**
     * 应收金额
     */
    private BigDecimal needmoney;
    /**
     * 实付金额
     */
    private BigDecimal realmoney;
    /**
     * 优惠金额
     */
    private BigDecimal agiomoney;
    /**
     * 支付方式
     */
    private String payWay;
    /**
     * 支付状态
     */
    private String payStaus;
    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 10:00:00")
    private Date payTime;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 10:00:00")
    private Date createTime;


    @ApiModelProperty(example = "1,2,3,4")
    private String customerIds;

    /**
     * 包含人数
     */
    private Integer count;
}
