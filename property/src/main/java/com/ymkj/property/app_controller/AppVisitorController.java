package com.ymkj.property.app_controller;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.*;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.EasyProperty;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.app.WalletRecord;
import com.ymkj.property.entity.response.*;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceConnection;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.DateUtils;
import com.ymkj.property.utils.HttpCliUtils;
import com.ymkj.property.utils.MessageSendUtil;
import com.ymkj.property.utils.SendModeMesUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-08-06 13:49
 */
@Slf4j
@Api(tags = "APP访客管理")
@RestController
@RequestMapping("/app/visitor")
public class AppVisitorController {

    @Autowired
    private VisitorService visitorService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;
    @Autowired
    private PropertyService propertyService;
    @Autowired
    private FaceManager faceManager;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private AuthorizeService authorizeService;
    @Autowired
    private FaceConnection faceConnection;
    @Autowired
    private MessageSendUtil messageSendUtil;
    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private SendModeMesUtil sendModeMesUtil;
    @Autowired
    private WalletRecordService walletRecordService;
    @Autowired
    private MsgInviteService msgInviteService;
    @Autowired
    private RecordService recordService;


    @ApiOperation(value = "获取所有物业")
    @RequestMapping(value = "/getAllProperty", method = RequestMethod.GET)
    public ResponseBase getAllProperty(@RequestParam(required = false) Integer pageSize,
                                       @RequestParam(required = false) Integer current) {
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<EasyProperty> list = propertyService.findAllByUse(pagination);
        pagination.setTotal((long) list.size());
        PageResult<EasyProperty> pageResult = new PageResult<EasyProperty>(pagination, list);
        return ResponseBase.success(pageResult);
    }

    /**
     * 申请访问
     *
     * @param visitor
     * @return
     */
    @ApiOperation(value = "申请访问，给被访问人发送公众号消息")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(@RequestBody Visitor visitor) {
        AppUser byId = appUserService.getById(visitor.getUserId());
        visitor.setStatus(0);
        //获取用户id
        Integer userId = visitor.getUserId();
        //查询该物业信息
        Integer propertyId = appUserService.getById(userId).getPropertyId();
        Property property = propertyService.getOne(propertyId);
        //保存访客记录
        visitor.setPropertyId(propertyId);
        visitor.setParentPropertyId(property.getParentId());
        visitorService.save(visitor);
        if (property == null) {
            //查询不到物业信息
            return ResponseBase.expectationFailed("" +
                    "找不到该物业！");
        } else if (2 == property.getStatus()) {
            //测试环境,根据物业id查询人脸机表，添加人脸记录
            return faceManager.addVisitorByProperty(propertyId, visitor);
        } else if (1 == property.getStatus()) {
            if (byId.getIfAuthorization() == 0) {
                //修改审核状态
                visitor.setStatus(1);
                visitorService.save(visitor);
                //开启自动授权
                Member member1 = memberService.getByAppUserId(byId.getId());
                if (member1 != null) {
                    faceManager.addFace(member1.getFaceIds(), visitor.getName(), visitor.gainSexName(), visitor.getCardId(), visitor.getVisitBeginTime().toString(), visitor.getVisitEndTime().toString(), visitor.getPhoto());
                    ResponseBase responseBase = new ResponseBase();
                    responseBase.setCode(201);
                    return responseBase;
                } else {
                    faceManager.addVisitorByThirdProperty(byId.getPropertyId(), visitor);
                }
            } else {
                //return ResponseBase.success("200","等待审核");
                //异步发送公众号通知消息
                //异步给被访问人发送消息
                //sendModeMesUtil.sendMsg(null, null, byId.getOpenid(), "WsVFWHFd2mPPB2dbYKw8UTKa25TMYa0sQ5jrjXAKtgU", null, null, visitor.getName());
                sendModeMesUtil.visitSend(byId.getPropertyId(), appUserService.getById(visitor.getUserId()).getOpenid(), visitor.getName());
                ResponseBase responseBase = new ResponseBase();
                responseBase.setCode(200);
                responseBase.setMessage("等待审核");
                return responseBase;
            }

        } else if (0 == property.getStatus()) {
            //物业停用
            return ResponseBase.expectationFailed("该物业已被停用！");
        } else {
            return ResponseBase.expectationFailed("该物业状态异常！");
        }
        return ResponseBase.success();
    }

