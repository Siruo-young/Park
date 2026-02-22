package com.ymft.domain.ticket.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymft.domain.scenic_spot.Park;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
public class CTicketResult {

    private Integer id;

    /**
     * 票编号
     */
    private String ticketNo;

    /**
     * 所属 景区id
     */
    private String scenicSpotId;

    /**
     * 所属 景区name
     */
    private String scenicSpotName;


    @ApiModelProperty(value = "名称", dataType = "String", name = "name", example = "宋城演出票")
    @NotBlank(message = "名称不能为空")
    private String name;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 08:00:00")
    private Date startTime;
    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 22:00:00")
    private Date endTime;
    /**
     * 金额
     */
    private BigDecimal money;
    /**
     * 有效次数
     */
    private Integer count;
    /**
     * 票种类
     */
    @ApiModelProperty(example = "普通票")
    private String type;

    private Set<Park> parkList = new HashSet<>(0);//票与小景点   多对多

    private String parkIds;
}
