package com.ymkj.property.app_controller;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.Elevator;
import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.ThirdManager;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.app.Relation;
import com.ymkj.property.entity.app.response.MemberResponse;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceConnection;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-07-31 9:16
 */
@Slf4j
@Api(tags = "APP成员管理")
@RestController
@RequestMapping("/app/member")
public class MemberController {

    @Autowired
    private MemberService memberService;
    @Autowired
    private RelationService relationService;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private SendModeMesUtil sendModeMesUtil;
    @Autowired
    private ThirdManagerService thirdManagerService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private MessageSendUtil messageSendUtil;
    @Autowired
    private ElevatorService elevatorService;
    @Autowired
    private FaceConnection faceConnection;
    @Autowired
    private FaceManager faceManager;
    @Autowired
    private FaceNewSendUtil faceNewSendUtil;

    private static final String app_key = "JrqUDAEaJ69qBWN1l46ttB0G7B6VqRZh";

    private static final String app_id = "saGYXMhqryMStTrL";

    /**
     * 获取所有关系
     *
     * @return
     */
    @ApiOperation(value = "获取所有关系")
    @RequestMapping(value = "/relation", method = RequestMethod.GET)
    public ResponseBase getRelation() {
        List<Relation> list = relationService.findAll();
        return ResponseBase.success(list);
    }

    /**
     * 添加成员
     *
     * @return
     */
    @ApiOperation(value = "添加成员")
    @RequestMapping(value = "/addMember", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody Member member) throws MyException {
        if (member.getCardId().length() < 18) {
            return ResponseBase.expectationFailed("身份证号码有误");
        }
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");

        Member byPhone = memberService.getByPhone(member.getPhone());
        if (byPhone != null) {
            return ResponseBase.expectationFailed("重复手机号，请更换手机号");
        }
        Property property = propertyService.getOne(appUser.getPropertyId());
        Member newMember = new Member();
        newMember.setUserId(appUser.getId());
        newMember.setName(member.getName());
        newMember.setPhone(member.getPhone());
        newMember.setPropertyId(appUser.getPropertyId());
        newMember.setPhoto(member.getPhoto());
        newMember.setCardId(member.getCardId());
        newMember.setFaceIds(member.getFaceIds());
        newMember.setSex(member.getSex());
        newMember.setBeginTime(member.getBeginTime());
        newMember.setEndTime(member.getEndTime());
        newMember.setRelated(member.getRelated());
        newMember.setJob(member.getJob());
        newMember.setBuilding(member.getBuilding());
        newMember.setFloor(member.getFloor());
        newMember.setFatherPropertyId(property.getParentId());
        ResponseBase save = null;
        try {
            save = memberService.save(newMember);
        } catch (MyException e) {
            return ResponseBase.expectationFailed(e.getMessage());
        }
        //注册水分子账号
        Map<String,String> map = new HashMap<>();
        map.put("mobile",member.getPhone());
        String sign = WaterSignUtil.getSign(map);
        JSONObject jsonObject1 = new JSONObject();
//        jsonObject1.put("")

        memberService.saveOne(newMember);
        return ResponseBase.success();
    }

