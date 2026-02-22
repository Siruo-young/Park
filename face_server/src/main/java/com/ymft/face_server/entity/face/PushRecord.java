package com.ymft.face_server.entity.face;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2019/10/10 11:23
 */
@ToString
@Data
@Entity
@Table(name = "pushrecord")
public class PushRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JSONField(serialize = false)
    private Integer id;

    @Column(name = "companyId",
            columnDefinition = ("bigint(2) COMMENT '公司的id'"))
    private Integer companyId;

    @Column(name = "pushType",
            columnDefinition = ("varchar(20) COMMENT '推送类型'"))
    private String pushType;

    @Column(name = "dateJson",
            columnDefinition = ("varchar(255) COMMENT '推送内容'"))
    private String dateJson;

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
        this.createAt = this.updateAt = new Date();
    }




}
