package com.ymft.face_server.utils;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.imageio.stream.FileImageInputStream;
import java.io.*;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class Base64Util {

    private static String hostIp;
    private static String port;
    private static String disc;
    private static String photo;
    private static String record;
    private static String person;
    private static String rootPath;
    private static String sonPath;

    @Value("${custom.face.hostIp}")
    public void setHostIp(String hostIp) {
        this.hostIp = hostIp;
    }

    @Value("${server.port}")
    public void setPort(String port) {
        this.port = port;
    }

    @Value("${custom.card.disc}")
    public void setDisc(String disc) {
        this.disc = disc;
    }

    @Value("${custom.card.photo}")
    public void setPhoto(String photo) {
        this.photo = photo;
    }

    @Value("${custom.card.record}")
    public void setRecord(String record) {
        this.record = record;
    }

    @Value("${custom.card.person}")
    public void setPerson(String person) {
        this.person = person;
    }

    @Value("${custom.face.rootPath}")
    public void setRootPath(String rootPath) {
        this.rootPath = rootPath;
    }

    @Value("${custom.face.sonPath}")
    public void setSonPath(String sonPath) {
        this.sonPath = sonPath;
    }

    /**
     * 上传头像保存
     *
     * @param imgStr
     * @return
     */
    public static String savePerson(String imgStr) {
        return generateImage(imgStr, person, UUIDUtils.getUuid());
    }

    /**
     * 拍照保存
     *
     * @param imgStr
     * @return
     */
    public static String savePhoto(String imgStr) {
        return generateImage(imgStr, photo, UUIDUtils.getUuid());
    }

    /**
     * 过闸保存
     *
     * @param imgStr
     * @return
     */
    public static String saveRecordPhoto(String imgStr) {
        return generateImage(imgStr, record, UUIDUtils.getUuid());
    }

    /**
     * 通行记录图片保存
     *
     * @param imgStr
     * @return
     */
    public static String saveImageForRecord(String imgStr) {
        return generateImage(imgStr, "record", UUIDUtils.getUuid());
    }

    /**
     * 字符串转图片
     *
     * @param imgStr
     * @return
     */
    //base64字符串转化成图片
    public static String generateImage(String imgStr, String fileName, String name) {
        //对字节数组字符串进行Base64解码并生成图片
        if (imgStr == null) {//图像数据为空
            return "";
        }
        imgStr = imgStr.replaceAll("data:image/jpeg;base64,", "");
        BASE64Decoder decoder = new BASE64Decoder();
        OutputStream out = null;
        try {
            //Base64解码
            byte[] b = decoder.decodeBuffer(imgStr);
            for (int i = 0; i < b.length; ++i) {
                if (b[i] < 0) {//调整异常数据
                    b[i] += 256;
                }
            }
            File file = new File(disc + fileName);
            //如果文件夹不存在则创建
            if (!file.exists() && !file.isDirectory()) {
                file.mkdir();
            }
            //生成jpeg图片
            String imgFilePath = disc + fileName + "/" + name + ".jpg";//新生成的图片
            out = new FileOutputStream(imgFilePath);
            out.write(b);
            out.flush();
        } catch (Exception e) {
            log.error("将base64转换为图片失败：" + e);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        //if (fileName.equals("Property")){
        return "http://" + hostIp + ":" + port + "/img/" + name + ".jpg";//生成访问路径
        // }
        //return  "http://" + hostIp + ":" + port + "/img/" + fileName + "/"+ name + ".jpg";//生成访问路径
    }

    /**
     * 图片转字符串
     *
     * @param image
     * @return
     */
    public static String encode(byte[] image) {
        BASE64Encoder decoder = new BASE64Encoder();
        return replaceEnter(decoder.encode(image));
    }

    public static String encode(String uri) {
        BASE64Encoder encoder = new BASE64Encoder();
        return replaceEnter(encoder.encode(uri.getBytes()));
    }

    /**
     * @return
     * @path 图片路径
     */

    public static byte[] imageTobyte(String path) {
        byte[] data = null;
        FileImageInputStream input = null;
        try {
            input = new FileImageInputStream(new File(path));
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int numBytesRead = 0;
            while ((numBytesRead = input.read(buf)) != -1) {
                output.write(buf, 0, numBytesRead);
            }
            data = output.toByteArray();
            output.close();
            input.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return data;
    }


    public static String replaceEnter(String str) {
        String reg = "[\n-\r]";
        Pattern p = Pattern.compile(reg);
        Matcher m = p.matcher(str);
        return m.replaceAll("");
    }

    public static String base64ToImage(@RequestBody String image) {
        try {
            log.info("image:{}" + image);
            MultipartFile multipartFile = FileUtil.base64ToMultipart(image);
            if (multipartFile == null || multipartFile.isEmpty()) {
                return "";
            }
            // 获取文件名
            String fileName = UUID.randomUUID().toString() + ".jpg";
            String dateStr = DateUtil.getDate("yyyyMMdd") + "/";
            // 设置文件上传后的路径
            String filePath = rootPath + sonPath + dateStr;
            log.info("上传的文件路径" + filePath);
            log.info("整个图片路径：" + hostIp + ":" + port + sonPath + dateStr + fileName);
            //创建文件路径
            File dest = new File(filePath + fileName);
            String imgUrl = "http://" + hostIp + ":" + port + sonPath + dateStr + fileName;
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                //假如文件不存在即重新创建新的文件已防止异常发生
                dest.getParentFile().mkdirs();
            }

            multipartFile.transferTo(dest);
            return imgUrl;
        } catch (Exception e) {
            log.error("图片上传报错", e);
            return "";
        }

    }


}