package com.ymft.face_server.entity.response;

import lombok.Data;

/**
 * 消息确认实体 用于确认线上消息
 * @author zhengyue
 * @data 2019-03-21 10:21
 */
@Data
public class MsgConfirm {

    /**
     * 消息id
     */
    private Integer id;

    /**
     * 是否成功
     */
    private Boolean isReach;

    /**
     * 失败原因
     */
    private String msg;

    public MsgConfirm() {
    }

    public MsgConfirm(Integer id, Boolean isReach) {
        this.id = id;
        this.isReach = isReach;
    }

    public MsgConfirm(Integer id, Boolean isReach, String msg) {
        this.id = id;
        this.isReach = isReach;
        this.msg = msg;
    }

    /**
     * 成功返回
     * @param id
     * @return
     */
    public static MsgConfirm success(Integer id) {
        MsgConfirm msgConfirm = new MsgConfirm(id, true);
        return msgConfirm;
    }

    /**
     * 失败返回
     * @param id
     * @param msg
     * @return
     */
    public static MsgConfirm fail(Integer id, String msg) {
        MsgConfirm msgConfirm = new MsgConfirm(id, false, msg);
        return msgConfirm;
    }

}
