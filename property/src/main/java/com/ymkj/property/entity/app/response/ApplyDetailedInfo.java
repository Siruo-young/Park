package com.ymkj.property.entity.app.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ymkj.property.entity.PersonApply;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-06 10:05
 */
@Data
public class ApplyDetailedInfo {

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
     * 申请通行的 人脸机名称拼串
     */
    private List<String> faceNames;

    /**
     * 申请状态（0待审核 1已通过 2已拒绝）
     */
    private Integer status;

    /**
     * 拒绝原因（若同意则为空）
     */
    private String reason;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    public ApplyDetailedInfo(PersonApply personApply, List<String> faceNames) {
        this.photo = personApply.getPhoto();
        this.name = personApply.getName();
        this.sex = personApply.getSex();
        this.cardId = personApply.getCardId();
        this.phone = personApply.getPhone();
        this.faceNames = faceNames;
        this.status = personApply.getStatus();
        this.reason = personApply.getReason();
        this.createTime = personApply.getCreateTime();
    }
}