    @ApiOperation(value = "走亲访友，给被访问人发送公众号消息")
    @RequestMapping(value = "/visitRelatives", method = RequestMethod.POST)
    public ResponseBase visitRelatives(HttpServletRequest request,
                                       @RequestParam(required = false) Integer appuserid,
                                       @RequestParam(required = false) String visitBeginTime,
                                       @RequestParam(required = false) String visitEndTime,
                                       @RequestParam(required = false) String matter) {
        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //被访人的appuser
        AppUser byId = appUserService.getById(appuserid);
        Member myByUserId = memberService.getByPhone(appUser.getPhone());
        //获取被访人父物业信息
        Property one = propertyService.getOne(byId.getPropertyId());
        //Member myByUserId = memberService.findMyByPhone(appUser.getPhone());
        Visitor visitor = new Visitor();
        visitor.setPhoto(myByUserId.getPhoto());
        visitor.setName(myByUserId.getName());
        visitor.setSex(myByUserId.getSex());
        visitor.setCardId(myByUserId.getCardId());
        visitor.setPhone(myByUserId.getPhone());
        //被访人的appuserId
        visitor.setUserId(byId.getId());
        //访问人对应的appUserId
        visitor.setAppUserId(appUser.getId());
        visitor.setVisitReason(matter);
        visitor.setPropertyId(appUser.getPropertyId());
        visitor.setParentPropertyId(one.getParentId());
        visitor.setVisitBeginTime(DateUtils.stringToDate(visitBeginTime));
        visitor.setVisitEndTime(DateUtils.stringToDate(visitEndTime));
        visitor.setStatus(0);
        Visitor save = visitorService.save(visitor);
        if (byId.getIfAuthorization() == 0) {
            ResponseBase responseBase = new ResponseBase();
            //修改审核状态
            visitor.setStatus(1);
            visitorService.save(visitor);
            //开启自动授权
            Member member1 = memberService.getByAppUserId(byId.getId());
            faceManager.addFace(member1.getFaceIds(), visitor.getName(), visitor.gainSexName(), visitor.getCardId(), visitor.getVisitBeginTime().toString(), visitor.getVisitEndTime().toString(), visitor.getPhoto());
            responseBase.setCode(201);
            return responseBase;
        } else {
            // sendModeMesUtil.sendMsg(null, null, byId1.getOpenid(), "WsVFWHFd2mPPB2dbYKw8UTKa25TMYa0sQ5jrjXAKtgU", null, null, visitor.getName());
            // sendModeMesUtil.visitSend(byId.getPropertyId(), byId.getOpenid(), visitor.getName());
            sendModeMesUtil.sendTointervied(byId.getPropertyId(), byId.getOpenid(), visitor.getName(), matter, visitBeginTime, visitEndTime);
            return ResponseBase.success();
        }
    }


    @ApiOperation(value = "查询访客记录", notes = "查询访客记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageSize", value = "一页多少条"),
            @ApiImplicitParam(name = "current", value = "当前页码")
    })
    @GetMapping("/getVisitList")
    public ResponseBase getVisitList(HttpServletRequest request,
                                     @RequestParam(required = false) Integer pageSize,
                                     @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //建立分页处理类
        Pagination pagination = new Pagination(pageSize, current, 20);
        //查询详情列表
        log.info("appuer=" + appUser);
        List<VisitList> byUserIdOrderByIdDesc = visitorService.getByUserIdOrderByIdDesc(appUser.getId(), pagination);

        pagination.setTotal((long) byUserIdOrderByIdDesc.size());
        PageResult<VisitList> pageResult = new PageResult<VisitList>(pagination, byUserIdOrderByIdDesc);
        return ResponseBase.success(pageResult);
    }

