package com.ymft.ymft_image.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.ymft_image.util.DateUtil;
import com.ymft.ymft_image.util.FileUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/upload")
@Api(tags = "文件上传API")
public class ImageController {

    @Value("${server.port}")
    private String port;
    //获取本机ip
    @Value("${face.host}")
    private String host;
    //图片存放根路径
    @Value("${face.rootPath}")
    private String rootPath;
    //图片存放根目录下的子目录
    @Value("${face.sonPath}")
    private String sonPath;

    @ApiOperation(value = "图片上传")
    @RequestMapping(value = "/image", method = RequestMethod.POST)
    public Result imageUpload(@RequestBody String image) {
        try {
            log.info("image:{}" + image);
            MultipartFile multipartFile = FileUtil.base64ToMultipart(image);
            if (multipartFile == null || multipartFile.isEmpty()) {
                return Result.FAIL();
            }
            // 获取文件名
            String fileName = UUID.randomUUID().toString() + ".jpg";
            String dateStr = DateUtil.getDate("yyyyMMdd") + "/";
            // 设置文件上传后的路径
            String filePath = rootPath + sonPath + dateStr;
            log.info("上传的文件路径" + filePath);
            log.info("整个图片路径：" + host + ":" + port + sonPath + dateStr + fileName);
            //创建文件路径
            File dest = new File(filePath + fileName);
            String imgUrl = "http://" + host + ":" + port + sonPath + dateStr + fileName;
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                //假如文件不存在即重新创建新的文件已防止异常发生
                dest.getParentFile().mkdirs();
            }

            multipartFile.transferTo(dest);
            return new Result(ResultCode.SUCCESS, imgUrl);
        } catch (Exception e) {
            log.error("图片上传报错", e);
            return Result.ERROR(e);
        }

    }


}
