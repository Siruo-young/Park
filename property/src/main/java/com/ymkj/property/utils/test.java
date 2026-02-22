package com.ymkj.property.utils;

import org.junit.Test;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.springframework.util.DigestUtils;

/**
 * @Author: lemon
 * @Date: 2019/12/18 14:11
 */
public class test {

    @Test
    public void aa() throws NoSuchAlgorithmException, UnsupportedEncodingException {
        String sec = "aaa";
  // 确定计算方法
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        Base64.Encoder base64Encoder = Base64.getEncoder();
        // 加密字符串
        String s = base64Encoder.encodeToString(md5.digest(sec.getBytes("utf-8")));
        System.out.println(s);

    }

    @Test
    public void bb(){
        String sec = "/device/list"+"4200efc681e2d01dca19dea30f2bca6b";
        String md5Password = DigestUtils.md5DigestAsHex(sec.getBytes());
        System.out.println(md5Password);
    }


    @Test
    public  void outPutToAExcel() throws IOException {
        //导出Excel测试

        List<Teacher> teachers=new ArrayList<Teacher>();
        Teacher a=new Teacher("111@qq.com", "123456", "Eason", "Computer Science");
        Teacher a1=new Teacher("111@qq.com", "123456", "czwon", "Computer Science");
        teachers.add(a);
        teachers.add(a1);
        ExcllUtil excllUtil = new ExcllUtil();
        //excllUtil.outPutToAExcel(teachers,"C:\\Users\\lemon\\Desktop\\练习代码\\teacher.xlsx");


        //导入Excel测试
//        TeacherTableEnhanced one=new TeacherTableEnhanced("C:/Users/XPS/Desktop/教师表格.xlsx");//这里需要输入导入的地址
//        List<Teacher> teachers=one.getFromExcel();//从Excel文件中获取List
//        for(Teacher a:teachers){
//            System.out.println(a);
//        }
    }









}
