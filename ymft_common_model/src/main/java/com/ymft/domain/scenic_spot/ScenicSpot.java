package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 景区
 *
 * @author zhengyue
 * @data 2019-03-01 10:02
 */
@Entity
@Data
@Table(name = "scenic_spot")
@NoArgsConstructor
@AllArgsConstructor
public class ScenicSpot implements Serializable {

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;

    /**
     * 景区id 用于第三方接入时 景区的唯一标识
     */
    @ApiModelProperty(hidden = true)
    private String scenicSpotId;

    /**
     * 景区名称
     */
    @ApiModelProperty(example = "景区名称")
    private String name;

    /**
     * 景区地址
     */
    @ApiModelProperty(example = "景区地址")
    private String address;

    /**
     * 景区简介
     */
    @ApiModelProperty(example = "景区简介")
    private String introduce;

    /**
     * 景区图片
     */
    private String img;

    /**
     * 景区联系人
     */
    private String linkMan;

    /**
     * 景区客服电话
     */
    private String phone;

    /**
     * 景区超级管理员账号
     */
    private String username;

    /**
     * 景区超级管理员密码
     */
    private String password;


}
