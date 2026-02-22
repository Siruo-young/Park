package com.ymkj.property.entity;

import lombok.Data;

import javax.persistence.*;

/**
 * @author zhengyue
 * @data 2019-08-15 18:03
 */
@Data
@Entity
@Table(name = "property_config")
public class PropertyConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 微信appid
     */
    private String wxAppId;

    /**
     * 微信开发者秘钥
     */
    private String wxSecret;


}
