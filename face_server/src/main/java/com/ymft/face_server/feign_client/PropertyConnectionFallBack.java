package com.ymft.face_server.feign_client;

import com.ymft.face_server.entity.response.ResponseBase;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-08-08 17:41
 */
@Component
public class PropertyConnectionFallBack implements PropertyConnection
{

    @Override
    public ResponseBase updateStatus(@RequestParam String serialNumber, @RequestParam Integer status) {
        return ResponseBase.expectationFailed("更新第三方人脸机状态失败！");
    }

    @Override
    public String saveRecord(String jsonData) {
        return "调用物业端记录失败";
    }

    @Override
    public String getPropertyDetail(String serialNumber) {
        return null;
    }

    @Override
    public String getPhoto(String name) {
        return null;
    }

    @Override
    public String newSaveRecord(String jsonData) {
        return null;
    }


}
