package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "information")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class Information implements Serializable {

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
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;

    @ApiModelProperty(hidden = true)
    private Date createTime;

}
