package com.ymft.face_server.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.UUID;

/**
 * @author zhengyue
 * @data 2019-08-22 17:52
 */
@Data
@Entity
@Table(name = "application_company")
public class ApplicationCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 手机号（唯一标识）
     */
    private String phone;

    /**
     * 服务器地址（用于回调）
     */
    private String url;

    /**
     * 秘钥
     */
    private String privateKey;

    /**
     * 使用状态（1启用 0停用）
     */
    private Integer status;

    public ApplicationCompany() {
    }

    public ApplicationCompany(ApplicationCompanyRequest app) {
        this.companyName = app.getCompanyName();
        this.phone = app.getPhone();
        this.url = app.getUrl();
        this.privateKey = UUID.randomUUID().toString();
        this.status = 1;
    }
}
