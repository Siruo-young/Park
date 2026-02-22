package com.ymkj.property.utils.faceUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


import net.sf.json.JSONObject;

public class personnel {
	/**
	 * 请求地址ַ
	 */
	public static String url= "http://dooropenapi.cpyht.com/api";
	/**
	 * 平台分配的应用Id,用于标识用户，用户将APPID 放入访问请求，以便智能设备平台识别访问者的身份
	 */
	public static String appid= "mjce55eba54da18029";
	/**
	 * 用于加密签名字符串和服务器端验证签名字符串的密钥
	 */
	public static String  appsecret = "80af998940d64e529522efd0d7fbbd43";





	/**
	 * 获取人员
	 */
	public static void GetPersonnelAuth()
	{
		//发送的方法
		String ddurl=url + "/personnel/getauth.do";
		//设备编号
		String deviceno="";
		//用户编号
		String personelnoes="null";
		//时间字符串

		String timestemp=(new SimpleDateFormat("yyyyMMddHHmmssSSS")).format(new Date()) ;

		Map <String,String> params=new HashMap <String,String>();
		params.put("appid", appid);
		params.put("deviceno", deviceno);
		params.put("personnelnoes", personelnoes);
		params.put("timestemp", timestemp);

		String sign=	MD5.md5(Untils.createLinkString(params)+"&key="+appsecret);
		params.put("sign", sign);

		try{
			JSONObject  myJson = JSONObject.fromObject(params);
			System.out.print(myJson);
			String reluststr =	HttpTool.doPost( ddurl  , myJson.toString());
			System.out.print("返回:"+reluststr);
		}catch(Exception ex){

			System.out.print(ex.getMessage());
		}


	}
	/**
	 * 新增人员获取人员
	 */
	public static void AddPersonnel()
	{try {
		//发送的方法
		String ddurl=url + "/personnel/insert.do";
		//设备编号
		String deviceno="";

		//时间字符串
		String timestemp=(new SimpleDateFormat("yyyyMMddHHmmssSSS")).format(new Date()) ;


		Map <String,String> params=new HashMap <String,String>();
		params.put("appid", appid);
		params.put("deviceno", deviceno);

		params.put("timestemp", timestemp);


		PersonnelModel data=new PersonnelModel( "张三3", "5DBB2AA5ABDFC3C3", "2019-04-16 00:00:00", "123454566767", "2019-05-16 00:00:00", 1,  "研发组",
				"440303199509058538", "测试","2019-04-16 00:00:00" , "2019-04-16 00:00:00", "深圳",  "汉族", "15815058057", 2,
				"2019-04-16 00:00:00", 1);

		params.put("data",JSONObject.fromObject(data).toString() );


		String sign=	MD5.md5(Untils.createLinkString(params)+"&key="+appsecret);
		params.put("sign", sign);

		JSONObject  myJson = JSONObject.fromObject(params);
		System.out.print(myJson);
		String reluststr =	HttpTool.doPost( ddurl  , myJson.toString());
		System.out.print("返回:"+reluststr);
	}catch(Exception ex){

		System.out.print(ex.getMessage());
	}


	}


	/**
	 * 重启设备
	 */
	public static void ReStartDevice()
	{try {
		//发送的方法
		String ddurl=url + "/device/restart.do";
		//设备编号
		String deviceno="7c5fc99c8a04692f";

		//时间字符串
		String timestemp=(new SimpleDateFormat("yyyyMMddHHmmssSSS")).format(new Date()) ;




		Map <String,String> params=new HashMap <String,String>();
		params.put("appid", appid);
		params.put("deviceno", deviceno);
		params.put("timestemp", timestemp);


		DeviceModel data=new DeviceModel( deviceno);

		params.put("data",JSONObject.fromObject(data).toString() );


		String sign=	MD5.md5(Untils.createLinkString(params)+"&key="+appsecret);
		params.put("sign", sign);

		JSONObject  myJson = JSONObject.fromObject(params);
		System.out.print(myJson);
		String reluststr =	HttpTool.doPost( ddurl  , myJson.toString());
		System.out.print("返回:"+reluststr);
	}catch(Exception ex){

		System.out.print(ex.getMessage());
	}


	}


	public    static void main(String[] args) 
	{
		ReStartDevice();

	}





}
