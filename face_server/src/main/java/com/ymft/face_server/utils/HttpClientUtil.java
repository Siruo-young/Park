package com.ymft.face_server.utils;


import com.alibaba.druid.support.json.JSONUtils;
import com.ymft.face_server.entity.response.ResponseCode;
import com.ymft.face_server.exception.FaceException;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.util.PublicSuffixMatcher;
import org.apache.http.conn.util.PublicSuffixMatcherLoader;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public abstract class HttpClientUtil {
    private static Logger log = LoggerFactory.getLogger(HttpClientUtil.class);


    private static RequestConfig requestConfig = RequestConfig.custom()
            .setSocketTimeout(15000)
            .setConnectTimeout(15000)
            .setConnectionRequestTimeout(15000)
            .build();

    private HttpClientUtil() {
    }

    /**
     * 发送 get请求
     *
     * @param httpUrl
     */
    public static String sendGet(String httpUrl, Map<String, String> headers) throws FaceException {
        HttpGet httpGet = new HttpGet(httpUrl);// 创建get请求
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpGet.setHeader(entry.getKey(), entry.getValue());
            }
        }
        return sendHttp(httpGet);
    }

    /**
     * 发送 get请求
     *
     * @param httpUrl
     */
    public static String sendGet(String httpUrl) throws FaceException {
        HttpGet httpGet = new HttpGet(httpUrl);// 创建get请求
        return sendHttp(httpGet);
    }

    /**
     * 发送 get请求
     *
     * @param httpUrl
     * @param params  参数(格式:key1=value1&key2=value2)
     */
    public static String sendGet(String httpUrl, String params) throws FaceException {
        httpUrl = httpUrl + "?" + params;
        HttpGet httpGet = new HttpGet(httpUrl);// 创建get请求
        return sendHttp(httpGet);
    }

    /**
     * 发送 post请求
     *
     * @param httpUrl 地址
     */
    public static String sendPost(String httpUrl) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        return sendHttp(httpPost);
    }

    /**
     * 发送 get请求
     *
     * @param httpUrl
     */
    public static String sendPostContainHeaders(String httpUrl, Map<String, String> headers) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建get请求
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpPost.setHeader(entry.getKey(), entry.getValue());
            }
        }
        return sendHttp(httpPost);
    }


    /**
     * 发送 post请求
     *
     * @param httpUrl 地址
     * @param params  参数(格式:key1=value1&key2=value2)
     */
    public static String sendPost(String httpUrl, String params) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        try {
            //设置参数
            StringEntity stringEntity = new StringEntity(params, "UTF-8");
            stringEntity.setContentType("application/x-www-form-urlencoded");
            httpPost.setEntity(stringEntity);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sendHttp(httpPost);
    }

    /**
     * 发送 post请求
     *
     * @param httpUrl 地址
     * @param maps    参数
     */
    public static String sendPost(String httpUrl, Map<String, Object> maps) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        // 创建参数队列
        List<NameValuePair> nameValuePairs = new ArrayList<NameValuePair>();
        for (String key : maps.keySet()) {
            nameValuePairs.add(new BasicNameValuePair(key, maps.get(key).toString()));
        }
        try {
            httpPost.setEntity(new UrlEncodedFormEntity(nameValuePairs, "UTF-8"));
            //System.out.println("httpPost: "+httpPost.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sendHttp(httpPost);
    }

    /**
     * 发送 post请求
     *
     * @param httpUrl 地址
     * @param maps    参数
     */
    public static String sendPostOfJson(String httpUrl, Map<String, Object> maps) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost

        try {
            StringEntity stringEntity = new StringEntity(JSONUtils.toJSONString(maps), "UTF-8");
            stringEntity.setContentType("application/json");
            httpPost.setEntity(stringEntity);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sendHttp(httpPost);
    }

    /**
     * 发送 post请求
     *
     * @param httpUrl 地址
     */
    public static String sendPostOfJson(String httpUrl, String jsonDate) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        try {
            StringEntity stringEntity = new StringEntity(JSONUtils.toJSONString(jsonDate), "UTF-8");
            stringEntity.setContentType("application/json");
            httpPost.setEntity(stringEntity);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sendHttp(httpPost);
    }

    /**
     * 发送 post请求（带文件）
     *
     * @param httpUrl   地址
     * @param maps      参数
     * @param file 附件
     */
    public static String sendPost(String httpUrl, Map<String, Object> maps, File file) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        MultipartEntityBuilder meBuilder = MultipartEntityBuilder.create();
        for (String key : maps.keySet()) {
            meBuilder.addPart(key, new StringBody(maps.get(key).toString(), ContentType.TEXT_PLAIN));
        }
        FileBody fileBody = new FileBody(file);
        meBuilder.addPart("file", fileBody);
        HttpEntity reqEntity = meBuilder.build();
        httpPost.setEntity(reqEntity);
        return sendHttp(httpPost);
    }

    /**
     * 发送 post请求（带文件）
     *
     * @param httpUrl   地址
     * @param maps      参数
     * @param fileLists 附件
     */
    public static String sendPost(String httpUrl, Map<String, String> maps, List<File> fileLists) throws FaceException {
        HttpPost httpPost = new HttpPost(httpUrl);// 创建httpPost
        MultipartEntityBuilder meBuilder = MultipartEntityBuilder.create();
        for (String key : maps.keySet()) {
            meBuilder.addPart(key, new StringBody(maps.get(key), ContentType.TEXT_PLAIN));
        }
        for (File file : fileLists) {
            FileBody fileBody = new FileBody(file);
            meBuilder.addPart("files", fileBody);
        }
        HttpEntity reqEntity = meBuilder.build();
        httpPost.setEntity(reqEntity);
        return sendHttp(httpPost);
    }

    /**
     * 发送 get请求Https
     *
     * @param httpUrl
     */
    public static String sendGets(String httpUrl) throws FaceException {
        HttpGet httpGet = new HttpGet(httpUrl);// 创建get请求
        return sendHttpsGet(httpGet);
    }

    public static <T extends HttpRequestBase> String sendHttp(T http) throws FaceException {
        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        HttpEntity entity = null;
        String responseContent = null;
        try {
            // 创建默认的httpClient实例.
            httpClient = HttpClients.createDefault();
            http.setConfig(requestConfig);
            // 执行请求
            response = httpClient.execute(http);
            entity = response.getEntity();
            responseContent = EntityUtils.toString(entity, "UTF-8");
        } catch (Exception e) {
            throw new FaceException(ResponseCode.BAD_REQUEST.code, "推送失败，目标地址不可用！");
        } finally {
            try {
                // 关闭连接,释放资源
                if (response != null) {
                    response.close();
                }
                if (httpClient != null) {
                    httpClient.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return responseContent;
    }

    private static <T extends HttpRequestBase> String sendHttpsGet(T http) throws FaceException {
        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        HttpEntity entity = null;
        String responseContent = null;
        try {
            // 创建默认的httpClient实例.
            PublicSuffixMatcher publicSuffixMatcher = PublicSuffixMatcherLoader.load(new URL(http.getURI().toString()));
            DefaultHostnameVerifier hostnameVerifier = new DefaultHostnameVerifier(publicSuffixMatcher);
            httpClient = HttpClients.custom().setSSLHostnameVerifier(hostnameVerifier).build();
            http.setConfig(requestConfig);
            // 执行请求
            response = httpClient.execute(http);
            entity = response.getEntity();
            responseContent = EntityUtils.toString(entity, "UTF-8");
        } catch (Exception e) {
            throw new FaceException(ResponseCode.BAD_REQUEST.code, "人脸机通信异常！");
        } finally {
            try {
                // 关闭连接,释放资源
                if (response != null) {
                    response.close();
                }
                if (httpClient != null) {
                    httpClient.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return responseContent;
    }
}