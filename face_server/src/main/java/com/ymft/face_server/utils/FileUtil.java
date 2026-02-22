package com.ymft.face_server.utils;

import com.ymft.face_server.entity.BASE64DecodedMultipartFile;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

public class FileUtil {

    public static MultipartFile base64ToMultipart(String base64) {

        if (StringUtils.isEmpty(base64)) return null;
        String[] baseStrs = base64.split(",");

        Base64.Decoder decoder1 = Base64.getDecoder();
        byte[] b = new byte[0];
        b = decoder1.decode(baseStrs[1].replaceAll("\r\n", ""));

        for (int i = 0; i < b.length; ++i) {
            if (b[i] < 0) {
                b[i] += 256;
            }
        }

        return new BASE64DecodedMultipartFile(b, baseStrs[0]);
    }

}
