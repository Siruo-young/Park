package com.ymft.face_server.entity.face;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/9/30 17:36
 */
@Data
@Entity
@Table(name = "heart")
public class HeartRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JSONField(serialize = false)
    private Integer id;

    /**
     * 设备序列号(不可更改)
     */
    private String serialNumber;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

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
        this.createAt  = new Date();
    }
}
