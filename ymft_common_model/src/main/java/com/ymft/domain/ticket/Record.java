package com.ymft.domain.ticket;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 进出记录表
 */
@Entity
@Table(name = "record")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Record implements Serializable {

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
     * 景点id
     */
    private Integer parkId;
    /**
     * 景点名字
     */
    private String parkName;
    /**
     * 进场时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-25 10:00:00")
    private Date intime;
    /**
     * 进场通道
     */
    private String inChannel;
    /**
     * 出场时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-26 10:00:00")
    private Date outtime;
    /**
     * 出场通道
     */
    private String outChannel;
    /**
     * 游客id
     */
    private String customerId;
    /**
     * 游客name
     */
    private String customerName;
    /**
     * 进场图片
     */
    private String inImg;
    /**
     * 出场图片
     */
    private String outImg;


}
