package com.ymkj.property.app_controller;

import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MemberService;
import com.ymkj.property.service.PersonManagerService;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-02 10:27
 */
@Api(tags = "APP我的门禁")
@RestController
@RequestMapping("/app/door")
public class MyDoorController {
    @Autowired
    private MemberService memberService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private PropertyService propertyService;

    /**
     * 门禁列表
     *
     * @param memberId
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "门禁列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase getList(@RequestParam Integer memberId,
                                @RequestParam(required = false) Integer pageSize,
                                @RequestParam(required = false) Integer current) {
        Pagination pagination = new Pagination(pageSize, current, 20);
        //List<Person> person = personManagerService.getByMemberId(memberId);
        //List<Door> list = memberService.findListByMemberId(memberId, pagination);
        //pagination.setTotal((long) list.size());
        Member one = memberService.getOne(memberId);
        List<FaceMachine> faceMachines = faceMachineService.getBySerialNumbers(StringUtil.stringsList(one.getFaceIds(), ","));
        //PageResult<Person> pageResult = new PageResult<Person>(pagination, person);
        return ResponseBase.success(faceMachines);
    }

    /**
     * 门禁列表
     *
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "我的门禁")
    @RequestMapping(value = "/myDoorList", method = RequestMethod.GET)
    public ResponseBase myDoorList(HttpServletRequest request,
                                   @RequestParam(required = false) Integer pageSize,
                                   @RequestParam(required = false) Integer current) {
        Pagination pagination = new Pagination(pageSize, current, 20);
        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        List<FaceMachine> faceMachines = null;
        if (appUser.getRoleId()==7){
             faceMachines = faceMachineService.getPropertyId(appUser.getPropertyId());
        }
        Member one = memberService.getByPhone(appUser.getPhone());
             faceMachines = faceMachineService.getBySerialNumbers(StringUtil.stringsList(one.getFaceIds(), ","));
        //PageResult<Person> pageResult = new PageResult<Person>(pagination, person);
        return ResponseBase.success(faceMachines);
    }


    /**
     * 延期
     *
     * @return
     */
    @ApiOperation(value = "延期")
    @RequestMapping(value = "/delay", method = RequestMethod.PUT)
    public ResponseBase delay(@RequestParam Integer id) {
        //TODO 做延期申请

        return ResponseBase.success();
    }

    /**
     * 查询该物业下的公司或家庭的人脸机
     *
     * @return
     */
    @ApiOperation(value = "查询该物业下的人脸机")
    @RequestMapping(value = "/getThirdProFaceMachine", method = RequestMethod.GET)
    public ResponseBase update(HttpServletRequest request) {
        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Property one = propertyService.getOne(appUser.getPropertyId());
        List<FaceMachine> byThirdProperty = faceMachineService.getPropertyId(one.getParentId());
        return ResponseBase.success(byThirdProperty);
    }

}
