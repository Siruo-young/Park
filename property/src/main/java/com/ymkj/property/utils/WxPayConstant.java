package com.ymkj.property.utils;

import org.springframework.stereotype.Component;

@Component
public class WxPayConstant {

    //微信native和jsapi支付的商户号
    public static String mchId_nat_js = "1545265541";

    public static String sub_mch_id = "1553154111";

    //微信native和jsapi支付的秘钥
    public static String secret_nat_js="04005267220f49403fbed8a8c82c4c26";

    //微信native和jsapi支付的appid
    public static String appId_nat_js="wx1bede9bcc06ea055";

    //交易类型
    public static String tradeType = "JSAPI";
    //微信支付完毕后通知url
    public static String notifyUrl = "https://propertyManager.ymqct.com/app/pay/wx_chat_notive_url";

    //微信Jsapi支付
    public static String jsapi_trade_type = "JSAPI";

    //微信Native支付URL
    //public static String WxToNativeUrl="https://pay.weixin.qq.com/wiki/doc/api/wxa/wxa_sl_api.php?chapter=9_1";
    public static String WxToNativeUrl="https://api.mch.weixin.qq.com/pay/unifiedorder";



}
