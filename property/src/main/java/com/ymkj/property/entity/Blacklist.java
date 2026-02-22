package com.ymkj.property.entity;

import com.ymkj.property.entity.request.AddBlacklist;
import com.ymkj.property.utils.SexUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

/**
 * @author zhengyue
 * @data 2019-07-25 17:12
 */
@Data
@Entity
@Table(name = "black_list")
@NoArgsConstructor
@AllArgsConstructor
public class Blacklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 头像地址
     */
    private String photo;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别（0男 1女）
     */
    private Integer sex;

    /**
     * 身份证号
     */
    private String cardId;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 禁止通行的人脸机号（若为空则禁止所有人脸机通行）
     */
    private String faceIds;

    /**
     * 人脸机中的id 用于删除
     */
    private String faceUserId;

    /**
     * 禁止通行原因
     */
    private String reason;

    /**
     * 物业id
     */
    private Integer propertyId;


    public Blacklist(Person person, AddBlacklist addBlacklist) {
        this.propertyId=person.getPropertyId();
        this.photo = person.getPhoto();
        this.name = person.getName();
        this.sex = person.getSex();
        this.cardId = person.getCardId();
        this.phone = person.getPhone();
        this.faceIds = addBlacklist.getFaceIds();
        this.reason = addBlacklist.getReason();
    }

    public Blacklist(Visitor visitor, AddBlacklist addBlacklist) {
        this.propertyId=visitor.getPropertyId();
        this.photo = visitor.getPhoto();
        this.name = visitor.getName();
        this.sex = visitor.getSex();
        this.cardId = visitor.getCardId();
        this.phone = visitor.getPhone();
        this.faceIds = addBlacklist.getFaceIds();
        this.reason = addBlacklist.getReason();
    }

    public Blacklist(Record record, AddBlacklist addBlacklist) {
        this.propertyId=record.getPropertyId();
        this.photo = record.getPhoto();
        this.name = record.getName();
        this.sex = record.getSex();
        this.cardId = record.getCardId();
        this.phone = record.getPhone();
        this.faceIds = addBlacklist.getFaceIds();
        this.reason = addBlacklist.getReason();
    }

    /**
     * 获取性别
     * @return
     */
    public String gainSexName() {
//        性别（0男 1女）
        return SexUtils.getSex(sex);
    }

}
