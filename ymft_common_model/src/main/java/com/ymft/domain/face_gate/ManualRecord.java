package com.ymft.domain.face_gate;

import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 手动控闸记录
 *
 * @author zhengyue
 * @data 2019-03-01 14:49
 */
@Data
@Table(name = "manual_record")
public class ManualRecord {

    /**
     * 主键
     */
    @Id
    private Integer id;

    /**
     * 操作人员id
     */
    private String userId;

    /**
     * 操作机号
     */
    private String faceGateId;

    /**
     * 手动控闸原因
     */
    private String reason;

    /**
     * 控闸时间
     */
    private Date createTime;


}
