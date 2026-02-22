package com.ymkj.property.controller;

import com.ymkj.property.entity.*;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.login.User;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-07 15:27
 */
@Slf4j
@Api(tags = "物业管理")
@RestController
@RequestMapping("/property")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;
    @Autowired
    private ThirdManagerService thirdManagerService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private UserService userService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private SendModeMesUtil sendModeMesUtil;
    @Autowired
    private OfficialAccountsService officialAccountsService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private OffaceStatistics offaceStatistics;
    @Autowired
    private PropertyParkService propertyParkService;


    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 新增物业
     *
     * @param property
     * @return
     */
    @ApiOperation(value = "新增物业或平台")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody Property property) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        String phone = property.getPhone();
        Property oldProperty = propertyService.findOneByPhoto(phone);
        if (oldProperty != null) {
            return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
        }
        User oldUser = userService.findByPhone(phone);
        if (oldUser != null) {
            return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
        }
        property.setStatus(1);
        Property save = propertyService.save(property);
        User user = new User(phone, DEFAULT_PASSWORD, 1, save.getId(), new Date());
        user.setPassword(MD5Utils.getPassword(user));
        userService.save(user);
        return ResponseBase.success();
    }

    @ApiOperation(value = "绑定车场信息")
    @RequestMapping(value = "/bindParking", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request,
                            @RequestBody PropertyPark propertyPaark) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");

//        JSONArray arrayList = JSONArray.parseArray(groupListStr);
//        //转换为目标对象list
//        List<PropertyPark> groupList = JSONObject.parseArray(arrayList.toJSONString(), PropertyPark.class);
//        for (PropertyPark propertyPark : groupList) {
//            propertyParkService.save(propertyPark);
//        }

        propertyPaark.setPropertyId(propertyId);
        propertyParkService.save(propertyPaark);

        return ResponseBase.success();
    }

    @ApiOperation(value = "查询车场信息")
    @RequestMapping(value = "/queryParks", method = RequestMethod.GET)
    public ResponseBase save(HttpServletRequest request) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        List<PropertyPark> byPropertyId = propertyParkService.getByPropertyId(propertyId);
        return ResponseBase.success(byPropertyId);
    }

    @ApiOperation(value = "删除车场信息")
    @RequestMapping(value = "/deleteParks", method = RequestMethod.DELETE)
    public ResponseBase deleteParks(@RequestParam Integer id) {
        propertyParkService.delete(id);
        return ResponseBase.success();
    }


    @ApiOperation(value = "查询房东或公司提交的申请")
    @RequestMapping(value = "/queryApply", method = RequestMethod.GET)
    public ResponseBase add(HttpServletRequest request,
                            @RequestParam Integer applyRoleId,
                            @RequestParam(required = false) Integer pageSize,
                            @RequestParam(required = false) Integer current,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String legalPerson,
                            @RequestParam(required = false) Integer status) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        //建立分页处理类
        Pagination pagination = new Pagination(pageSize, current, 20);
        Page<ThirdManager> list = thirdManagerService.getByPropertyIdOrderByIdDesc(name, legalPerson, status, propertyId, applyRoleId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<ThirdManager> pageResult = new PageResult<ThirdManager>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }


    @ApiOperation(value = "审核房东或公司提交的申请")
    @RequestMapping(value = "/checkApply", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request,
                            @RequestParam Integer id,
                            @RequestParam(required = false) String reason,
                            @RequestParam Integer result,
                            @RequestParam(required = false) String serialNumbers) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Integer userId = (Integer) request.getAttribute("userId");
        Property oldProperty = propertyService.getOne(propertyId);
        ThirdManager byId = thirdManagerService.getById(id);
        AppUser appUser1 = appUserService.getById(byId.getUserId());
        //拒绝
        if (result == 1) {
            byId.setStatus(2);
            byId.setReason(reason);
            thirdManagerService.save(byId);
            if (byId.getApplyRole() == 4) {
                appUser1.setCheckStatus(2);
                appUser1.setIfBusiness(0);
            } else {
                appUser1.setIfCommunity(0);
            }
            appUserService.save(appUser1);
            //异步发送审核失败通知
            //sendModeMesUtil.sendMsg(propertyId,byId.getId(),appUser1.getOpenid(),"b7eCEa0PEm1QHm1wAM2xeRbuq3okts0u8moEyW-aVVo",1,1,null);
            sendModeMesUtil.CheckStatus(propertyId, appUser1.getOpenid(), "向物业提交的申请", "审核失败", reason, oldProperty.getName());
            return ResponseBase.success();
        } else {
            byId.setStatus(1);
            thirdManagerService.save(byId);
        }
        User oldUser1 = userService.findByPhone(byId.getPhone());
        Property property1 = propertyService.findOneByPhoto(byId.getPhone());
        if (oldUser1 != null || property1 != null) {
            return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
        }
        //通过,插入用户表和物业表
        Property property = new Property();
        property.setName(byId.getName());
        property.setArea(byId.getArea());
        property.setAddress(byId.getAddress());
        property.setPhone(byId.getPhone());
        property.setHeadPhoto(byId.getHeadPhoto());
        property.setStatus(1);
        property.setTotalArea(byId.getTotalArea());
        property.setRoleId(byId.getApplyRole());
        property.setParentId(oldProperty.getId());
        property.setCompanyName(byId.getName());
        property.setLegalPerson(byId.getLegalPerson());
        property.setDataPhoto(byId.getDataPhoto());
        property.setAppUserId(byId.getUserId());
        property.setSerialNumbers(serialNumbers);
        property.setBranchList(byId.getBranchList());
        property.setThirdManagerId(id);
        property.setLegalPerIdCard(byId.getLegalPerIdCard());
        property.setCheckWork(2);
        property.setBuilding(byId.getBuilding());
        property.setFloor(byId.getFloor());
        Property save = propertyService.save(property);
        User user = new User(save.getPhone(), DEFAULT_PASSWORD, byId.getApplyRole(), save.getId(), new Date());
        user.setParentId(userId);
        user.setPassword(MD5Utils.getPassword(user));
        userService.save(user);

        //审核通过更新appuser表
        appUser1.setPropertyId(save.getId());
        if (byId.getApplyRole() == 4) {
            appUser1.setCheckStatus(1);
            appUser1.setIfBusiness(1);
        } else {
            appUser1.setIfCommunity(1);
        }
        if (byId.getApplyRole() == 5) {
            appUser1.setCheckStatus(1);
        }
        appUserService.save(appUser1);
