package com.ymkj.property.app_controller;

import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.PropertyPark;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.login.User;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.AESUtil;
import com.ymkj.property.utils.MD5Utils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-16 9:56
 */
@Slf4j
@Api(tags = "APP个人信息管理")
@RestController
@RequestMapping("/app/user")
public class AppUserController {
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private PropertyParkService propertyParkService;
    public String key = "AD42F6697B035B7580E4FEF93BE20BAD";

    /**
     * 获取个人信息
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "获取个人信息")
    @RequestMapping(method = RequestMethod.GET)
    public ResponseBase get(HttpServletRequest request) {
        Map<String, Object> map = new HashMap<>();
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        AppUser appUser1 = appUser;
        Integer firstRequert = null;
        //获取当前登录人员的member信息
        Member byAppUserId = memberService.getByAppUserId(appUser.getId());
        map.put("member", byAppUserId);
        Person person = personManagerService.getByPhone(appUser.getPhone());
        map.put("person", person);
        try {
            firstRequert = (Integer) session.getAttribute("firstRequert");
        } catch (Exception e) {
            log.info("获取是否第一次请求");
        }
        if (firstRequert == null) {
            AppUser oldAppUser = appUser;
            //查询该用户是否在该物业下是否有注册信息
            List<Integer> byParentId = propertyService.getByParentId(oldAppUser.getPropertyId());
            if (byParentId.size() != 0) {
                AppUser newappUser = appUserService.getByPropertyId(byParentId, oldAppUser.getOpenid());
                if (newappUser != null && newappUser.getPhone() != null && newappUser.getRoleId() != 6 && newappUser.getRoleId() != 7) {
                    //如果已经绑定过，则覆盖session
                    appUser = newappUser;
                    session.setAttribute("appUser", appUser);
                    session.setAttribute("firstRequert", 1);
                    appUser.setIfFirstLogin(1);
                    //获取当前登录人员的物业或公司信息
                    Property one = propertyService.getOne(appUser.getPropertyId());
                    map.put("property", one);
                    log.info("app/user接口：" + appUser.toString());
                    try {
                        if (appUser1.getIfCode() == 0 || appUser1.getIfCode().equals(0)) {
                            //解密昵称字段
                            String nickName = null;
                            try {
                                nickName = AESUtil.aesPKCS7PaddingDecrypt(appUser.getNickname(), key);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            appUser.setNickname(nickName);
                        }
                    } catch (Exception e) {
                        log.info("编码出错，appuserId=" + appUser.getId());
                    }

                    map.put("appUser", appUser);
                    return ResponseBase.success(map);
                }
            }
        }
        if (appUser.getCreateAt().getTime() == appUser.getUpdateAt().getTime()) {
            appUser.setIfFirstLogin(0);
        } else {
            appUser.setIfFirstLogin(1);
        }
        //appUser.setRoleId(role);
        if (appUser == null) {
            return new ResponseBase(ResponseCode.UNAUTHORIZED);
        } else {
            Property one = propertyService.getOne(appUser.getPropertyId());
            map.put("property", one);
            map.put("appUser", appUser);

            return ResponseBase.success(map);
        }
    }

    @ApiOperation(value = "查询当前登录用户所在物业的车场信息")
    @GetMapping("/getPropertyParks")
    public ResponseBase getPropertyParks(HttpServletRequest request,
                                         @RequestParam Integer roleId) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //物业id
        Integer propertyId = null;
        if (roleId == 4 || roleId == 5) {
            propertyId = propertyService.getOne(appUser.getPropertyId()).getParentId();
        } else if (roleId == 6){
            Property one1 = propertyService.getOne(appUser.getPropertyId());
            propertyId = one1.getId();
        }else {
            propertyId = appUser.getPropertyId();
        }
        List<PropertyPark> byPropertyId = propertyParkService.getByPropertyId(propertyId);
        return ResponseBase.success(byPropertyId);
    }

    /**
     * 访客入口
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "获取来访人的信息")
    @GetMapping("/getVisitUser")
    public ResponseBase getVisitUser(HttpServletRequest request) {
        Map<String, Object> map = new HashMap<>();
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Property property = propertyService.getOne(appUser.getPropertyId());
        map.put("appUser", appUser);
        map.put("property", property);
        return ResponseBase.success(map);
    }


    @ApiOperation(value = "验证账号密码")
    @RequestMapping(value = "/appLogin", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestParam String username,
                            @RequestParam String password,
                            @RequestParam Integer role) throws MyException {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        AppUser newAppuser = appUser;
        //删除旧物业
        AppUser byOpenidAndPropertyId = appUserService.getByOpenidAndPropertyId(appUser.getOpenid(), appUser.getPropertyId());
        appUserService.delete(byOpenidAndPropertyId);

        User user = userService.findByPhone(username);
        Property byPhone = propertyService.getByPhone(username);
        if (user == null) {
            return new ResponseBase(ResponseCode.BAD_CREDENTIALS, "用户名错误！");
        }
        log.info(user.getPhone() + ":" + user.getPassword());
        String rightPassword = user.getPassword();
        user.setPassword(password);
        String myPassword = MD5Utils.getPassword(user);
        user.setPassword(rightPassword);
        log.info("myPassword:" + myPassword);
        log.info("rightPassword:" + rightPassword);
        if (StringUtils.isNotBlank(myPassword) && myPassword.equals(rightPassword)) {
            //登录成功
            //更新appuser表角色
            newAppuser.setRoleId(role);
            newAppuser.setPropertyId(byPhone.getId());
            newAppuser.setPhone(username);
            if (role == 4) {
                newAppuser.setIfBusiness(1);
            } else {
                newAppuser.setIfCommunity(1);
            }
            newAppuser.setCheckStatus(1);
            newAppuser.setUpdateAt(new Date());
            appUserService.save(newAppuser);
            //覆盖之前session
            session.setAttribute("appUser", newAppuser);
            log.info("新的物业:" + session.getAttribute("appUser").toString());
            return ResponseBase.success(newAppuser);
        } else {
            return ResponseBase.expectationFailed("用户名或密码错误");
        }
    }

    /**
     * 获取物业联系方式
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "获取物业联系方式")
    @RequestMapping(value = "propertyPhone", method = RequestMethod.GET)
    public ResponseBase getPropertyPhone(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        if (appUser == null) {
            return new ResponseBase(ResponseCode.UNAUTHORIZED);
        } else {
            Property property = propertyService.getOne(appUser.getPropertyId());
            return ResponseBase.success(property);
        }
    }

    /**
     * 获取物业联系方式
     *
     * @return
     */
    @ApiOperation(value = "通过userId查询用户昵称")
    @RequestMapping(value = "/getByUserId", method = RequestMethod.GET)
    public ResponseBase getByUserId(Integer userId) {
        AppUser appUser = appUserService.getById(userId);
        return ResponseBase.success(appUser);
    }

