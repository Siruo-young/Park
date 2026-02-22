package com.ymft.domain.scenic_spot;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Table(name = "channel")
@NoArgsConstructor
@AllArgsConstructor
public class Channel {

    /**
     * 主键
     */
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
     * 通道名称
     */
    private String name;
    /**
     * 绑定的人脸机
     */
    private String faceMachine;


}