    /**
     * 删除成员
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除成员")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseBase delete(@PathVariable(value = "id") Integer id) {
        memberService.deleteById(id);
        return ResponseBase.success();
    }

    /**
     * 修改成员信息
     *
     * @param member
     * @return
     */
    @ApiOperation(value = "修改成员信息")
    @RequestMapping(value = "/modify/{id}", method = RequestMethod.PUT)
    public ResponseBase update(HttpServletRequest request, @PathVariable(value = "id") Integer id, @RequestBody Member member) {
        if (member.getCardId().length() < 18) {
            return ResponseBase.expectationFailed("身份证号码有误");
        }
        //新人脸机需要先删除人脸，再添加
        Map<String, List<String>> differ = faceManager.differ(member.getFaceIds());
        List<String> list = differ.get("newFaceMachine");
        for (String s : list) {
            faceNewSendUtil.deletePerson(s, member.getFaceMachineId());
        }
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Property one = propertyService.getOne(appUser.getPropertyId());
        Member oldMember = memberService.getOne(id);
        oldMember.setName(member.getName());
        oldMember.setPhoto(member.getPhoto());
        oldMember.setCardId(member.getCardId());
        oldMember.setFaceIds(member.getFaceIds());
        oldMember.setSex(member.getSex());
        oldMember.setIdCardPhoto(member.getIdCardPhoto());
        oldMember.setBeginTime(member.getBeginTime());
        oldMember.setEndTime(member.getEndTime());
        oldMember.setJob(member.getJob());
        oldMember.setBuilding(member.getBuilding());
        oldMember.setFloor(member.getFloor());
        oldMember.setFatherPropertyId(one.getParentId());
        ResponseBase save = null;
        try {
            save = memberService.save(oldMember);
        } catch (MyException e) {
            return ResponseBase.expectationFailed(e.getMessage());
        }
        oldMember.setFaceMachineId(save.getData().toString());
        memberService.saveOne(oldMember);
        return ResponseBase.success();
    }

