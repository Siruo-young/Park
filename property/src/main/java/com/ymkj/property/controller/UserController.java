package com.ymkj.property.controller;

import com.ymkj.property.entity.login.User;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.TokenService;
import com.ymkj.property.service.UserService;
import com.ymkj.property.utils.MD5Utils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
 * @data 2019-04-09 15:23
 */
@Api(tags="用户管理")
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    TokenService tokenService;

    /**
     * 添加用户
     * @param username
     * @param password
     * @param roleId
     * @return
     */
    @ApiOperation(value = "添加用户")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(@RequestParam String username,
                            @RequestParam String password,
                            @RequestParam Integer propertyId,
                            @RequestParam(required = false) Integer roleId) throws MyException {
        User oldUser = userService.findByPhone(username);
        if (oldUser != null) {
            return new ResponseBase(ResponseCode.CREATED, "此用户名已被注册，请更换用户名后重新注册！");
        }
        User user = new User(username, password, roleId, propertyId, new Date());
        user.setPassword(MD5Utils.getPassword(user));
        user = userService.save(user);
        return ResponseBase.success("user", user);
    }

    /**
     * 修改密码
     * @param oldPassword
     * @param newPassword
     * @return
     */
    @ApiOperation(value = "修改密码")
    @RequestMapping(value = "/updatePassword", method = RequestMethod.POST)
    public ResponseBase updatePassword(HttpServletRequest request, @RequestParam String oldPassword, @RequestParam String newPassword) throws MyException {
        Integer userId = (Integer) request.getAttribute("userId");
        User user = userService.findOneById(userId);
        String rightPassword = user.getPassword();
        user.setPassword(oldPassword);
        String myPassword = MD5Utils.getPassword(user);
        if (StringUtils.isNotBlank(myPassword) && myPassword.equals(rightPassword)) {//登录成功
            user.setPassword(newPassword);
            String password = MD5Utils.getPassword(user);
            user.setPassword(password);
            userService.save(user);
            tokenService.deleteTokenByUserId(userId);
        } else {
            return ResponseBase.expectationFailed("密码不正确！");
        }
        return ResponseBase.success();
    }


}
