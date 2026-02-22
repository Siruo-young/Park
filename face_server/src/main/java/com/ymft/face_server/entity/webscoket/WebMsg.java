package com.ymft.face_server.entity.webscoket;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-04 17:02
 */
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Data
@Entity
@Table(name = "web_msg")
public class WebMsg {

    /**
     * 消息id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JSONField(name="MsgID")
    private Integer id;

    /**
     * 消息类型
     */
    @JSONField(name="Action")
    private String action;

    /**
     * 消息数据
     */
    @JSONField(name="Data")
    @Column(columnDefinition = "varchar(1000)")
    private String data;

    /**
     * 人脸机序列号
     */
    @JSONField(serialize = false)
    private String serialNumber;

    /**
     * 消息状态（1已下发、2已成功、3下发失败、4线下返回失败）
     */
    @JSONField(serialize = false)
    private Integer status;

    /**
     * 消息状态信息
     */
    @JSONField(serialize = false)
    private String statusMsg;

    /**
     * 消息创建时间
     */
    @JSONField(serialize = false)
    private Date createTime;

    public void setData(JSONArray data) {
        this.data = data.toJSONString();
    }
    public void setData(JSONObject data) {
        this.data = data.toJSONString();
    }
}
