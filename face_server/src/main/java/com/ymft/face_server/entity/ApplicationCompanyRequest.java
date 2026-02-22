package com.ymft.face_server.entity;

import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-08-23 14:54
 */
@Data
public class ApplicationCompanyRequest {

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

}