    /**
     * 清除session
     */
    @ApiOperation(value = "清空用户session")
    @GetMapping(value = "/clearSession")
    public ResponseBase clearSession(HttpServletRequest request) {
        request.getSession().invalidate();
        return ResponseBase.success();
    }

    /**
     * 删除人员信息
     */
    @ApiOperation(value = "删除人员信息")
    @GetMapping(value = "/clearMember")
    public ResponseBase clearMember(@RequestParam String phone) {
        try {
            //删除appUser信息
            AppUser byPhone = appUserService.getByPhone(phone);
            if (byPhone != null) {
                List<AppUser> byOpenid = appUserService.getByOpenid(byPhone.getOpenid());
                if (byOpenid != null) {
                    for (AppUser appUser : byOpenid) {
                        appUserService.delete(appUser);
                    }
                }
            }
            Member byPhone1 = memberService.getByPhone(phone);
            if (byPhone1 != null) {
                memberService.deleteById(byPhone1.getId());
            }

            List<Member> byUserId = memberService.getByUserId(byPhone.getId());
            if (byUserId != null) {
                for (Member member : byUserId) {
                    memberService.deleteById(member.getId());
                }
            }
        } catch (Exception e) {
            return ResponseBase.success();
        }


        return ResponseBase.success();
    }

    /**
     * 展示页点击我知道了
     */
    @ApiOperation(value = "展示页点击我知道了")
    @RequestMapping(value = "/updateShow")
    public ResponseBase updateShow(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Integer roleId = appUser.getRoleId();
        appUser.setIfShow(0);
        if (roleId == 4 || roleId == 5) {
            //修改两条数据
            //原物业信息
            Property one = propertyService.getOne(appUser.getPropertyId());
            //父物业信息
            Property one1 = propertyService.getOne(one.getParentId());
            AppUser byOpenidAndPropertyId = appUserService.getByOpenidAndPropertyId(appUser.getOpenid(), one1.getId());
            byOpenidAndPropertyId.setIfShow(0);
            appUserService.save(byOpenidAndPropertyId);
        }
        appUserService.save(appUser);
        return ResponseBase.success();
    }


}
