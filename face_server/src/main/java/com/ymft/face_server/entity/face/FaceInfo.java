package com.ymft.face_server.entity.face;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-01 15:00
 */
@Data
@Entity
@Table(name = "face_info")
public class FaceInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 设备ID
     */
    private String deviceName;

    /**
     * 设备序列号(不可更改)
     */
    private String serialNumber;

    /**
     * 以太网MAC地址
     */
    private String macAddr;

    /**
     * 硬件版本
     */
    private String hardVer;

    /**
     * 软件版本
     */
    private String softVer;

    /**
     * 通讯协议版本
     */
    private String protVer;

    /**
     * 最后资料更新时间戳，精确到秒
     */
    private String time;

    /**
     * 人脸机状态(0离线，1在线)
     */
    private Integer status;

    /**
     * 第三方appId 一个人脸机只能被一个app添加
     */
    private Integer appId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    /**
     * 触发jpa update代码需要执行的逻辑
     */
    @PreUpdate
    public void preUpdate() {
        this.updateAt = new Date();
    }
    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.updateAt = new Date();
        this.appId=0;
    }

}
