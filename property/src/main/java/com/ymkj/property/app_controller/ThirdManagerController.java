package com.ymkj.property.app_controller;

import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.ThirdManager;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.AppUserService;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.service.ThirdManagerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/10/14 9:27
 */
@Api(tags = "第三方管理")
@RestController
@RequestMapping("/app/thirdManager")
public class ThirdManagerController {

    @Autowired
    private ThirdManagerService thirdManagerService;
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private AppUserService appUserService;

    @ApiOperation(value = "房东/公司提交申请")
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    public ResponseBase addPlate(HttpServletRequest request,
                                 @RequestBody ThirdManager thirdManager) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //设置为待审核
        thirdManager.setStatus(0);
        thirdManager.setUserId(appUser.getId());
        thirdManagerService.save(thirdManager);
        if (thirdManager.getApplyRole() == null || thirdManager.getPropertyId() == null) {
            return ResponseBase.expectationFailed("缺少必填项");
        }
        //更新appUser表
        appUser.setPhone(thirdManager.getPhone());
        appUser.setRoleId(thirdManager.getApplyRole());
        appUser.setCheckStatus(0);
        appUser.setIfBusiness(0);
        appUser.setIfCommunity(0);
        appUser.setBuilding(thirdManager.getBuilding());
        appUser.setFloor(thirdManager.getFloor());
        appUserService.save(appUser);
        return ResponseBase.success();
    }

    @ApiOperation(value = "获取物业详细信息")
    @RequestMapping(value = "/getPropertyDetail", method = RequestMethod.GET)
    public ResponseBase getPropertyDetail(@RequestParam Integer propertyId) {
        Property property = propertyService.getOne(propertyId);
        return ResponseBase.success(property);
    }

    @ApiOperation(value = "获取该物业集团下的物业列表")
    @RequestMapping(value = "/getAllProperty", method = RequestMethod.GET)
    public ResponseBase getAllProperty(@RequestParam Integer propertyId,
                                       @RequestParam Integer roleId) {
        List<Property> property = propertyService.getByParentIdAndRoleId(propertyId, roleId);
        return ResponseBase.success(property);
    }

    /**
     * 获取公司或家庭管理列表
     */
    @ApiOperation(value = "查询所有第三方下所有角色列表相关")
    @RequestMapping(value = "/getTotalPropertyList", method = RequestMethod.GET)
    public ResponseBase getTotalPropertyList(@RequestParam(required = false) Integer pageSize,
                                             @RequestParam(required = false) Integer current,
                                             @RequestParam(required = false) String name,
                                             @RequestParam(required = false) String legalPerson,
                                             @RequestParam Integer propertyId,
                                             @RequestParam(required = false) Integer roleId,
                                             @RequestParam(required = false) String phone) {

        Pagination pagination = new Pagination(pageSize, current);
        Integer role = null;
        if (roleId != null) {
            role = roleId;
        } else {
            role = 3;
        }
        Page<Property> allProperty = propertyService.findAllProperty(name, legalPerson, propertyId, role, pagination);
        pagination.setTotal(allProperty.getTotalElements());
        PageResult<Property> pageResult = new PageResult<Property>(pagination, allProperty.getContent());
        return ResponseBase.success(pageResult);
    }


    /**
     * 展示所有的第三方用户信息
     *
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "展示第三方用户信息")
    @RequestMapping(value = "/getProperty", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam(required = false) String phone) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");

        Pagination pagination = new Pagination(pageSize, current);
        Page<Property> list = propertyService.findList(name, null, null, null, appUser.getPropertyId(), phone, null, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Property> pageResult = new PageResult<Property>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

}
