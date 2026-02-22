package com.ymkj.property.app_controller;

import com.alibaba.fastjson.JSONObject;
import com.github.wxpay.sdk.WXPayUtil;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.RechargeRecord;
import com.ymkj.property.entity.app.WalletRecord;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.AppUserService;
import com.ymkj.property.service.OrderRecordService;
import com.ymkj.property.service.RechargeRecordService;
import com.ymkj.property.service.WalletRecordService;
import com.ymkj.property.utils.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static com.ymkj.property.utils.WxPayConstant.appId_nat_js;

/**
 * @Author: lemon
 * @Date: 2019/9/25 14:29
 */

@Slf4j
@Api(tags = "用户钱包")
@RestController
@RequestMapping("/app/pay")
public class AppPayController {

    @Autowired
    private RechargeRecordService rechargeRecordService;

    @Autowired
    private WalletRecordService walletRecordService;

    @Autowired
    private AppUserService appUserService;

    @Autowired
    private OrderRecordService orderRecordService;

    /**
     * 微信JSAPI支付
     * (请求接口-->获取code --> 获得openId -->获取prepay_id，重新签名) --> 传给前台（前台调用js） ---> 支付成功微信回调
     *
     * @param amount 支付金额
     * @return 返回错误描述或者prepay_id
     */
    @ApiOperation(value = "微信JSAPI支付", notes = "支付接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "amount", value = "支付金额", required = true, paramType = "query", dataType = "String")})
    @PostMapping("/jsApiPay")
    public ResponseBase jsApiPay(HttpServletRequest request,
                                 @RequestParam(value = "amount") String amount) {
        //amount=0.01
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        log.info("充值金额：" + amount + "分，" + "充值人appId：" + appUser.getId());
        Double free = Double.parseDouble(amount) * 100;
        int total = free.intValue();
        amount = String.valueOf(total);
        //amount=1
        String orderNumber = OrderUtil.getOrderIdByUUId();
        Map<String, String> map = new HashMap<>();
        String nonceStr = NonceStrUtil.generateNonceStr();
        map.put("appid", appId_nat_js);
        map.put("mch_id", WxPayConstant.mchId_nat_js);

        map.put("sub_mch_id", WxPayConstant.sub_mch_id);
        map.put("nonce_str", nonceStr);
        map.put("body", "短信充值");
        map.put("out_trade_no", orderNumber);
        map.put("total_fee", amount);
        map.put("spbill_create_ip", "60.176.172.70");
        map.put("notify_url", WxPayConstant.notifyUrl);
        map.put("trade_type", WxPayConstant.jsapi_trade_type);
        map.put("openid", appUser.getOpenid());
        //生成签名值
        String sign = null;
        try {
            sign = WXPayUtil.generateSignature(map, WxPayConstant.secret_nat_js);
        } catch (Exception e) {
            e.printStackTrace();
        }
        map.put("sign", sign);
        String requestDataXml = null;
        try {
            requestDataXml = WXPayUtil.mapToXml(map);
            log.info("requestDataXml:{}", requestDataXml);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String resultStr = HttpRequestUtil.sendXmlPost(WxPayConstant.WxToNativeUrl, requestDataXml);
        log.info("resultStr:{}", resultStr);
        String return_code = XMLDecodeUtil.XmlGetOne(resultStr, "return_code");
        if (return_code.equals("SUCCESS")) {
            String result_code = XMLDecodeUtil.XmlGetOne(resultStr, "result_code");
            if (result_code.equals("SUCCESS")) {
                String prepay_id = XMLDecodeUtil.XmlGetOne(resultStr, "prepay_id");
                RechargeRecord rechargeRecord = new RechargeRecord();
                rechargeRecord.setUserId(appUser.getId());
                rechargeRecord.setMoney(Integer.parseInt(amount) * 100);
                rechargeRecord.setDateType(2);
                rechargeRecord.setOrderNum(orderNumber);
                rechargeRecord.setStatus(1);
                rechargeRecordService.save(rechargeRecord);
                //插入余额表
                if (walletRecordService.getByUserId(appUser.getId()) == null) {
                    WalletRecord walletRecord = new WalletRecord();
                    walletRecord.setUserId(appUser.getId());
                    walletRecord.setBalance(Integer.valueOf(amount));
                    walletRecord.setOrderNum(orderNumber);
                    walletRecord.setStatus(1);
                    walletRecordService.saveWallet(walletRecord);
                } else {
                    WalletRecord byUserId = walletRecordService.getByUserId(appUser.getId());
                    int money = byUserId.getBalance() + Integer.parseInt(amount);
                    byUserId.setBalance(money);
                    byUserId.setOrderNum(orderNumber);
                    byUserId.setStatus(1);
                    walletRecordService.updateBanlance(appUser.getId(), money);
                }
                //组装参数返回给前台吊起微信js
                Date beijingDate = Calendar.getInstance(Locale.CHINA).getTime();
                String packageStr = "prepay_id=" + prepay_id;
                //组装json回传给前台
                JSONObject json = new JSONObject();
                String dateTimeStamp = String.valueOf(beijingDate.getTime() / 1000);
                json.put("appId", appId_nat_js);
                json.put("timeStamp", dateTimeStamp);
                json.put("nonceStr", nonceStr);
                json.put("package", packageStr);
                json.put("signType", "MD5");
                json.put("orderNumber", orderNumber);
                //重新生成签名，回传给前台
                Map<String, String> mapresult = new HashMap<>();
                mapresult.put("appId", appId_nat_js);
                mapresult.put("timeStamp", dateTimeStamp);
                mapresult.put("nonceStr", nonceStr);
                mapresult.put("package", packageStr);
                mapresult.put("signType", "MD5");
//                    paySign = WXPayUtil.generateSignature(mapresult, WxPayConstant.secret);
                String paySign = MD5Util.frontWxMD5(appId_nat_js, nonceStr, packageStr, dateTimeStamp, WxPayConstant.secret_nat_js);
                json.put("paySign", paySign);
                return ResponseBase.success(json.toJSONString());
            } else {
                return ResponseBase.expectationFailed(XMLDecodeUtil.XmlGetOne(resultStr, "err_code_des"));
            }
        } else {
            return ResponseBase.expectationFailed(XMLDecodeUtil.XmlGetOne(resultStr, "return_msg"));
        }
    }

    @ApiOperation(value = "查询用户钱包")
    @GetMapping("/queryBalance")
    public ResponseBase queryBalance(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //AppUser appUser = appUserService.getById(36);
        WalletRecord userWallet = walletRecordService.getByUserId(appUser.getId());
        double balance = 0.00;
        try {
            balance = userWallet.getBalance();
            return ResponseBase.success(balance);
        } catch (Exception e) {
            log.info("用户钱包为空");
            return ResponseBase.success(balance);
        }
    }


    /**
     * 微信回调的URl
     */
    @RequestMapping(value = "/wx_chat_notive_url", method = {RequestMethod.GET, RequestMethod.POST})
    public synchronized String WxChatNotiveUrl() {
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = servletRequestAttributes.getRequest();
        // 解析结果存储在HashMap
        Map<String, String> map = new HashMap<>();
        InputStream inputStream = null;
        Document document = null;
        try {
            inputStream = request.getInputStream();
            // 读取输入流
            SAXReader reader = new SAXReader();
            document = reader.read(inputStream);
            log.info(document.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 得到xml根元素
        Element root = document.getRootElement();
        // 得到根元素的所有子节点
        List<Element> elementList = root.elements();

        // 遍历所有子节点
        for (Element e : elementList) {
            map.put(e.getName(), e.getText());
        }
        log.info("微信返回订单号：" + map.get("out_trade_no"));
        //支付成功之后的业务处理
        if (map.get("return_code").equals("SUCCESS")) {
            String out_trade_no = map.get("out_trade_no");
            //根据订单编号查询该订单信息
            //RechargeRecord byOrderNum = rechargeRecordService.getByOrderNum(out_trade_no);
            //更新充值结果
            int status = 2;
            if (map.get("result_code").equals("SUCCESS")) {
                status = 2;
            } else {
                status = 3;
            }
            //更新钱包余额
            WalletRecord byOrderNum = walletRecordService.getByOrderNum(out_trade_no);
            byOrderNum.setStatus(status);
            walletRecordService.updateByOrOrderNum(out_trade_no, status);
            rechargeRecordService.updateStatus(out_trade_no, status);

            //如果为水分子那边调用，则异步通知水分子支付结果
            //TODO 添加订单信息，判断是否是水分子的，如果是的话，就推送
//            OrderRecord byOrderNum1 = orderRecordService.getByOrderNum(out_trade_no);
//            if (byOrderNum1!=null){
//                byOrderNum1.
//
//            }
        }
        try {
            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String return_msg = "<xml>\n" +
                "  <return_code><![CDATA[SUCCESS]]></return_code>\n" +
                "  <return_msg><![CDATA[OK]]></return_msg>\n" +
                "</xml>";
        return return_msg;
    }

}