    /**
     * 获取单个成员信息
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "获取单个成员信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase get(@PathVariable(value = "id") Integer id) {
        Map<String, Object> map = new HashMap<>();
        Member member = memberService.getOne(id);
        String[] split = member.getFaceIds().split(",");
        StringBuilder stringBuilder = new StringBuilder();
        for (String s : split) {
            stringBuilder.append(faceMachineService.getBySerialNumber(s).getName());
            stringBuilder.append(",");
        }
        String substring = stringBuilder.substring(0, stringBuilder.length() - 1);
        member.setFaceMachineNames(substring);
        return ResponseBase.success(member);
    }

    @ApiOperation(value = "获取家庭成员或员工的申请列表")
    @RequestMapping(value = "/applyList", method = RequestMethod.GET)
    public ResponseBase applyList(HttpServletRequest request,
                                  @RequestParam(required = false) Integer pageSize,
                                  @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<PersonApply> list = personApplyService.getByPropertyId(appUser.getPropertyId(), pagination);

        pagination.setTotal((long) list.size());
        PageResult<PersonApply> pageResult = new PageResult<PersonApply>(pagination, list);
        return ResponseBase.success(pageResult);
    }


    @ApiOperation(value = "家庭成员或员工提交申请")
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    public ResponseBase apply(HttpServletRequest request, @RequestBody PersonApply personApply) {
        String cardId = personApply.getCardId();
        int length = cardId.length();
        if (length < 18) {
            return ResponseBase.expectationFailed("身份证号码有误，请重新输入");
        }
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        personApply.setAppUserId(appUser.getId());
        personApply.setStatus(0);
        personApply.setCheckStatus(0);
        if (personApply.getPropertyId() == null && personApply.getCompanyId() == null) {
            return ResponseBase.expectationFailed("参数有误");
        } else if (personApply.getPropertyId() != null && personApply.getCompanyId() == null) {
            personApply.setCompanyId(personApply.getPropertyId());
        } else if (personApply.getPropertyId() == null && personApply.getCompanyId() != null) {
            personApply.setPropertyId(personApply.getCompanyId());
        }
        //personApply.setCompanyId(personApply.getPropertyId());

        personApplyService.addOrUpdate(personApply);
        //更新appuser表
        appUser.setRoleId(personApply.getApplyRoleId());
        appUser.setPhone(personApply.getPhone());
        appUser.setUpdateAt(new Date());
        appUser.setCheckStatus(0);
        appUserService.save(appUser);
        return ResponseBase.success();
    }

    @ApiOperation(value = "/审核家庭成员或公司员工、提交的申请")
    @RequestMapping(value = "/check", method = RequestMethod.POST)
    public ResponseBase memberCheck(HttpServletRequest request,
                                    @RequestParam Integer applyId,
                                    @RequestParam Integer result,
                                    @RequestParam(required = false) String reason,
                                    @RequestParam(required = false) String faceIds,
                                    @RequestParam(required = false) String beginTime,
                                    @RequestParam(required = false) String endTime,
                                    @RequestParam(required = false) Integer related) {


        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        PersonApply oneById = personApplyService.getOneById(applyId);
        AppUser appUser1 = appUserService.getById(oneById.getAppUserId());
        AppUser oldAppuser = appUserService.getById(oneById.getAppUserId());
        Property one = propertyService.getOne(oneById.getPropertyId());
        Property one1 = propertyService.getOne(one.getParentId());
        //拒绝
        if (result == 1) {
            oneById.setReason(reason);
            oneById.setCheckStatus(1);
            oneById.setStatus(2);
            personApplyService.addOrUpdate(oneById);
            oldAppuser.setCheckStatus(2);
            appUserService.save(oldAppuser);
            //异步发送结果通知
            try {
                sendModeMesUtil.CheckStatus(one1.getId(), appUserService.getById(oneById.getAppUserId()).getOpenid(), oneById.getName(), "审核失败", reason, appUser.getNickname());
            } catch (Exception e) {
                log.info("审核家庭成员提交的申请发送公众号消息异常," + "申请PersonApplyId:" + oneById.getId());
            }
            return ResponseBase.success();
        }
        Member byPhone = memberService.getByPhone(oneById.getPhoto());
        if (byPhone != null) {
            return ResponseBase.expectationFailed("重复手机号，请更换手机号");
        }
        Property one2 = propertyService.getOne(appUser.getPropertyId());
        //同意
        //家庭成员申请，插入member表
        Member member = new Member();
        member.setUserId(appUser.getId());
        member.setName(oneById.getName());
        member.setPhoto(oneById.getPhoto());
        member.setPhone(oneById.getPhone());
        member.setCardId(oneById.getCardId());
        member.setPropertyId(appUser.getPropertyId());
        member.setFaceIds(faceIds);
        member.setSex(oneById.getSex());
        member.setBeginTime(DateUtils.stringToDate(beginTime));
        member.setEndTime(DateUtils.stringToDate(endTime));
        member.setInitiatorId(oneById.getUserId());
        member.setRelated(oneById.getRelated());
        member.setAppUserId(oneById.getAppUserId());
        member.setIdCardPhoto(oneById.getIdCardPhoto());
        member.setFatherPropertyId(one2.getParentId());
        member.setJob(oneById.getJob());
        Integer memberId = null;
        //下发成功的人脸机
        Map<String, String> successMap = new HashMap<>();
        //下发失败的人脸机
        Map<String, String> errorMap = new HashMap<>();
        String oldFaceIds = member.getFaceIds();
        String[] split = oldFaceIds.split(",");
        for (String s : split) {
            member.setFaceIds(s);
            try {
                //下发成功
                memberService.save(member);
                successMap.put(member.getFaceIds(), "下发成功");
            } catch (MyException e) {
                successMap.put(member.getFaceIds(), "下发失败");
            }
        }
        StringBuffer stringBuffer6 = new StringBuffer();
        if (successMap.size() > 0) {
            for (String s : successMap.keySet()) {
                stringBuffer6.append(s);
                stringBuffer6.append(",");
            }
            String newFaceIds = stringBuffer6.substring(0, stringBuffer6.length() - 1).toString();
            member.setFaceIds(newFaceIds);
            memberService.saveOne(member);
        } else {
            return ResponseBase.expectationFailed("对不起，当下没有可用人脸机，请检查人脸机网络！");
        }
        //更新appuser表
        oldAppuser.setIfMember(0);
        oldAppuser.setCheckStatus(1);
        appUserService.save(oldAppuser);
        oneById.setCheckStatus(2);
        oneById.setStatus(1);
        personApplyService.addOrUpdate(oneById);
        //异步推送
        try {
            sendModeMesUtil.CheckStatus(one1.getId(), appUserService.getById(oneById.getAppUserId()).getOpenid(), oneById.getName(), "审核成功", "符合要求", appUser.getNickname());
        } catch (Exception e) {
            log.info("审核家庭成员提交的申请发送公众号消息异常," + "申请PersonApplyId:" + oneById.getId());
        }
        ResponseBase responseBase = new ResponseBase();
        responseBase.setCode(201);
        responseBase.setMessage(successMap.size() + "个人脸机下发成功," + errorMap.size() + "个人脸机下发失败，请检查网络，重新下发;");
        return responseBase;
    }


    @ApiOperation(value = "根据企业名称和户主姓名查询是否真实")
    @RequestMapping(value = "/queryCompany", method = RequestMethod.POST)
    public ResponseBase queryCompany(@RequestParam String companyName) {

        Property byCompanyName = propertyService.getByCompanyName(companyName);
        if (byCompanyName == null) {
            return ResponseBase.expectationFailed("物业不存在");
        } else {
            return ResponseBase.success(byCompanyName);
        }
    }

    /**
     * 根据条件获取人脸机列表
     *
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取成员列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Integer userId = appUser.getId();
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<MemberResponse> list = memberService.findList(userId, pagination);
        pagination.setTotal((long) list.size());
        PageResult<MemberResponse> pageResult = new PageResult<MemberResponse>(pagination, list);
        return ResponseBase.success(pageResult);
    }

    /**
     * 获取全部成员列表
     *
     * @return
     */
    @ApiOperation(value = "获取全部成员列表")
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public ResponseBase all(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Integer userId = appUser.getId();
        List<MemberResponse> list = memberService.findAll(userId);
        return ResponseBase.success(list);
    }

