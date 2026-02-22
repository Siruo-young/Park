package com.ymft.face_server.webscoket;

/**
 * @author zhengyue
 * @data 2019-07-05 10:18
 */
public enum MsgType {
    //获取设备详细信息
    regist,
    //添加黑白名单
    add,
    //删除单个黑白名单
    delete,
    //删除所有黑白名单
    deleteAll,
    //设置人脸机参数
    settings,
    //人脸通行数据上传
    record,
    //开闸
    open
    ;
}
