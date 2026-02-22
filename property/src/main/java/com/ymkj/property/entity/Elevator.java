package com.ymkj.property.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @Author: jianshuai
 * @Date: 2020-02-26 13:34
 */
@Data
@Entity
@Table(name = "elevator")
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class Elevator implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;
    /**
     * 物业id
     */
    @ApiModelProperty(hidden = true)
    @Column(nullable = false)
    private Integer propertyId;
    /**
     * 电梯设备号
     */
    private String sn;
    /**
     * 电梯名字
     */
    private String name;
    /**
     * 幢
     */
    private Integer building;
    /**
     * 号
     */
    private Integer number;
    /**
     * 楼层
     */
    private String floor;

}
