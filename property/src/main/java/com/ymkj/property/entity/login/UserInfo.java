package com.ymkj.property.entity.login;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zhengyue
 * @data 2019-08-13 9:30
 */
@Data
@AllArgsConstructor
public class UserInfo {

    /**
     * 登录token
     */
    private String token;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 用户名称
     */
    private String username;

    /**
     * 权限
     */
    private Integer roleId;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 物业名字
     */
    private String PropertyName;

    /**
     * 物业属性
     */
    private Integer subTypeRole;

    /**
     * 是否完善过物业信息
     */
    private Integer ifperfect;

    /**
     * 车场id
     */
    private String parkUrl;

    public UserInfo() {
    }

}
