//package com.ymkj.property;
//
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.cache.Cache;
//import com.google.common.cache.CacheBuilder;
//import com.netflix.discovery.converters.Auto;
//import com.ymkj.property.dao.*;
//import com.ymkj.property.entity.PersonApply;
//import com.ymkj.property.entity.Property;
//import com.ymkj.property.entity.Record;
//import com.ymkj.property.entity.Visitor;
//import com.ymkj.property.entity.app.Member;
//import com.ymkj.property.service.PayService;
//import com.ymkj.property.service.PropertyService;
//import com.ymkj.property.service.RechargeRecordService;
//import com.ymkj.property.service.WalletRecordService;
//import com.ymkj.property.utils.DateUtils;
//import com.ymkj.property.utils.HttpRequestUtil;
//import com.ymkj.property.utils.MessageSendUtil;
//import com.ymkj.property.utils.SendModeMesUtil;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//import weixin.popular.api.TokenAPI;
//import weixin.popular.bean.token.Token;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.concurrent.TimeUnit;
//
//@RunWith(SpringRunner.class)
//@SpringBootTest
//public class PropertyApplicationTests {
//	@Autowired
//	private PersonApplyDao personApplyDao;
//	@Autowired
//	private RecordDao recordDao;
//	@Autowired
//	private VisitorDao visitorDao;
//	@Autowired
//	private MemberDao memberDao;
//    @Autowired
//	private WalletRecordService walletRecordService;
//    @Autowired
//	private RechargeRecordService rechargeRecordService;
//    @Autowired
//	private SendModeMesUtil sendModeMesUtil;
//
//
//
//    @Test
//	public void aa(){
//    	sendModeMesUtil.spliceAcceptInviteResult(1,1,1,1);
//	}
//
//
//	@Test
//	public void testwallet(){
//		//walletRecordService.updateByOrOrderNum("1000001987649534",2);
//		rechargeRecordService.updateStatus("1000001987649534",2);
//	}
//
//	private String appid = "wx1bede9bcc06ea055";
//
//	private String appsecret ="5e1e3b874dbdb0a71244a4bafcb176b4";
//
//	private String hzymMchid="1545265541";
//
//	private static final Cache<String, Object> cache = CacheBuilder.newBuilder()
//			.expireAfterWrite(110, TimeUnit.MINUTES)
//			.build();
//
//	@Test
//	public void getAccessTokena() {
//		Token token = TokenAPI.token(appid, appsecret);
//		System.out.println("token:"+token.getAccess_token());
//
//	}
//
//	@Test
//	public void  testField(){
//
//		//String sdate,String edate
//		String sdate = "2019-09-22 00:18:11";
//		String edate = "2019-10-22 00:18:11";
//		//TODO 查询数据库之前保存的dateTime，格式为：{"SDate":"2019-09-22 00:18:11","EDate":"2019-10-22 00:18:11"}
//		String oldTime = "{\"SDate\":\"2019-09-22 00:18:11\",\"EDate\":\"2019-10-22 00:18:11\"}";
//
//		JSONObject jsonObject = new JSONObject();
//		jsonObject.put("SDate",sdate);
//		jsonObject.put("EDate",edate);
//		String addString = jsonObject.toString();
//
//        String sendString = oldTime + ";" + addString;
//		System.out.println(sendString);
//
//        //TODO 将sendString更新到数据库，同时调用添加人脸服务
//
//	}
//
//	@Test
//	public void testKeFu(){
//		String url = "https://api.weixin.qq.com/cgi-bin/message/custom/send?access_token=26_4Ivs11hX8bA7_6mN7xFmZ36gRbibc-jypGTYaUBVEks2sOuGyYjeoCEwkTbTOcHhT28sUE-woPpa83TjOqFlCrLQKU-z7F1uJxZpwxFLYfPFUKMMPPWgPJ9IvCx88z9yjBXIfTVccE-X76z-WVAgAJAGFK";
//		String param = "{\n" +
//				"    \"touser\":\"o33lEwPGN2hGMa1u8m4q_U5IrkDM\",\n" +
//				"    \"msgtype\":\"text\",\n" +
//				"    \"text\":\n" +
//				"    {\n" +
//				"         \"content\":\"Hello World\"\n" +
//				"    }\n" +
//				"}\n";
//		String s = HttpRequestUtil.sendXmlPost(url, param);
//		System.out.println(s);
//	}
//
//	@Test
//	public void getAccessToken() {
//		String key = "access_token" + appid;
//		Token token = (Token) cache.getIfPresent(key);
//		if (null == token) {
//			token = TokenAPI.token(appid, appsecret);
//			cache.put(key, token);
//		}
//		System.out.println("token:"+token.getAccess_token());
//	}
//
//
//
//	@Test
//	public void makePersonApply() {
//		int number = 100;
//		List<PersonApply> list = new ArrayList<PersonApply>(number);
//		for (int i = 0; i < number; i++) {
//			PersonApply personApply = new PersonApply();
//			personApply.setUserId(i);
//			personApply.setPhoto("https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1564044553931&di=ca197a4ba7c348527a396281d491d573&imgtype=0&src=http%3A%2F%2Fpic41.nipic.com%2F20140508%2F18609517_112216473140_2.jpg");
//			personApply.setName("张三" + i);
//			personApply.setCardId((371203199209220318l + i) + "");
//			personApply.setPhone((18661629626l + i) + "");
//			personApply.setCreateTime(new Date());
//			personApply.setMemberId(i % 6);
//			personApply.setFaceIds("1,2");
//			personApply.setStatus(0);
//			if (i % 2 == 0) {
//				personApply.setSex(0);
//			} else {
//				personApply.setSex(1);
//			}
//			list.add(personApply);
//		}
//		personApplyDao.saveAll(list);
//
//
//	}
//
//	@Test
//	public void makeRecord() {
//		int number = 300;
//		List<Record> list = new ArrayList<Record>(number);
//		for (int i = 0; i < number; i++) {
//			int a = i / 3;
//			Record record = new Record();
//			record.setName("张三" + a);
//			if (a % 2 == 0) {
//				record.setSex(0);
//			} else {
//				record.setSex(1);
//			}
//			record.setCardId((371203199209220318l + i) + "");
//			record.setPhone((18661629626l + i) + "");
//			record.setRecordTime(DateUtils.randomDate("2019-06-01", "2019-07-26"));
//			if (i % 2 == 0) {
//				record.setRecordAddress("一楼大厅");
//			} else {
//				record.setRecordAddress("二楼会议室");
//			}
//			record.setPhoto("https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1564044553931&di=ca197a4ba7c348527a396281d491d573&imgtype=0&src=http%3A%2F%2Fpic41.nipic.com%2F20140508%2F18609517_112216473140_2.jpg");
//			record.setRecordType(i % 3);
//			list.add(record);
//		}
//		recordDao.saveAll(list);
//	}
//
//	@Test
//	public void makeVisitor() {
//		int number = 100;
//		List<Visitor> list = new ArrayList<Visitor>(number);
//		for (int i = 0; i < number; i++) {
//			Visitor visitor = new Visitor();
//			visitor.setPhoto("http://g.hiphotos.baidu.com/image/pic/item/2e2eb9389b504fc2bbdd8ce9ebdde71191ef6d5f.jpg");
//			visitor.setName("李四" + i);
//			visitor.setSex(i % 2);
//			visitor.setCardId((371203199209220318l + i) + "");
//			visitor.setPhone((18661629626l + i) + "");
//			visitor.setUserId(i);
//			visitor.setVisitBeginTime(new Date());
//			visitor.setVisitEndTime(new Date(System.currentTimeMillis() + 60*3600));
//			list.add(visitor);
//		}
//		visitorDao.saveAll(list);
//	}
//
//	@Test
//	public void makeMember() {
//		int number = 100;
//		List<Member> list = new ArrayList<Member>(number);
//		for (int i = 0; i < number; i++) {
//			Member member = new Member();
//			member.setUserId(1);
//			member.setCardId((371203199209220318l + i) + "");
//			member.setName("测试" + i);
//			member.setPhone((18661629626l + i) + "");
//			member.setPhoto("http://ymft.ymqct.com:9008/img/20190809/adf6f4a0-9c71-4ab6-87f6-26a8772d2ce2.jpg");
//			member.setRelated(2);
//			member.setSex(i % 2);
//			list.add(member);
//		}
//		memberDao.saveAll(list);
//	}
//
//	@Autowired
//	private MessageSendUtil messageSendUtil;
//	@Test
//	public void testMsg(){
//		String message = "好好学习";
//		System.out.println(message);
//		//TODO 删除测试数据
//		boolean b = messageSendUtil.sendMessageToPhone("15155728326", "尊敬的客户您好Monsters邀请您于2019-09-24 15:50:00至2019-09-24 23:00:00期间，在线登记后拜访协和小区。点击链接登记您的个人信息http://192.168.1.145:8080/visit/form?userId=1&propertyId=5&startTime=1569311400000&endTime=1569337200000");
//	}
//
//	@Autowired
//	private PropertyService propertyService;
//	@Autowired
//	private PropertyDao propertyDao;
//    @Test
//	public void testSave(){
//		Property property = propertyDao.getOne(9);
//		property.setStatus(100);
//		propertyDao.save(property);
//	}
//
//	@Autowired
//	private PayService payService;
//
//	@Test
//	public void payTest() throws Exception {
//		int store = payService.minGoodsnum(-1);
//		System.out.println("库存为：" + store);
//	}
//
//}
