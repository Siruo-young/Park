package com.ymkj.property.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

/**
 * @Author: lemon
 * @Date: 2019/12/5 13:42
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "invited_record")
public class InviteRecord {

    /**
     * 邀请记录表
     * 主键，自增(用户消费记录表)
     */
    @Id
    @Column(name = "id",
            columnDefinition = "bigint(20) COMMENT 'ID'")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;








}
