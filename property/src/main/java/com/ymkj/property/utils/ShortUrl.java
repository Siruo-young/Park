package com.ymkj.property.utils;

import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: lemon
 * @Date: 2019/11/11 13:52
 */
public class ShortUrl {

//id，访问开始时间，结束时间，

//访问界面的

    public static void main(String[] args) throws IOException {

        String url = "https://45dwz.cn/apicreate.php?token=ssY9JrMsGRTIFQnH4bpz5QzBvLs3MFhk";

        Map<String,Object> map = new HashMap<>();
        map.put("url","http://property.ymqct.com/home/visit/form?userId=36&propertyId=48&startTime=1573193760000&endTime=1573195020000");

        String s = HttpCliUtils.doPost(url, map);

        JSONObject jsonObject = JSONObject.parseObject(s);

        String shortUrl = jsonObject.get("shortUrl").toString();

        System.out.println(shortUrl);


    }









}
