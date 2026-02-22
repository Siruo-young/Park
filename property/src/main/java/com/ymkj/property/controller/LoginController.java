package com.ymkj.property.controller;

import com.ymkj.property.entity.OfficialAccounts;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.login.Token;
import com.ymkj.property.entity.login.User;
import com.ymkj.property.entity.login.UserInfo;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.OfficialAccountsService;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.service.TokenService;
import com.ymkj.property.service.UserService;
import com.ymkj.property.utils.MD5Utils;
import com.ymkj.property.utils.UUIDUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * @author zhengyue
 * @data 2019-07-26 9:37
 */
@Api(tags = "登录管理")
@RestController
@RequestMapping("/login")
@Slf4j
public class LoginController {

    @Autowired
    UserService userService;
    @Autowired
    TokenService tokenService;
    @Autowired
    PropertyService propertyService;
    @Autowired
    private OfficialAccountsService officialAccountsService;

    /**
     * 登录
     *
     * @param username
     * @param password
     * @return
     */
    @ApiOperation(value = "登录")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestParam String username, @RequestParam String password) throws MyException {
        Property byPhone1 = propertyService.getByPhone(username);
        User user = userService.findByPhone(username);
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
        if (StringUtils.isNotBlank(myPassword) && myPassword.equals(rightPassword)) {//登录成功
            String tokenStr = UUIDUtils.getToken();
            Token token = tokenService.findTokenByUsername(username);
            if (token != null) {
                token.setOldToken(token.getToken());
                token.setToken(tokenStr);
            } else {
                token = new Token();
            }
            token.setUsername(username);
            token.setToken(tokenStr);
            token.setIp(request.getRemoteAddr());
            token.setLastRequestDate(new Date());
            token.setRoleId(user.getRoleId());
            token.setUserId(user.getId());
            token.setPropertyId(user.getPropertyId());
            tokenService.updateOrSave(token);
            Property byPhone = propertyService.getByPhone(username);
            String name = byPhone.getName();
            Integer subTypeRole = byPhone.getSubTypeRole();
            Integer ifperfect = null;
            if (user.getRoleId() == 3) {
                //物业查询完善的信息
                OfficialAccounts byPropertyId = officialAccountsService.getByPropertyId(byPhone.getId());
                if (byPropertyId == null) {
                    ifperfect = 2;
                } else {
                    ifperfect = 1;
                }
            }
            if (user.getRoleId() == 7) {
                return ResponseBase.success(new UserInfo(tokenStr, user.getId(), username, user.getRoleId(), byPhone.getParentId(), name, 3, 1, null));
            }
            return ResponseBase.success(new UserInfo(tokenStr, user.getId(), username, user.getRoleId(), user.getPropertyId(), name, subTypeRole, ifperfect, byPhone1.getParkUrl()));
        } else {
            return new ResponseBase(ResponseCode.BAD_CREDENTIALS, "密码错误！");
        }
    }


}
