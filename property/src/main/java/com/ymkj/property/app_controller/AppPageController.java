package com.ymkj.property.app_controller;

import com.ymkj.property.entity.app.AppUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * @author zhengyue
 * @data 2019-08-16 13:50
 */
@Slf4j
@Controller
@RequestMapping("/app/page")
public class AppPageController {

    //跳转到本地
    @Value("${custom.psges.home}")
    private String homeUrl;

    //访客入口
    private String visiteoHomeUrl = "https://property.ymqct.com/single/pre_page";


    @RequestMapping(value = "/home", method = RequestMethod.GET)
    public String get(HttpServletRequest request) {

        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        String ifVisitor1 = (String) session.getAttribute("IfVisitor");
        log.info("IfVisitor:" + ifVisitor1);

        if (ifVisitor1 == null || ifVisitor1.length() <= 0) {
            return "redirect:" + homeUrl + "?propertyId=" + appUser.getPropertyId() + "&openid=" + appUser.getOpenid();
        }
        try {
            if (ifVisitor1.equals("1") || Integer.valueOf(ifVisitor1) == 1) {
                return "redirect:" + visiteoHomeUrl + "?propertyId=" + appUser.getPropertyId() + "&openid=" + appUser.getOpenid();
            }else if (ifVisitor1.equals("3") || Integer.valueOf(ifVisitor1) == 3){
                return "redirect:" + visiteoHomeUrl + "?propertyId=" + appUser.getPropertyId() +"&interviewed=1"+ "&openid=" + appUser.getOpenid();
            }else {
                return "redirect:" + homeUrl + "?propertyId=" + appUser.getPropertyId() + "&openid=" + appUser.getOpenid();
            }
        } catch (Exception e) {
            return "redirect:" + homeUrl + "?propertyId=" + appUser.getPropertyId() + "&openid=" + appUser.getOpenid();
        }

    }

    @RequestMapping(value = "/visiteHome", method = RequestMethod.GET)
    public String visiteoHome(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        return "redirect:" + visiteoHomeUrl + "?propertyId=" + appUser.getPropertyId() + "&openid=" + appUser.getOpenid();
    }

}
