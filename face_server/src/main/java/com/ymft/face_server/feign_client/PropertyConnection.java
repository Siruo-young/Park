package com.ymft.face_server.feign_client;

import com.ymft.face_server.entity.response.ResponseBase;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhengyue
 * @data 2019-08-09 14:03
 */
@FeignClient(value = "property", fallback = PropertyConnectionFallBack.class)
public interface PropertyConnection {

    @RequestMapping(value = "/faceMachine/updateStatus", method = RequestMethod.POST)
    public ResponseBase updateStatus(@RequestParam(value = "serialNumber") String serialNumber,
                                     @RequestParam(value = "status") Integer status);

    @RequestMapping(value = "/record/saveRecord", method = RequestMethod.POST)
    public String saveRecord(@RequestParam(value = "jsonData") String jsonData);

    //通过serialNumber获取物业信息
    @RequestMapping(value = "/record/getPropertyDetail", method = RequestMethod.GET)
    public String getPropertyDetail(@RequestParam(value = "serialNumber") String serialNumber);

    @RequestMapping(value = "/personApply/getPhoto", method = RequestMethod.GET)
    public String getPhoto(@RequestParam(value = "name") String name);

    @RequestMapping(value = "/record/newSaveRecord", method = RequestMethod.POST)
    public String newSaveRecord(@RequestParam(value = "jsonData") String jsonData);

}