    @ApiOperation(value = "获取当前登录人的审核信息")
    @RequestMapping(value = "/getCheckDetail", method = RequestMethod.GET)
    public ResponseBase getCheckDetail(HttpServletRequest request) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //获取审核人的信息
        PersonApply byAppUserIdOrderByIdDesc = personApplyService.getByAppUserIdOrderByIdDesc(appUser.getId());
        //获取第三方审核信息
        ThirdManager byUserIdOrderByIdDesc = thirdManagerService.getByUserIdOrderByIdDesc(appUser.getId());
        Integer propertyId = null;
        if (byAppUserIdOrderByIdDesc == null && byUserIdOrderByIdDesc == null) {
            return ResponseBase.success();
        } else if (byAppUserIdOrderByIdDesc == null && byUserIdOrderByIdDesc != null) {
            propertyId = byUserIdOrderByIdDesc.getPropertyId();
        } else if (byAppUserIdOrderByIdDesc != null && byUserIdOrderByIdDesc == null) {
            propertyId = byAppUserIdOrderByIdDesc.getPropertyId();
        }

        Map<String, Object> map = new HashMap<>();
        map.put("propertyApplyDetail", byUserIdOrderByIdDesc);
        map.put("personApplyDetail", byAppUserIdOrderByIdDesc);
        map.put("property", propertyService.getOne(propertyId));
        return ResponseBase.success(map);
    }

    /**
     * 删除员工或家庭成员
     */
    @ApiOperation(value = "删除员工或家庭成员")
    @RequestMapping(value = "/deleteStaff", method = RequestMethod.POST)
    public ResponseBase deleteStaff(HttpServletRequest request,
                                    @RequestParam Integer memberId) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Member member = memberService.getOne(memberId);
        Property one = propertyService.getOne(member.getPropertyId());
        //删除员工所在的member表
        memberService.deleteById(memberId);
        //删除员工所在的appuser表
        appUserService.deleteById(member.getAppUserId());
        //发送消息给员工
        String sex = "";
        if (member.getSex() == 0) {
            sex = "先生";
        } else if (member.getSex() == 1) {
            sex = "女士";
        } else {
            sex = "";
        }
        //String message = "尊敬的"+member.getName() + sex + "您好,您已与"+one.getCompanyName() + "解除劳动关系，为了不影响您的正常使用，请登录后台重新选择您的角色。祝您生活愉快";
        //boolean b = messageSendUtil.sendMessageToPhone(member.getPhone(), message);
        return ResponseBase.success();
    }


    /**
     * 自动授权开关
     *
     * @return
     */
    @ApiOperation(value = "自动授权开关")
    @RequestMapping(value = "/ifAuthorization", method = RequestMethod.POST)
    public ResponseBase ifAuthorization(HttpServletRequest request,
                                        @RequestParam Integer openOrClose) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        appUser.setIfAuthorization(openOrClose);
        appUserService.save(appUser);
        return ResponseBase.success();
    }

    @ApiOperation(value = "获取我的梯控信息")
    @RequestMapping(value = "/myElevator", method = RequestMethod.GET)
    public ResponseBase myElevator(HttpServletRequest request,
                                   @RequestParam(required = false) Integer pageSize,
                                   @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Member member = memberService.getByAppUserId(appUser.getId());
        if (member == null) return ResponseBase.expectationFailed("member表为空！");
        Property family = propertyService.getOne(member.getPropertyId());
        if (family == null) return ResponseBase.expectationFailed("找不到家庭信息！");
        Pagination pagination = new Pagination(pageSize, current);
        String building = family.getBuilding();
        if (StringUtils.isEmpty(building)) ResponseBase.expectationFailed("找不到家庭可通信电梯，幢信息！");
        String floor = family.getFloor();
        if (StringUtils.isEmpty(floor)) ResponseBase.expectationFailed("找不到家庭可通信电梯，楼层信息！");
        String[] buildings = building.split(",");
        if (buildings == null || buildings.length <= 0) {
            log.info(family.getName() + "的幢为空！");
            return ResponseBase.success();
        }
        Page<Elevator> list = null;
        for (String b : buildings) {
            if (list == null) {
                list = elevatorService.findList(null, null, Integer.parseInt(b), null, appUser.getPropertyId(), pagination);
            } else {
                list.and(elevatorService.findList(null, null, Integer.parseInt(b), null, appUser.getPropertyId(), pagination));
            }
        }
        List<Elevator> elevators = list.getContent();
        for (Elevator one : elevators) {
            one.setFloor(floor);
        }
        pagination.setTotal(list.getTotalElements());
        PageResult<Elevator> pageResult = new PageResult<>(pagination, elevators);
        HashMap<String, Object> map = new HashMap<>();
        map.put("pageResult", pageResult);
        map.put("lastElevatorCode", appUser.getLastElevatorCode());
        return ResponseBase.success(map);
    }

    @ApiOperation(value = "获取梯控的二维码串")
    @RequestMapping(value = "/myElevatorCode", method = RequestMethod.GET)
    public ResponseBase myElevatorCode(HttpServletRequest request,
                                       @RequestParam Integer elevatorId,
                                       @RequestParam Integer floor) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Elevator elevator = elevatorService.findById(elevatorId);
        if (elevator == null) ResponseBase.expectationFailed("找不到电梯信息！");
        String lifts = "{\n" +
                "\t\t\t\t\t\"name\":\"" + elevator.getName() + "\",\n" +
                "\t\t\t\t\t\"sn\":\"" + elevator.getSn() + "\",\n" +
                "\t\t\t\t\t\"online_state\":\"N\",\n" +
                "\t\t\t\t\t\"rid\":82,  \n" +
                "\t\t\t\t\t\"type\":\"Q\", \n" +
                "\t\t\t\t\t\"floors\":\"[{\\\"floor\\\":" + floor + ",\\\"floor_alias\\\":0}]\"  \n" +
                "\t\t\t\t}";
        log.info(lifts);
        String qrCode = QRcodeUtils.generateAccessCode("a", new Date(), 5, appUser.getId(), lifts);
        elevator.setFloor(floor + "");
        HashMap<String, Object> lastCode = new HashMap<>();
        lastCode.put("elevator", elevator);
        lastCode.put("qrCode", qrCode);
        appUser.setLastElevatorCode(JSONObject.toJSONString(lastCode));
        appUserService.save(appUser);
        return ResponseBase.success(qrCode);
    }
}