//        //下发房东或法人头像人脸
//        try {
//            propertyService.saveFaceAndProperty(property);
//        } catch (MyException e) {
//            return ResponseBase.expectationFailed(e.getMessage());
//        }
        //绑定通行区域
        String[] serialNumberList = serialNumbers.split(",");
        for (String s : serialNumberList) {
            FaceMachine machine = faceMachineService.getFaceMachineBySerialNumber(s);
            String thirdProperty = machine.getThirdProperty();
            thirdProperty = thirdProperty + "," + save.getId();
            machine.setThirdProperty(thirdProperty);
            faceMachineService.addOrUpdate(machine);
        }
        //异步发送审核成功推送消息
        //sendModeMesUtil.sendMsg(propertyId,byId.getId(),appUser1.getOpenid(),"b7eCEa0PEm1QHm1wAM2xeRbuq3okts0u8moEyW-aVVo",0,1,null);
        sendModeMesUtil.CheckStatus(propertyId, appUser1.getOpenid(), "向物业提交的申请", "审核成功", null, oldProperty.getName());
        return ResponseBase.success();
    }

    @ApiOperation(value = "审核员工列表")
    @RequestMapping(value = "/checkList", method = RequestMethod.GET)
    public ResponseBase checkList(HttpServletRequest request,
                                  @RequestParam(required = false) Integer pageSize,
                                  @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        //建立分页处理类
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<PersonApply> applyList = personApplyService.getApplyList(propertyId, 7, pagination);
        pagination.setTotal((long) applyList.size());
        PageResult<PersonApply> pageResult = new PageResult<PersonApply>(pagination, applyList);
        return ResponseBase.success(pageResult);

    }


    @ApiOperation(value = "审核员工的申请")
    @RequestMapping(value = "/staffCheck", method = RequestMethod.POST)
    public ResponseBase check(HttpServletRequest request,
                              @RequestParam Integer applyId,
                              @RequestParam Integer result,
                              @RequestParam(required = false) String reason,
                              @RequestParam(required = false) String beginTime,
                              @RequestParam(required = false) String endTime,
                              @RequestParam(required = false) String faceIds) throws MyException {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        PersonApply oneById = personApplyService.getOneById(applyId);
        AppUser byId = appUserService.getById(oneById.getAppUserId());
        //拒绝
        if (result == 1) {
            oneById.setStatus(2);
            oneById.setCheckStatus(2);
            oneById.setReason(reason);
            personApplyService.addOrUpdate(oneById);
            //更新appuser表
            byId.setIfMember(1);
            byId.setCheckStatus(2);
            appUserService.save(byId);
            return ResponseBase.success();
        }
        //申请通过
        //员工申请,插入person表
        oneById.setCheckStatus(1);
        oneById.setStatus(1);
        personApplyService.addOrUpdate(oneById);
        Person person = new Person();
        person.setPhoto(oneById.getPhoto());
        person.setName(oneById.getName());
        person.setSex(oneById.getSex());
        person.setAppUserId(oneById.getAppUserId());
        person.setCardId(oneById.getCardId());
        person.setPhone(oneById.getPhone());
        person.setRole(2);
        //查询该物业下所有的人脸机列表
        List<FaceMachine> propertyId1 = faceMachineService.getPropertyId(propertyId);
        //拼接该员工可通过的所有人脸机id
        StringBuffer stringBuffer = new StringBuffer();
        for (FaceMachine faceMachine : propertyId1) {
            stringBuffer.append(faceMachine.getId());
            stringBuffer.append(",");
        }
        stringBuffer.substring(0, stringBuffer.length() - 1);
        person.setFaceIds(stringBuffer.toString());

        //拼接该员工可通过的所有人脸机名字
        StringBuffer stringBuffer2 = new StringBuffer();
        for (FaceMachine faceMachine : propertyId1) {
            stringBuffer2.append(faceMachine.getName());
            stringBuffer2.append(",");
        }
        stringBuffer2.substring(0, stringBuffer2.length() - 1);
        person.setFaceMachineNames(stringBuffer2.toString());
        //拼接该员工可通过的所有人脸机位置
        StringBuffer stringBuffer3 = new StringBuffer();
        for (FaceMachine faceMachine : propertyId1) {
            stringBuffer3.append(faceMachine.getPosition());
            stringBuffer3.append(",");
        }
        stringBuffer3.substring(0, stringBuffer3.length() - 1);
        person.setFacePositions(stringBuffer3.toString());
        person.setPropertyId(propertyId);
        person.setBeginTime(DateUtils.stringToDate(beginTime));
        person.setEndTime(DateUtils.stringToDate(endTime));
        String allFaceIds = person.getFaceIds();
        List<Integer> list = StringUtil.stringsToList(person.getFaceIds(), ",");
        //下发成功的人脸机
        Map<String, String> successMap = new HashMap<>();
        //下发失败的人脸机
        Map<String, String> errorMap = new HashMap<>();
        for (Integer integer : list) {
            person.setFaceIds(integer.toString());
            try {
                personManagerService.add(person);
                successMap.put(person.getFaceIds(), "下发成功");
            } catch (MyException e) {
                errorMap.put(person.getFaceIds(), e.getMessage());
            }
        }
        log.info("物业id：" + propertyId + "下发成功的人脸机列表：" + successMap.keySet() + "," + "下发失败的人脸机列表：" + errorMap.keySet());
        StringBuffer stringBuffer6 = new StringBuffer();
        for (String s : successMap.keySet()) {
            stringBuffer6.append(s);
            stringBuffer6.append(";");
        }
        String newFaceIds = stringBuffer6.substring(0, stringBuffer6.length() - 1).toString();
        if (successMap.size() > 0) {
            person.setFaceIds(newFaceIds);
            personManagerService.save(person);
        } else {
            return ResponseBase.expectationFailed("对不起，当下没有可用人脸机，请检查人脸机网络！");
        }
//        memberService.saveOne(member);
        byId.setIfMember(0);
        byId.setCheckStatus(1);
        appUserService.save(byId);
        ResponseBase responseBase = new ResponseBase();
        responseBase.setCode(201);
        responseBase.setMessage(successMap.size() + "个人脸机下发成功," + errorMap.size() + "个人脸机下发失败!!");
        if (successMap.size() > 0) {
            //物业员工登录配置，插入user表和property表

            Property oldProperty = propertyService.findOneByPhoto(oneById.getCardId());
            if (oldProperty != null) {
                return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
            }
            User oldUser = userService.findByPhone(oneById.getCardId());
            if (oldUser != null) {
                return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
            }
            Property one = propertyService.getOne(propertyId);
            Property property = new Property();
            property.setName(one.getName());
            property.setAppUserId(oneById.getAppUserId());
            property.setSerialNumbers(one.getSerialNumbers());
            property.setPhone(person.getPhone());
            property.setStatus(1);
            property.setRoleId(7);
            property.setSubTypeRole(one.getSubTypeRole());
            property.setParentId(propertyId);
            Property save = propertyService.save(property);
            User user = new User(person.getPhone(), DEFAULT_PASSWORD, 7, save.getId(), new Date());
            user.setPassword(MD5Utils.getPassword(user));
            User save1 = userService.save(user);
            save.setUserId(save1.getId());
            responseBase.setCode(200);
            return responseBase;
        }
        return responseBase;
    }


    /**
     * 启用/停用 物业
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "启用/停用 物业或平台")
    @RequestMapping(value = "/operation", method = RequestMethod.PUT)
    public ResponseBase operation(@RequestParam Integer id, @RequestParam Integer status) {
        Property property = propertyService.getOne(id);
        property.setStatus(status);
        propertyService.save(property);
        return ResponseBase.success();
    }

    /**
     * 修改物业信息
     *
     * @param id
     * @param name
     * @param address
     * @param phone
     * @return
     */
    @ApiOperation(value = "修改人物业或平台信息")
    @RequestMapping(value = "/modify/{id}", method = RequestMethod.PUT)
    public ResponseBase update(@PathVariable(value = "id") Integer id,
                               @RequestParam String name,
                               @RequestParam String area,
                               @RequestParam String address,
                               @RequestParam String phone,
                               @RequestParam Integer status) {
        Property property = propertyService.getOne(id);
        property.setName(name);
        property.setArea(area);
        property.setAddress(address);
        property.setPhone(phone);
        property.setStatus(status);
        propertyService.save(property);
        return ResponseBase.success();
    }

    /**
     * 获取单个物业信息
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "获取单个物业信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase get(@PathVariable(value = "id") Integer id) {
        Property property = propertyService.getOne(id);
        return ResponseBase.success(property);
    }

    @ApiOperation(value = "删除公司或家庭")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    public ResponseBase delete(HttpServletRequest request,
                               @PathVariable(value = "id") Integer id) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Property property = propertyService.getOne(id);
        User oneById = userService.findOneById(property.getUserId());
        //property.setDeleted(-1);
        propertyService.delete(property);
        userService.delete(oneById);
        //获取该公司或家庭的人脸机列表
        List<FaceMachine> thirdProperty = faceMachineService.getByPropertyIdAndThirdProperty(propertyId, id);
        for (FaceMachine faceMachine : thirdProperty) {
            //删除该公司或家庭的人脸机
            String ids = faceMachine.getThirdProperty();
            String[] split = ids.split(",");
            StringBuilder stringBuilder = new StringBuilder();

            for (String s : split) {
                if (s.equals(property.getId().toString())) {
                    continue;
                }
                stringBuilder.append(s);
                stringBuilder.append(",");
            }
            String idss = stringBuilder.substring(0, stringBuilder.length() - 1).toString();

            faceMachine.setThirdProperty(idss);
            faceMachineService.addOrUpdate(faceMachine);
        }
        return ResponseBase.success(property);
    }

    /**
     * 获取公司或家庭管理列表
     */
    @ApiOperation(value = "获取公司或家庭管理列表")
    @RequestMapping(value = "/getTypeList", method = RequestMethod.GET)
    public ResponseBase getTypeList(HttpServletRequest request,
                                    @RequestParam Integer roleId,
                                    @RequestParam(required = false) Integer pageSize,
                                    @RequestParam(required = false) Integer current,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(required = false) String legalPerson) {
        Integer parentId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current);

        Page<Property> allProperty = propertyService.findAllProperty(name, legalPerson, parentId, roleId, pagination);
        pagination.setTotal(allProperty.getTotalElements());
        PageResult<Property> pageResult = new PageResult<Property>(pagination, allProperty.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 完善物业信息
     */
    @ApiOperation(value = "完善物业信息")
    @RequestMapping(value = "/perfect", method = RequestMethod.POST)
    public ResponseBase perfect(HttpServletRequest request, @RequestBody OfficialAccounts officialAccounts) {
        Integer parentId = (Integer) request.getAttribute("propertyId");
        officialAccounts.setPropertyId(parentId);
        officialAccountsService.save(officialAccounts);
        return ResponseBase.success();
    }

    /**
     * 根据条件获取房东或公司成员列表
     *
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取房东或公司成员列表")
    @RequestMapping(value = "/memList", method = RequestMethod.GET)
    public ResponseBase list(@RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam Integer propertyId,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) String job,
                             @RequestParam(required = false) Integer sex,
                             @RequestParam(required = false) String phone) {
        Property one = propertyService.getOne(propertyId);
        if (one.getRoleId() == 4) {
            AppUser appUser = appUserService.getByPropertyId(propertyId);
            if (appUser == null) {
                return ResponseBase.expectationFailed("暂无员工");
            }
        }
        Pagination pagination = new Pagination(pageSize, current);
        Page<Member> list = memberService.findList(propertyId, phone, name, job, sex, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Member> pageResult = new PageResult<Member>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    @ApiOperation(value = "绑定车场id")
    @RequestMapping(value = "/boundParkId", method = RequestMethod.GET)
    public ResponseBase boundParkId(HttpServletRequest request,
                                    @RequestParam String parkId) {
        Integer parentId = (Integer) request.getAttribute("propertyId");
        Property one = propertyService.getOne(parentId);
        one.setParkUrl(parkId);
        propertyService.save(one);
        return ResponseBase.success();
    }

    @RequestMapping(value = "/test", method = RequestMethod.GET)
    public ResponseBase test() {
        offaceStatistics.statistics();
        return ResponseBase.success();
    }

}
