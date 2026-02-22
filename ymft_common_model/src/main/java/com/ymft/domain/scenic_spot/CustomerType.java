package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "customer_type")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class CustomerType {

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
     * 类型名
     */
    @ApiModelProperty(example = "季度会员")
    private String name;


}
