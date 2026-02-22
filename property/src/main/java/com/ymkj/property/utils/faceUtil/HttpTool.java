package com.ymkj.property.utils.faceUtil;


import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.junit.Test;

import java.util.Map;


public class HttpTool {


    public static String doPost(String url, String json) {
        HttpPost post = new HttpPost(url);
        String response = null;
        try {
            StringEntity s = new StringEntity(json, "UTF-8"); // 中文乱码在此解决
            s.setContentType("application/json");
            post.setEntity(s);
            HttpResponse res = HttpClients.createDefault().execute(post);
            if (res.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String result = EntityUtils.toString(res.getEntity());// 返回json格式：
                response = result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response;
    }
    //import org.apache.commons.httpclient.HttpStatus;

    @Test
    public void aa(){
        String bbb = "{\n" +
                "\t\"app_id\": \"saGYXMhqryMStTrL\",\n" +
                "\t\"mobile\": \"17867936988\",\n" +
                "\t\"nonce_str\": \"FjjwqKHL8pyYVEZB50kIG5hoPr4aspmm\",\n" +
                "\t\"sign\": \"2A398422B28F8BA863DE1E9D5A5CAC9C\"\n" +
                "}\n";
        String s = HttpTool.doPost("http://api.test.lkswapp.com/ext/register", bbb);
        System.out.println(s);


    }


    public static void main(String[] args) {
        String url = "http://127.0.0.1:8099/record/newFaceRecord";
        String data = "{\n" +
                "   \"timestemp\": \"20190111165258365\",\n" +
                "   \"appid\": \"mj564674071ffe6929\",\n" +
                "   \"sign\": \"1A9527F7105F32AA52891E90A0685E8B\",\n" +
                "   \"data\": \"{\\\"Device_No\\\":\\\"2002250099469\\\",\\\"Device_AppID\\\":\\\"mj564674071ffe6929\\\"}\",\n" +
                "   \"deviceno\": \"2002250099469\"\n" +
                "}";

        String data1 = "{\n" +
                "   \"id\":\"35a67419-448c-4d7a-8963-42676bb4f204\",\n" +
                "   \"time\":\"2019.02.11 13:30:20\",\n" +
                "   \"name\":\"张三\",\n" +
                "   \"sex\":\"男\",\n" +
                "   \"nation\":\"汉族\",\n" +
                "   \"idNum\":\"430602199203154512\",\n" +
                "   \"birthday\":\"1992.03.15\",\n" +
                "   \"address\":\"湖南省岳阳市岳阳楼区万科花园\",\n" +
                "   \"depart\":\" 湖南省岳阳市岳阳楼区公安局\",\n" +
                "   \"validStart\":\"2018.10.01\",\n" +
                "   \"validEnd\":\"2019.10.30\",\n" +
                "   \"mac\":\"00:A4:D7:D3:FF:A8\",\n" +
                "   \"inout\":\"0\",\n" +
                "   \"openType\":\"0\",\n" +
                "   \"resultStatus\":\"1\",\n" +
                "   \"scenePhoto\":\"Base64字符串\",\n" +
                "   \"userPhoto\": \"Base64字符串\"\n" +
                "}";

        Map<String, Object> map = json2map(data1);
        Object name = map.get("address");
        System.out.println("address:"+name);
        //String s = HttpTool.doPost(url, data1);
        //System.out.println(s);
    }

    public static Map<String, Object> json2map(String str_json) {
        Map<String, Object> res = null;
        try {
            Gson gson = new Gson();
            res = gson.fromJson(str_json, new TypeToken<Map<String, Object>>() {
            }.getType());
        } catch (JsonSyntaxException e) {
        }
        return res;
    }


}
