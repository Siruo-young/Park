//package com.ymkj.property.feign_client;
//
//import com.ymkj.property.entity.response.ResponseBase;
//import com.ymkj.property.exception.MyException;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestMethod;
//import org.springframework.web.bind.annotation.RequestParam;
//
///**
// * @author banban
// * @data 2019-08-09 14:03
// */
//@FeignClient(name = "face-server", fallback = FaceNewConnectionFallBack.class)
//public interface FaceNewConnection {
//
//    /**
//     * 下发人脸
//     *
//     * @param serialNumbers
//     * @param name
//     * @param sex
//     * @param cardId
//     * @param start
//     * @param end
//     * @param imgUrl
//     * @return
//     */
//    @RequestMapping(value = "/facenew/add", method = RequestMethod.POST)
//    public ResponseBase addFace(@RequestParam(value = "serialNumbers") String serialNumbers,
//                                @RequestParam(value = "name") String name,
//                                @RequestParam(value = "sex") String sex,
//                                @RequestParam(value = "cardId") String cardId,
//                                @RequestParam(value = "start") String start,
//                                @RequestParam(value = "end") String end,
//                                @RequestParam(value = "imgUrl") String imgUrl,
//                                @RequestParam(value = "type") Integer type,
//                                @RequestParam(value = "userId") String userId);
//
//    /**
//     * 人脸机开闸
//     *
//     * @param serialNumber
//     * @return
//     * @throws MyException
//     */
//    @RequestMapping("/facenew/open")
//    public ResponseBase open(@RequestParam(value = "serialNumber") String serialNumber) throws MyException;
//
//    /**
//     * 删除人脸
//     *
//     * @param serialNumbers
//     * @param userId
//     * @return
//     */
//    @RequestMapping("/facenew/delete")
//    public ResponseBase delete(@RequestParam(value = "serialNumbers") String serialNumbers,
//                               @RequestParam(value = "userId") String userId) throws MyException;
//
//}
