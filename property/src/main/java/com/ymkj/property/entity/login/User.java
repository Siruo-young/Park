package com.ymkj.property.entity.login;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-04-09 15:19
 */
@Slf4j
@Data
@Entity
@Table(name = "user")
public class User {

    /**
     * id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 用户名
     */
    private String phone;

    /**
     * 密码
     */
    private String password;

    /**
     * 角色id（0超级管理员公司用，1平台/经销商，2物业集团、3物业公司,4企业/家庭）
     */
    private Integer roleId;

    /**
     * 该用户对应的物业id（对应物业表的主键id）
     */
    private Integer propertyId;

    /**
     * 父id（所属父极id，对应User表的主键id）
     */
    private Integer parentId;


    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    public User() {
    }

    public User(String phone, String password, Integer roleId, Integer propertyId, Date createDate) {
        this.phone = phone;
        this.password = password;
        this.roleId = roleId;
        this.propertyId = propertyId;
        this.createDate = createDate;
    }

}
