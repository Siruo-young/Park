package com.ymkj.property;

import com.ymkj.property.dao.RecordDao;
import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.service.AppUserService;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MemberService;
import com.ymkj.property.service.RecordService;
import com.ymkj.property.utils.MessageSendUtil;
import com.ymkj.property.utils.StringUtil;
import com.ymkj.property.utils.faceUtil.HttpTool;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.junit4.SpringRunner;
import weixin.popular.api.SnsAPI;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-15 16:31
 */
@RunWith(SpringRunner.class)
@SpringBootTest
public class WeiXinTest {

    @Autowired
    private MessageSendUtil messageSendUtil;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private RecordService recordService;

    @Test
    public void test1(){
        AppUser appUser = AppUser.builder().
                propertyId(146).
                openid("o33lEwKetoE33okLm0rzhza4-2rI").
                nickname("不忘💞 初心").
                province("多伦多").
                country("加拿大").
                build();
        appUserService.save(appUser);


    }

    @Autowired
    private RecordDao recordDao;

    @Test
    public void saa(){
        List<Record> aa = recordDao.getByName(0, "李都");
        System.out.println(aa.size());
    }

    @Test
    public void testRecordPropertyIds(){
        List<Integer> allPropertyId = recordService.getAllPropertyId();
        System.out.println("所有的物业总数："+allPropertyId.size());
    }

    @Test
    public void getCodeUrl() {
        String appId = "wx1bede9bcc06ea055";
        String url = "http://www.baidu.com";
        String s = SnsAPI.connectOauth2Authorize(appId, url,
                true, StringUtil.getRandomStringByLength(8));
        System.out.println(s);
    }

    @Test
    public void aa(){
        boolean b = messageSendUtil.sendMessageToPhone("18838516755", "尊敬的ym管理员先生您好，班班请您于2019-11-25 16:34:00至2019-11-26 16:35:00期间访问，请在线登记，登记地址：http://jgvpn.cn/iLVrUL");

    }

    @Test
    public void testStringArray() {
        String[] array = {"1","2","3","4"};
        System.out.println(array.toString());
    }

   @Autowired
   private MemberService memberService;






}
