package com.ymft.domain.scenic_spot;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ymft.domain.ticket.COrder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "customer")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class Customer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;

    /**
     * 上级游客id
     */
    private Integer pid;
    /**
     * 游客类型
     */
    private String type;
    /**
     * 所属 景区id
     */
    private String scenicSpotId;
    /**
     * 所属 景区name
     */
    private String scenicSpotName;
    /**
     * 游客名
     */
    private String name;
    /**
     * 游客电话
     */
    private String phone;
    /**
     * 身份证号
     */
    private String cardId;
    /**
     * 人脸图片
     */
    private String img;
    /**
     * 免费开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 10:00:00")
    private Date startTime;
    /**
     * 免费结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-04-07 10:00:00")
    private Date endTime;

    @ApiModelProperty(hidden = true)
    private Date createTime;


}
