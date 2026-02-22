package com.ymkj.property.controller;


import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.utils.Base64Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: lemon
 * @Date: 2019/12/2 10:05
 */
@Slf4j
@RestController
@RequestMapping("/upload")
public class UploadImage {


    @PostMapping("/image")
    public ResponseBase update(@RequestBody String image) {
        String photo = "";
        try {
            photo = Base64Util.saveImageForOther(image);
        } catch (Exception e) {
            log.error("保存图片失败：" + e);
        }
        return ResponseBase.success(photo);
    }


}
