package com.ymkj.property.utils;

import weixin.popular.bean.paymch.MchPayNotify;

import java.io.Serializable;

/**
 * Created by dor on 17-2-22.
 */
public class WxpayBackDto implements Serializable {
    private boolean result;

    private String returnMsg;

    private MchPayNotify notifyParam;

    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }

    public String getReturnMsg() {
        return returnMsg;
    }

    public void setReturnMsg(String returnMsg) {
        this.returnMsg = returnMsg;
    }

    public MchPayNotify getNotifyParam() {
        return notifyParam;
    }

    public void setNotifyParam(MchPayNotify notifyParam) {
        this.notifyParam = notifyParam;
    }

    @Override
    public String toString() {
        return "WxpayBackDto{" +
                "result=" + result +
                ", returnMsg=" + returnMsg +
                '}';
    }
}
