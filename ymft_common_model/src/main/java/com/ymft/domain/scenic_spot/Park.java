package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-03-01 16:36
 */
@Entity
@Data
@Table(name = "park")
@NoArgsConstructor
@AllArgsConstructor
public class Park {

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;

    /**
     * 每个人脸机的唯一标识，内置于线下软件
     * 闸机通过人脸机进行控制
     */
//    private List<String> faceGateList;

    /**
     * 所属 景区id
     */
    @ApiModelProperty(example = "景区id")
    private String scenicSpotId;

    /**
     * 所属 景区name
     */
    @ApiModelProperty(example = "景区名称")
    private String scenicSpotName;

    /**
     * 景点名称
     */
    @ApiModelProperty(example = "景点名称")
    private String name;

    /**
     * 联系人
     */
    @ApiModelProperty(example = "联系人")
    private String linkMan;

    /**
     * 联系电话
     */
    @ApiModelProperty(example = "联系电话")
    private String phone;

    /**
     * 景点简介
     */
    @ApiModelProperty(example = "景点简介")
    private String introduce;

    /**
     * 景点简介
     */
    @ApiModelProperty(example = "景点地址")
    private String address;

    /**
     * 景点图片
     */
    private String img;

    /**
     * 景点状态
     */
    @ApiModelProperty(example = "正常")
    private String status;

}
