package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: lemon
 * @Date: 2020/2/24 16:19
 */
@Data
@Entity
@Table(name = "propertypark")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyPark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "propertyId",
            columnDefinition = ("bigint(12) COMMENT 'property的主键id'"))
    private Integer propertyId;

    @Column(name = "park_id",
            columnDefinition = ("varchar(255) COMMENT'车场id'"))
    private String parkId;

    @Column(name = "park_name",
            columnDefinition = ("varchar(255) COMMENT'车场名称'"))
    private String parkName;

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
