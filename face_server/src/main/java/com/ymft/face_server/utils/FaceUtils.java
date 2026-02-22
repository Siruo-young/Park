package com.ymft.face_server.utils;


import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.entity.face.Record;

/**
 * @author zhengyue
 * @data 2019-07-01 14:55
 */
public class FaceUtils {

    /**
     * 获取通行记录
     * @param data
     * @return
     */
    public static Record getRecord(JSONObject data) {
        Record record = new Record();
        record.setSerialNumber(data.getString("SerialNumber"));
        record.setRecordId(data.getString("RecoID"));
        record.setUserId(data.getString("UserID"));
        record.setName(data.getString("Name"));
        record.setSex(data.getString("Sex"));
        record.setCardId(data.getString("CardID"));
        record.setType(data.getInteger("Type"));
        record.setResult(data.getBoolean("Result"));
        record.setSimilarity(data.getInteger("Similarity"));
        record.setTime(data.getDate("Time"));
        String imgUrl = Base64Util.saveRecordPhoto(data.getString("CamPhoto"));
        record.setPhoto(imgUrl);
        return record;
    }

    /**
     * 获取性别
     * @param sex
     * @return
     */
    public static SendFaceUtils.Sex getSex(String sex) {
        if ("女".equals(sex)) {
            return SendFaceUtils.Sex.woman;
        } else {
            return SendFaceUtils.Sex.man;
        }
    }

}
