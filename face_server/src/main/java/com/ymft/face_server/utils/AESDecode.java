package com.ymft.face_server.utils;

import org.apache.commons.codec.binary.Base64;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * @Author: lemon
 * @Date: 2019/9/20 17:08
 */
public class AESDecode {

    /**
     * 解密
     * @param content 解密内容
     * @param proof 解密的原始秘钥
     * @return
     * @throws Exception
     */
    public static String getVelue(String content,String proof) throws Exception {
         //proof = "46ade17bdb324de4084e1ecbad80327e";
        //获取数字 的数组
        String[] nums = proof.split("[\\D]+");
        //定义秘钥 起始位置
        int ciphertnum = 0;
        String lastNum = nums[nums.length - 1];
        //获取最后一组数字
        if (lastNum.length() > 1) {//判断若最后一组数字长度超出1 则截取最后一位
            lastNum = lastNum.substring(lastNum.length() - 1, lastNum.length());
        }
        ciphertnum = Integer.parseInt(lastNum);
        //获取秘钥
        String substring = proof.substring(ciphertnum, ciphertnum + 16);

        String decrypt = decrypt(content, substring);
        return  decrypt;
    }

    // 解密
    public static String decrypt(String sSrc, String sKey) throws Exception {
        // 判断Key是否正确
        if (sKey == null) {
            System.out.print("Key为空null");
            return null;
        }
        // 判断Key是否为16位
        if (sKey.length() != 16) {
            System.out.print("Key长度不是16位");
            return null;
        }
        byte[] raw = sKey.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, skeySpec);
        byte[] encrypted1 = new Base64().decode(sSrc);//先用base64解密
        byte[] original = cipher.doFinal(encrypted1);
        String originalString = new String(original, "utf-8");
        return originalString;
    }

    @Test
    public void  bb(){
        String cc = "";
        try {
            cc= AESDecode.getVelue("Q4rm/c3IORtItTuNiAXLHO83eUP+an/TJMQad3tz6nwoba8ym53heZOKFmSISil01XSTo53g6jDbCsR5bE753QBJ36jVqVINNGd4MH0HnFWnPWWtZOgcWhYqo81ONq7kP1Qca9220MHR7Vha6icwGdfvanwGPPnsfiuS3BBDUSFB11Vq2BsYXKAvhpgD2rJ6WUCLNrQbrP4mWvrG4P145Os2AgMinEJLaxRuBcXb+64byEv+QaUqEP144tYm0imph3HoT4+MNoawYtsFeyeEU/tGT+7kgcsEQaID0D6RMEGnZ5PKx5697doOwMaDTC+pg+isDr4+Bf3aL/q+1gOevORKStSRPomCzLS0uCqLHSBmNVQPRiOUS8iYsfANmoKmuklyyRmh/LVjyl4ms6S1wP6W23RY2Ia7oVGoNoN24WyhP4GU2IZ/60e3wy75yLayrdHaDFP8EsXO4taWoh3DcJSscvsuqX6NPfLN/o7k0tc=","46ade17bdb324de4084e1ecbad80327e");
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(cc);
    }

    //原始数据
    /*
    向杭州知坤科技测试2推送，keys={proof=46ade17bdb324de4084e1ecbad80327e};cipherText=Q4rm/c3IORtItTuNiAXLHO83eUP+an/TJMQad3tz6nwoba8ym53heZOKFmSISil01XSTo53g6jDbCsR5bE753QBJ36jVqVINNGd4MH0HnFWnPWWtZOgcWhYqo81ONq7kP1Qca9220MHR7Vha6icwGdfvanwGPPnsfiuS3BBDUSFB11Vq2BsYXKAvhpgD2rJ6WUCLNrQbrP4mWvrG4P145Os2AgMinEJLaxRuBcXb+64byEv+QaUqEP144tYm0imph3HoT4+MNoawYtsFeyeEU/tGT+7kgcsEQaID0D6RMEGnZ5PKx5697doOwMaDTC+pg+isDr4+Bf3aL/q+1gOevORKStSRPomCzLS0uCqLHSBmNVQPRiOUS8iYsfANmoKmuklyyRmh/LVjyl4ms6S1wP6W23RY2Ia7oVGoNoN24WyhP4GU2IZ/60e3wy75yLayrdHaDFP8EsXO4taWoh3DcJSscvsuqX6NPfLN/o7k0tc=
     */



}