//    @ApiOperation(value = "查询访客通行记录", notes = "查询访客通行记录")
//    @GetMapping(value = "getVisitRecord")
//    public ResponseBase getVisitRecord(HttpServletRequest request,
//                                       @RequestParam(required = false) Integer pageSize,
//                                       @RequestParam(required = false) Integer current) {
//        HttpSession session = request.getSession();
//        AppUser appUser = (AppUser) session.getAttribute("appUser");
//        //建立分页处理类
//        Pagination pagination = new Pagination(pageSize, current, 20);
//        List<RecordDetail> recordDetail = visitorService.getRecordDetail(appUser.getId(), pagination);
//        pagination.setTotal((long) recordDetail.size());
//        PageResult<RecordDetail> pageResult = new PageResult<RecordDetail>(pagination, recordDetail);
//        return ResponseBase.success(pageResult);
//        //return null;
//    }


    @ApiOperation(value = "查询访客通行记录", notes = "查询访客通行记录")
    @GetMapping(value = "getVisitRecord")
    public ResponseBase getVisitRecord(HttpServletRequest request,
                                       @RequestParam(required = false) Integer pageSize,
                                       @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //建立分页处理类
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<RecordDetail> recordDetail = visitorService.getRecordList(appUser.getPropertyId(), pagination);
        pagination.setTotal((long) recordDetail.size());
        PageResult<RecordDetail> pageResult = new PageResult<RecordDetail>(pagination, recordDetail);
        return ResponseBase.success(pageResult);
    }

    @ApiOperation(value = "查询访问详情", notes = "查询访问详情")
    @RequestMapping(method = RequestMethod.GET)
    public ResponseBase getVisitList(Integer visitId) {
        Visitor byId = visitorService.getById(visitId);
        return ResponseBase.success(byId);
    }

    @ApiOperation(value = "审核", notes = "审核接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "status", value = "是否通过，通过传1，不通过传2"),
            @ApiImplicitParam(name = "detail", value = "拒绝原因")
    })
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    public ResponseBase apply(HttpServletRequest request,
                              @RequestParam Integer visitId,
                              @RequestParam(value = "status", required = true) Integer status,
                              @RequestParam(value = "detail", required = false) String detail,
                              @RequestParam(required = false) Integer compOrMem) throws MyException {

        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //查询该访客记录
        Visitor visitor = visitorService.getById(visitId);
        //启用状态下根据用户id查询被访人id下的访问人的信息
        AppUser appUser3 = appUserService.getById(visitor.getAppUserId());
        ResponseBase responseBase = new ResponseBase();
        ResponseBase responseBase1 = null;
        WalletRecord userWallet = walletRecordService.getByUserId(appUser.getId());
        Integer balance = null;
        try {
            balance = userWallet.getBalance();
        } catch (Exception e) {
            log.info("用户钱包为空：" + appUser.getId());
            balance = 0;
        }

        if (compOrMem == 1) {

            if (status == 1) {
                //审核同意，下发人脸
                responseBase1 = faceManager.addVisitorByThirdProperty(appUser.getPropertyId(), visitor);
                if (responseBase1.getCode() == 200) {
                    //更新审核状态
                    visitor.setStatus(status);
                    visitorService.save(visitor);
                    //异步发送推送消息
                    if (appUser3 != null) {
                        sendModeMesUtil.checkStatusPush(appUser3.getPropertyId(), appUser3.getOpenid(), appUser.getNickname(), 0, null);
                    } else {
                        if (balance < 10) {
                            responseBase.setCode(420);
                            responseBase.setMessage("您的短信余额不足，对方可能会收不到消息，请尽快充值!");
                            return responseBase;
                        }
                        log.info("短信邀请操作，获取不到openid");
                        sendModeMesUtil.SendMsg(visitor.getPhone(), 0);
                        Integer balan = userWallet.getBalance();
                        userWallet.setBalance(balan - 10);
                        walletRecordService.saveWallet(userWallet);
                        return ResponseBase.success("审核通过");
                    }
                } else {
                    return ResponseBase.expectationFailed(responseBase1.getMessage());
                }
            } else if (status == 2) {
                //拒绝访问
                visitor.setStatus(2);
                visitor.setReason(detail);
                //异步推送
                if (appUser3 != null) {
                    sendModeMesUtil.checkStatusPush(appUser3.getPropertyId(), appUser3.getOpenid(), appUser.getNickname(), 1, detail);
                } else {
                    if (balance < 10) {
                        responseBase.setCode(420);
                        responseBase.setMessage("您的短信余额不足，对方可能会收不到消息，请尽快充值!");
                        return responseBase;
                    }
                    log.info("短信邀请操作，获取不到openid");
                    sendModeMesUtil.SendMsg(visitor.getPhone(), 1);
                    Integer balan = userWallet.getBalance();
                    userWallet.setBalance(balan - 10);
                    walletRecordService.saveWallet(userWallet);
                }
                return ResponseBase.success();
            }
        } else {
            Member member = memberService.getByAppUserId(visitor.getAppUserId());
            if (status == 1) {
                //审核同意，下发人脸
                if (member == null) {
                    //member为空说明用户未注册后台，或者该用户为公司或房东，短信邀请情况下使用下面
                    Member member1 = memberService.getByAppUserId(appUser.getId());
                    responseBase = faceManager.addFace(member1.getFaceIds(), visitor.getName(), visitor.gainSexName(), visitor.getCardId(), visitor.getVisitBeginTime().toString(), visitor.getVisitEndTime().toString(), visitor.getPhoto());
                } else {
                    responseBase = faceManager.addVisitorByMember(member.getId(), visitor);
                }
                if (responseBase.getCode() == 200) {
                    //更新审核状态
                    visitor.setStatus(status);
                    visitorService.save(visitor);
                    //异步发送推送消息
                    if (appUser3 != null) {
                        sendModeMesUtil.checkStatusPush(appUser3.getPropertyId(), appUser3.getOpenid(), appUser.getNickname(), 0, null);
                    } else {
                        if (balance < 10) {
                            responseBase.setCode(420);
                            responseBase.setMessage("您的短信余额不足，对方可能会收不到消息，请尽快充值!");
                            return responseBase;
                        }
                        log.info("短信邀请操作，获取不到openid");
                        sendModeMesUtil.SendMsg(visitor.getPhone(), 0);
                        Integer balan = userWallet.getBalance();
                        userWallet.setBalance(balan - 10);
                        walletRecordService.saveWallet(userWallet);
                    }
                    return ResponseBase.success("审核通过");
                } else {
                    return ResponseBase.expectationFailed(responseBase.getMessage());
                }
            } else if (status == 2) {
                //拒绝访问
                visitor.setStatus(2);
                visitor.setReason(detail);
                visitorService.save(visitor);
                //异步推送
                if (appUser3 != null) {
                    sendModeMesUtil.checkStatusPush(appUser3.getPropertyId(), appUser3.getOpenid(), appUser.getNickname(), 1, detail);
                } else {
                    if (balance < 10) {
                        responseBase.setCode(420);
                        responseBase.setMessage("您的短信余额不足，对方可能会收不到消息，请尽快充值!");
                        return responseBase;
                    }
                    log.info("短信邀请操作，获取不到openid");
                    sendModeMesUtil.SendMsg(visitor.getPhone(), 1);
                    Integer balan = userWallet.getBalance();
                    userWallet.setBalance(balan - 10);
                    walletRecordService.saveWallet(userWallet);
                }
                return ResponseBase.success();
            }
        }
        return ResponseBase.success();
    }

    @ApiOperation(value = "访客入口人员审核", notes = "访客入口人员审核")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "status", value = "是否通过，通过传1，不通过传2"),
            @ApiImplicitParam(name = "detail", value = "拒绝原因")
    })
    @RequestMapping(value = "/applyVisit", method = RequestMethod.POST)
    public ResponseBase applyVisit(HttpServletRequest request,
                                   @RequestParam Integer visitId,
                                   @RequestParam(value = "status", required = true) Integer status,
                                   @RequestParam(value = "detail", required = false) String detail) throws MyException {

        HttpSession session = request.getSession();
        //获取被访人信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //查询该访客记录
        Visitor visitor = visitorService.getById(visitId);
        //获取访问人的信息
        AppUser visitAppUser = appUserService.getById(visitor.getAppUserId());

        ResponseBase responseBase1 = null;
        if (status == 1) {
            //审核同意，下发人脸
            responseBase1 = faceManager.addVisitorByThirdProperty(appUser.getPropertyId(), visitor);
            if (responseBase1.getCode() == 200) {
                //更新审核状态
                visitor.setStatus(status);
                visitorService.save(visitor);
                //异步发送推送消息
                sendModeMesUtil.checkStatusPush(visitAppUser.getPropertyId(), visitAppUser.getOpenid(), appUser.getNickname(), 0, null);
                return ResponseBase.success();
            } else {
                sendModeMesUtil.checkStatusPush(visitAppUser.getPropertyId(), visitAppUser.getOpenid(), appUser.getNickname(), 1, detail);
                return ResponseBase.expectationFailed(responseBase1.getMessage());
            }
        } else {
            //拒绝访问
            visitor.setStatus(2);
            visitor.setReason(detail);
            visitorService.save(visitor);
            //异步推送
            sendModeMesUtil.checkStatusPush(visitAppUser.getPropertyId(), visitAppUser.getOpenid(), appUser.getNickname(), 1, detail);
            return ResponseBase.success();
        }
    }

    /**
     * 派出所专用访客系统
     *
     * @param request
     * @param visitor
     * @return
     * @throws MyException
     */
    @RequestMapping(value = "/ifInterviewed", method = RequestMethod.POST)
    public ResponseBase ifInterviewed(HttpServletRequest request,
                                      @RequestBody Visitor visitor) throws MyException {
        HttpSession session = request.getSession();
        if (visitor.getCardId().length() < 18) {
            return ResponseBase.expectationFailed("身份证号有误，请核验后重试！");
        }
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Property one = propertyService.getOne(appUser.getPropertyId());
        visitor.setIfVisitor(1);
        visitor.setStatus(0);
        visitor.setSex(appUser.getSex());
        visitor.setAppUserId(appUser.getId());
        visitor.setParentPropertyId(one.getParentId());
        visitor.setPropertyId(appUser.getPropertyId());
        faceManager.addVisitorByProperty(appUser.getPropertyId(), visitor);
        visitorService.save(visitor);
        return ResponseBase.success();
    }


    @ApiOperation(value = "访客入口申请访问")
    @PostMapping("/visiterPortal")
    public ResponseBase visiterPortal(HttpServletRequest request,
                                      @RequestBody Visitor visitor) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        String ifVisitor1 = (String) session.getAttribute("IfVisitor");
        Property one = propertyService.getOne(appUser.getPropertyId());
        log.info("IfVisitor:" + ifVisitor1);
        visitor.setIfVisitor(1);
        visitor.setStatus(0);
        visitor.setSex(appUser.getSex());
        visitor.setCardId("111111111111111111");
        visitor.setAppUserId(appUser.getId());
        visitor.setParentPropertyId(one.getParentId());
        visitor.setPropertyId(appUser.getPropertyId());
        Visitor save = visitorService.save(visitor);
        //给被访人发送访问推送
        Integer userId = save.getUserId();
        AppUser byId = appUserService.getById(userId);
        if (byId.getIfAuthorization() == 0) {
            // TODO 说明自动授权,自动授权给用户情况下，选择对应的模板，并拼接参数
            sendModeMesUtil.sendTointervied(appUser.getPropertyId(), appUserService.getById(visitor.getUserId()).getOpenid(), visitor.getName(), visitor.getVisitReason(), save.getVisitBeginTime().toString(), save.getVisitEndTime().toString());
        } else {
            //异步发送信息给被访人
            sendModeMesUtil.sendTointervied(appUser.getPropertyId(), appUserService.getById(visitor.getUserId()).getOpenid(), visitor.getName(), visitor.getVisitReason(), save.getVisitBeginTime().toString(), save.getVisitEndTime().toString());
        }
        return ResponseBase.success();
    }


    /**
     * 根据手机号获取被访问人姓名简称
     *
     * @param propertyId
     * @param phone
     * @return
     */
    @ApiOperation(value = "根据手机号获取被访问人姓名简称")
    @RequestMapping(value = "/{propertyId}", method = RequestMethod.GET)
    public ResponseBase getVisitedUserIds(@PathVariable(value = "propertyId") Integer propertyId,
                                          @RequestParam String phone) {
//        List<Integer> byParentId = propertyService.getByParentId(propertyId);
//        Member member = null;
//        for (Integer integer : byParentId) {
//            member = memberService.findMyByPhone(phone, integer);
//            if (member != null) {
//                break;
//            }
//        }
        Member member = memberService.getByPhone(phone);
        if (member == null) {
            return ResponseBase.expectationFailed("找不到该人员！");
        } else {
            Map<String, Object> data = new HashMap<String, Object>();
            data.put("userId", member.getAppUserId());
            data.put("nickname", member.getName());
            return ResponseBase.success(data);
        }
    }

    /**
     * 根据手机号获取被访问人姓名简称
     *
     * @param propertyId
     * @param phone
     * @return
     */
    @ApiOperation(value = "根据手机号获取被访问人姓名简称")
    @RequestMapping(value = "/getVisitorUser", method = RequestMethod.GET)
    public ResponseBase getVisitorUser(@RequestParam Integer propertyId,
                                       @RequestParam String phone) {

        Member member = memberService.getByPhone(phone);
        if (member == null) {
            return ResponseBase.expectationFailed("找不到该人员！");
        } else {
            Map<String, Object> data = new HashMap<String, Object>();
            data.put("userId", member.getAppUserId());
            data.put("nickname", member.getName());
            return ResponseBase.success(data);
        }
    }

    @ApiOperation(value = "授权管理")
    @RequestMapping(value = "/authorize", method = RequestMethod.POST)
    public ResponseBase saveAuthorizeRecord(HttpServletRequest request,
                                            @RequestBody Visitor visitor,
                                            @RequestParam String authList) {

        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //AppUser appUser = appUserService.getById(1);
        //查询被访用户是否存在
        AppUser getUserById = appUserService.getById(visitor.getUserId());
        if (getUserById == null) {
            //被访用户不存在
            ResponseBase responseBase = new ResponseBase();
            responseBase.setCode(ResponseCode.NOTUSER.code);
            responseBase.setMessage(ResponseCode.NOTUSER.reasonPhrase);
            return responseBase;
        }
        //保存访问记录
        visitor.setStatus(3);
        Visitor save1 = visitorService.save(visitor);
        //获取授权人的信息
        Integer propertyId = appUser.getId();
        //向人脸机分配权限
        faceConnection.addFace(authList, visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, null);
        //插入授权表
        Authorize authorize = Authorize.builder().
                authorizeId(appUser.getId()).
                visiterId(save1.getId()).
                propertyId(propertyId).
                authorizeDetail(authList).
                build();
        //保存记录到权限表
        Authorize save = authorizeService.save(authorize);
        if (save != null) {
            return ResponseBase.success();
        }
        return ResponseBase.success();
    }


    @ApiOperation(value = "查询该授权人所授权列表")
    @RequestMapping(value = "/authorizList", method = RequestMethod.GET)
    public ResponseBase getVisitedUserIdsa(HttpServletRequest request,
                                           @RequestParam(required = false) Integer pageSize,
                                           @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //AppUser appUser = appUserService.getById(1);
        //查询授权列表
        Pagination pagination = new Pagination(pageSize, current, 20);
        //查询详情列表
        List<AuthorizList> byUserIdOrderByIdDesc = visitorService.getAuthorizeList(appUser.getId(), pagination);

        pagination.setTotal((long) byUserIdOrderByIdDesc.size());
        PageResult<AuthorizList> authorizList = new PageResult<AuthorizList>(pagination, byUserIdOrderByIdDesc);
        return ResponseBase.success(authorizList);
    }

    @ApiOperation(value = "查询授权详细信息")
    @RequestMapping(value = "/authorityDetail", method = RequestMethod.GET)
    public ResponseBase authorityDetail(@RequestParam(required = true) Integer visitId) {

        Map<String, Object> resultMap = new HashMap<>();
        List<String> otherDetailList = new ArrayList<>();
        //查询该授权信息
        Visitor visitor = visitorService.getById(visitId);
        if (visitor == null) {
            ResponseBase responseBase = new ResponseBase();
            responseBase.setCode(ResponseCode.NOAUTHORITY.code);
            responseBase.setMessage(ResponseCode.NOAUTHORITY.reasonPhrase);
            return responseBase;
        }
        //获取用户姓名
        String nickname = appUserService.getById(visitor.getUserId()).getNickname();
        //查询授权的门禁列表
        String authorityList = authorizeService.getByVisiterId(visitId).getAuthorizeDetail();
        //根据门禁列表查询门禁名称
        String[] result = authorityList.split(",");
        for (String s : result) {
            otherDetailList.add(faceMachineService.getFaceMachineBySerialNumber(s).getName());
        }
        resultMap.put("nickname", nickname);
        resultMap.put("visitor", visitor);
        resultMap.put("otherDetailList", otherDetailList);
        return ResponseBase.success(resultMap);
    }

    @ApiOperation(value = "根据身份证号码查询手机号")
    @RequestMapping(value = "/getPhoneByCardId", method = RequestMethod.GET)
    public String getPhoneByCardId(String cardId) {
        return visitorService.getPhoneByCardId(cardId);
    }

    @ApiOperation(value = "查询该用户或房东/公司是否存在门禁")
    @RequestMapping(value = "/doorQuery", method = RequestMethod.GET)
    public ResponseBase doorQuery(HttpServletRequest request,
                                  @RequestParam(required = false) Integer propertyId,
                                  @RequestParam(required = false) Integer pageSize,
                                  @RequestParam(required = false) Integer current,
                                  @RequestParam(required = false) String name) {
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        if (appUser.getRoleId() == 7) {
            List<FaceMachine> propertyId1 = faceMachineService.getPropertyId(appUser.getPropertyId());
            if (propertyId1 != null) {
                return ResponseBase.success();
            } else {
                return ResponseBase.expectationFailed("暂无可用门禁");
            }
        }
        Pagination pagination = new Pagination(pageSize, current);
        List<FaceMachine> byThirdProperty = new ArrayList<>();
        if (propertyId != null) {
            //查询该公司或房东下的门禁
            Page<FaceMachine> list = faceMachineService.findList(propertyId.toString(), name, pagination);
            pagination.setTotal(list.getTotalElements());
            PageResult<FaceMachine> pageResult = new PageResult<FaceMachine>(pagination, list.getContent());
            if (pageResult.getList().size() != 0) {
                for (FaceMachine faceMachine : list) {
                    byThirdProperty.add(faceMachine);
                }
                //有门禁
                return ResponseBase.success(byThirdProperty);
            } else {
                return ResponseBase.expectationFailed("暂无可用门禁");
            }
        }
        Member userName = memberService.getByPhone(appUser.getPhone());
        if (userName.getFaceIds() != null && userName.getFaceIds().length() != 0) {
            //有门禁
            return ResponseBase.success();
        }
        return ResponseBase.expectationFailed("暂无可用门禁");
    }

    @ApiOperation(value = "查询邀请记录", notes = "查询邀请记录")
    @GetMapping("/getInviteList")
    public ResponseBase getInviteList(HttpServletRequest request,
                                      @RequestParam(required = false) Integer pageSize,
                                      @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        //AppUser appUser = appUserService.getById(1);
        //查询授权列表
        Pagination pagination = new Pagination(pageSize, current, 20);
        //查询详情列表
        List<MsgInviteRecord> byUserIdOrderByIdDesc = msgInviteService.getByAppUserId(appUser.getId(), pagination);

        pagination.setTotal((long) byUserIdOrderByIdDesc.size());
        PageResult<MsgInviteRecord> inviteList = new PageResult<MsgInviteRecord>(pagination, byUserIdOrderByIdDesc);
        return ResponseBase.success(inviteList);
    }


    @ApiOperation(value = "短信邀请访问")
    @RequestMapping(value = "/inviteVisit", method = RequestMethod.POST)
    public ResponseBase inviteVisit(
            HttpServletRequest request,
            @RequestParam String phone,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(required = false) Integer compOrMem,
            @RequestParam(required = false) Integer sex,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String inviteName) {
        // 0，成员，1公司发起申请
        String newStart = startTime.replaceAll("/", "-");
        long newStartTime = DateUtils.stringToDate(newStart).getTime();
        String newEnd = endTime.replaceAll("/", "-");
        long newEndTime = DateUtils.stringToDate(newEnd).getTime();
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        String PropertyAddress = null;
        String result = null;
        WalletRecord userWallet = walletRecordService.getByUserId(appUser.getId());
        if (userWallet == null || userWallet.getBalance() < 10) {
            return ResponseBase.expectationFailed("短信余额不足，请充值！");
        }
        Integer balance = null;
        try {
            balance = userWallet.getBalance();
        } catch (Exception e) {
            log.info("用户钱包为空：" + appUser.getId());
            balance = 0;
        }
        if (balance < 10) {
            //余额不足，不能发短信
            return ResponseBase.expectationFailed("短信余额不足，请充值！");
        }
        if (compOrMem == 1) {
            //表示公司发起申请
            Property one = propertyService.getOne(appUser.getPropertyId());
            Property one1 = propertyService.getOne(one.getParentId());
            PropertyAddress = one1.getAddress() + one1.getArea();
            result = PropertyAddress;
        } else {
            Property property = propertyService.getOne(appUser.getPropertyId());
            PropertyAddress = property.getArea() + property.getAddress();
            //查询这个人属于哪个公司
            Member byPhone = memberService.getByPhone(appUser.getPhone());
            Property one = propertyService.getOne(byPhone.getPropertyId());
            String addr = one.getAddress();
            result = one.getAddress();
        }
        MsgInviteRecord msgInviteRecord = MsgInviteRecord.builder().
                inviteName(name).
                invitePhone(phone).
                appUserId(appUser.getId()).
                sex(sex).
                startTime(startTime).
                endTime(endTime).
                build();
        msgInviteService.save(msgInviteRecord);

        String remoteUrl = "https://45dwz.cn/apicreate.php?token=ssY9JrMsGRTIFQnH4bpz5QzBvLs3MFhk";
        String messageNet = "http://property.ymqct.com/visit/form?userId=" + appUser.getId() + "&propertyId=" + appUser.getPropertyId() + "&startTime=" + newStartTime + "&endTime=" + newEndTime + "&sex=" + sex + "&name=" + name + "&phone=" + phone;
        Map<String, Object> map = new HashMap<>();
        map.put("url", messageNet);

        String s = null;
        try {
            s = HttpCliUtils.doPost(remoteUrl, map);
        } catch (IOException e) {
            e.printStackTrace();
        }
        JSONObject jsonObject = JSONObject.parseObject(s);
        String sendSex;
        if (sex == 0 || sex.equals("0")) {
            sendSex = "先生";
        } else {
            sendSex = "女士";
        }
        String shortUrl = jsonObject.get("shortUrl").toString();
        String message = "尊敬的" + name + sendSex + "您好" + inviteName + "请您于" + newStart + "至" + newEnd + "期间访问。" +
                "请在线登记，登记地址：" + shortUrl;
        log.info("短信内容：" + message);
        boolean b = messageSendUtil.sendMessageToPhone(phone, message);
        if (b) {
            Integer balan = userWallet.getBalance();
            userWallet.setBalance(balan - 10);
            walletRecordService.saveWallet(userWallet);
            return ResponseBase.success("发送成功");
        } else {
            return ResponseBase.expectationFailed("发送失败");
        }
    }


    public ResponseBase getList() {
        return ResponseBase.success();
    }

    /**
     * 公司或房东获取该访问人的详情
     *
     * @param visitiId
     * @return
     */
    @ApiOperation(value = "获取通行详情")
    @RequestMapping(value = "/getDetailRecord", method = RequestMethod.GET)
    public ResponseBase getVisitDetail(@RequestParam Integer visitiId) {
        Visitor visities = visitorService.getById(visitiId);
        return ResponseBase.success(visities);
    }

    /**
     * 获取通行记录
     */
    @ApiOperation(value = "获取通行记录")
    @RequestMapping(value = "/getStaffRecordDetail", method = RequestMethod.GET)
    public ResponseBase getStaffRecordDetail(HttpServletRequest request,
                                             @RequestParam(required = false) Integer pageSize,
                                             @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Pagination pagination = new Pagination(pageSize, current, 20);
        HashMap<String, String> map = new HashMap<>();
        map.put("thirdPropertyId", appUser.getPropertyId().toString());
        Page<Record> list = recordService.findSearch(map, pagination);

        pagination.setTotal(list.getTotalElements());
        PageResult<Record> pageResult = new PageResult<Record>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }


    /**
     * 查询访客详细信息
     */
    @ApiOperation(value = "派出所提交访客入口")
    @RequestMapping(value = "/independentVisit", method = RequestMethod.POST)
    public ResponseBase independentVisit(HttpServletRequest request,
                                         @RequestBody Visitor visitor) {
        HttpSession session = request.getSession();
        //获得登录用户（授权用户）
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Integer propertyId = appUser.getPropertyId();
        Property one = propertyService.getOne(propertyId);
        if (one.getRoleId() == 7) {
            propertyId = one.getParentId();
        }
        visitor.setIfVisitor(1);
        visitor.setStatus(0);
        visitor.setParentPropertyId(200);
        visitor.setPropertyId(200);
        faceManager.addVisitorByProperty(200, visitor);
        visitorService.save(visitor);
        return ResponseBase.success();
    }

}
