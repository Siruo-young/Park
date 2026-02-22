package com.ymft.face_server.entity.login;

import lombok.Data;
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
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 权限id
     */
    private Integer roleId;

    /**
     * 创建时间
     */
    private Date createDate;

    public User() {
    }

    public User(String username, String password, Integer roleId, Date createDate) {
        this.username = username;
        this.roleId = roleId;
        this.createDate = createDate;
        this.password = password;
    }

}
