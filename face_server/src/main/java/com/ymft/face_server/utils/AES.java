package com.ymft.face_server.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class AES {

    /**
     * 根据parkingId和carNo获取实时秘钥及秘钥隐藏串
     * @param info
     * @return
     * @throws Exception
     */
    public static Map<String, String> getKey(String info)  {
        Map<String, String> keys = new HashMap<String, String>(2);
        String proof = "";
        String key = "";
        try {
            String text = info + System.currentTimeMillis();
            proof = md5(text);
            key = getKeyByProof(proof);
        } catch (Exception e) {
            log.error("获取key失败：" + e);
        }
        keys.put("proof", proof);
        keys.put("key", key);
        return keys;
    }

    /**
     * 根据md5 获取秘钥
     * @param proof
     * @return
     */
    public static String getKeyByProof(String proof) throws Exception {
        //获取数字 的数组
        String[] nums = proof.split("[\\D]+");
        //定义秘钥 起始位置
        int ciphertnum = 0;
        String lastNum = nums[nums.length - 1];//获取最后一组数字
        if (lastNum.length() > 1) {//判断若最后一组数字长度超出1 则截取最后一位
            lastNum = lastNum.substring(lastNum.length() - 1, lastNum.length());
        }
        ciphertnum = Integer.parseInt(lastNum);
        //获取秘钥
        return proof.substring(ciphertnum, ciphertnum + 16);
    }

    /**
     * 根据信息 获取秘钥
     * @param text
     * @return
     */
    public static String md5(String text) {
        String result = "";//通过result返回结果值
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");//1.初始化MessageDigest信息摘要对象,并指定为MD5不分大小写都可以
            md.update(text.getBytes());//2.传入需要计算的字符串更新摘要信息，传入的为字节数组byte[],将字符串转换为字节数组使用getBytes()方法完成
            byte b[] = md.digest();//3.计算信息摘要digest()方法,返回值为字节数组
            int i;//定义整型
            //声明StringBuffer对象
            StringBuffer buf = new StringBuffer("");
            for (int offset = 0; offset < b.length; offset++) {
                i = b[offset];//将首个元素赋值给i
                if (i < 0)
                    i += 256;
                if (i < 16)
                    buf.append("0");//前面补0
                buf.append(Integer.toHexString(i));//转换成16进制编码
            }
            result = buf.toString();//转换成字符串
        } catch (NoSuchAlgorithmException e) {
            log.error("MD5加密失败：" + e);
        }
        return result;//返回结果
    }
    // 加密
    public static String encrypt(String sSrc, String sKey) throws Exception {
        if (sKey == null) {
            log.info("Key为空null");
            return null;
        }
        // 判断Key是否为16位
        if (sKey.length() != 16) {
            log.info("Key长度不是16位");
            return null;
        }
        byte[] raw = sKey.getBytes("utf-8");
        SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//"算法/模式/补码方式"
        cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
        byte[] encrypted = cipher.doFinal(sSrc.getBytes("utf-8"));

        return new Base64().encodeToString(encrypted);//此处使用BASE64做转码功能，同时能起到2次加密的作用。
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

}
