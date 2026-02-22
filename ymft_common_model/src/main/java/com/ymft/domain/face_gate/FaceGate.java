package com.ymft.domain.face_gate;

import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;

/**
 * @author zhengyue
 * @data 2019-03-01 11:30
 */
@Data
@Table(name = "face_gate")
public class FaceGate {

    /**
     * 主键
     */
    @Id
    private Integer id;

    /**
     * 每个人脸机的唯一标识，内置于线下软件
     * 闸机通过人脸机进行控制
     */
    private String faceGateId;

    /**
     * 所属园区id
     */
    private Integer parkId;

    /**
     * 进场或者出场
     */
    private String inOrOut;

    /**
     * 闸机名称，方便操作人员进行查看
     */
    private String name;

    /**
     * 闸机状态（在线，离线）
     */
    private String status;

}
