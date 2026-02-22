package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "co_enterprise")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class CoEnterprise {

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
     * 企业名
     */
    private String name;
    /**
     * 企业类型
     */
    private String type;
    /**
     * 企业地址
     */
    private String address;
    /**
     * 企业营业证号
     */
    private String licenseNo;
    /**
     * 联系人
     */
    private String linkMan;
    /**
     * 联系电话
     */
    private String linkPhone;

    @ApiModelProperty(hidden = true)
    private Date createTime;

}
