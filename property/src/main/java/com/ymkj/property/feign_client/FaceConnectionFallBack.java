package com.ymkj.property.feign_client;

import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import org.springframework.stereotype.Component;

/**
 * @author zhengyue
 * @data 2019-08-08 17:41
 */
@Component
public class FaceConnectionFallBack implements FaceConnection
{

    @Override
    public ResponseBase addFace(String serialNumbers, String name, String sex, String cardId, String start, String end, String imgUrl, Integer type,String userId) {
        return ResponseBase.expectationFailed("人脸机连接失败！");
    }

    @Override
    public ResponseBase getStatus(String serialNumber) throws MyException {
        throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "人脸机服务器已掉线，请稍后重试！");
    }

    @Override
    public ResponseBase deleteAll(String serialNumbers) throws MyException {
        throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "人脸机服务器异常，删除人脸失败！");
    }

    @Override
    public ResponseBase open(String serialNumber) throws MyException {
        throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "人脸机服务器异常，开闸失败！");
    }

    @Override
    public ResponseBase delete(String serialNumbers, String userId) throws MyException {
        throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "人脸机服务器异常，删除人脸失败！");
    }

    @Override
    public String getOldFaceMachine(String serialNumbers) {
        return null;
    }

}
