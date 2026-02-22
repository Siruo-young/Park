package com.ymkj.property.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.utils.SexUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-07 14:25
 */
@Data
@Entity
@Table(name = "property")
@NoArgsConstructor
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 物业名称
     */
    private String name;

    /**
     * 省市区
     */
    private String area;

    /**
     * 对应appUser表的id
     */
    private Integer appUserId;

    /**
     * 人脸机序列号
     */
    private String serialNumbers;

    /**
     * 登录app端的用户昵称
     */
    private String nickname;

    /**
     * 物业详细地址
     */
    private String address;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 状态(0、停用 1、启用 2、测试  3、删除)
     */
    private Integer status;

    /**
     * 角色id（0超级管理员公司用，1平台/经销商，2物业集团、3物业公司,4企业/家庭,7物业员工）
     */
    private Integer roleId;

    /**
     * 物业类型（0商用型，1社区型, 2混合型,3 物业员工）
     */
    private Integer subTypeRole;

    /**
     * 父id（所属父极id，对应物业列表的主键id）
     */
    private Integer parentId;

    /**
     * 商业型相关信息
     * 公司名称(户主姓名)
     */
    private String companyName;

    /**
     * 商业型相关信息
     * 法人姓名
     */
    private String legalPerson;

    /**
     * 法人身份证照片
     */
    private String legalPerIdCard;

    /**
     * 法人或房东身份证号
     */
    private String cardId;

    /**
     * 法人头像或房东头像
     */
    private String headPhoto;

    /**
     * 性别（0男 1女）
     */
    private Integer sex;

    /**
     * 商业型相关信息
     * 入驻相关资料照片/房产证照片
     */
    private String dataPhoto;

    /**
     * 对应user表的主键id
     */
    private Integer userId;

    /**
     * 总幢数
     */
    private String totalBlock;

    /**
     * 每一幢有多少层
     */
    private String totalFloor;

    /**
     * 是否开启考勤（1开启，2未开启）
     */
    private Integer checkWork;


    /**
     * 部门列表
     */
    private String branchList;

    /**
     * 对应thirdmanager的id
     */
    private Integer thirdManagerId;

    /**
     * 总面积
     */
    private  String totalArea;

    /**
     * 停车场id
     */
    protected String parkUrl;

    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    @Column(name = "deleted",
            columnDefinition = ("bigint(2) COMMENT '是否删除，1未删除 -1已删除'"))
    private Integer deleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "create_at",
            columnDefinition = ("datetime  COMMENT '创建时间'"))
    private Date createAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "update_at",
            columnDefinition = ("datetime  COMMENT '修改时间'"))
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
        this.deleted = 1;
    }

    public String gainSexName() {
        //        性别（0男 1女）
        return SexUtils.getSex(sex);
    }

    /**
     * 幢
     */
    private String building;
    /**
     * 层
     */
    private String floor;

}
