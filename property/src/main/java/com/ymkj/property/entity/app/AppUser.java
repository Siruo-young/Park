package com.ymkj.property.entity.app;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.utils.StringUtil;
import lombok.*;
import weixin.popular.bean.user.User;
import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-15 17:23
 */
@ToString
@Builder
@Data
@Entity
@Table(name = "app_user")
@AllArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 水积分对应的userId
     */
    private Integer waterUserId;

    /**
     * 物业id
     */
    private Integer propertyId;

    /**
     * 用户唯一标识
     */
    private String openid;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 昵称是否编码，0编码，1未编码
     */
    private Integer ifCode;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 用户个人资料填写的省份
     */
    private String province;

    /**
     * 普通用户个人资料填写的城市
     */
    private String city;

    /**
     * 	国家，如中国为CN
     */
    private String country;

    /**
     * 	用户头像，最后一个数值代表正方形头像大小（有0、46、64、96、132数值可选，0代表640*640正方形头像），用户没有头像时该项为空。若用户更换头像，原有头像URL将失效。
     */
    private String headimgurl;

    /**
     * 用户特权信息，json 数组，如微信沃卡用户为（chinaunicom）
     */
    private String privilege;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 角色（0超级管理员公司用，1平台/经销商，2物业集团、3物业公司,4企业，5家庭，6，用户（公司成员或家庭成员） 7,物业员工）
     */
    private Integer roleId;

    /**
     * 是否审核成功(0,已通过  1，已拒绝)
     */
    private Integer ifMember;


    /**
     *  是否注册该物业商业型(0未注册，1已注册)（对应roleId=4）
     */
    private Integer ifBusiness;

    /**
     *  是否注册该物业社区型(0未注册，1已注册)（对应roleId=5）
     */
    private Integer ifCommunity;

    /**
     * 审核状态（0审核中，1审核通过，2审核失败）
     */
    private Integer checkStatus;

    /**
     * 是否首次登陆(1,非首次登陆，0，首次登陆)
     */
    @Transient
    private Integer ifFirstLogin;

    /**
     * 是否自动授权，0开启  1关闭
     */
    private Integer ifAuthorization;

    /**
     * 是否展示，0不展示，1，展示
     */
    private Integer ifShow;

    /**
     * 幢
     */
    private String building;
    /**
     * 层
     */
    private String floor;
    /**
     * 最后一次的梯控二维码
     */
    private String lastElevatorCode;

    public AppUser() {
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime COMMENT '修改时间'"))
    private Date updateAt;

    /**
     * 自动设置必要字段的值
     */
    @PrePersist
    public void prePersist() {
        this.createAt = this.updateAt = new Date();
    }

    /**
     * 触发jpa update代码需要执行的逻辑
     */
    @PreUpdate
    public void preUpdate() {
        this.updateAt = new Date();
    }

    public AppUser(Integer propertyId, User user) {
        this.openid = user.getOpenid();
        this.nickname = user.getNickname();
        this.sex = user.getSex() - 1;
        this.province = user.getProvince();
        this.city = user.getCity();
        this.country = user.getCountry();
        this.headimgurl = user.getHeadimgurl();
        this.privilege = StringUtil.arrayToString(user.getPrivilege(), ",");
        this.propertyId = propertyId;
    }
}
