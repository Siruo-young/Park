package com.ymkj.property.entity.app;

import lombok.Data;

import javax.persistence.*;

/**
 * @author zhengyue
 * @data 2019-08-08 17:23
 */
@Data
@Entity
@Table(name = "relation")
public class Relation {

    /**
     * id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 关系
     */
    private String relation;


}
