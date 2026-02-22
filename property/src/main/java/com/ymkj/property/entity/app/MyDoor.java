package com.ymkj.property.entity.app;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-02 10:31
 */
@Data
@Entity
@Builder
@Table(name = "app_door")
public class MyDoor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 人员id
     */
    private Integer memberId;

    /**
     * 人脸机序列号
     */
    private String serialNumber;

    /**
     * 允许通行开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;

    /**
     * 允许通行结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;


}
