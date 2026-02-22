package com.ymkj.property.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.security.KeyStore;

/**
 * @author zhengyue
 * @data 2019-07-24 13:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "face_machine")
public class FaceMachine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 人脸机唯一标识
     */
    private String serialNumber;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 公司或家庭id，对应property的主键id
     */
    private String thirdProperty;

    /**
     * 人脸机名称
     */
    private String name;

    /**
     * 人脸机位置
     */
    private String position;

    /**
     * 人脸机状态(0离线  1在线)
     */
    private Integer status;


}
