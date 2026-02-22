package com.ymkj.property.app_controller;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.Blacklist;
import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.app.response.ApplyDetailedInfo;
import com.ymkj.property.entity.app.response.ApplyEasyInfo;
import com.ymkj.property.entity.request.PersonDoorApply;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.service.BlacklistService;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MemberService;
import com.ymkj.property.service.PersonApplyService;
import com.ymkj.property.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-05 18:06
 */
@Api(tags="APP门禁申请")
@RestController
@RequestMapping("/app/apply")
public class ApplyDoorController {
    @Autowired
    private MemberService memberService;
    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private BlacklistService blacklistService;
    @Autowired
    private FaceManager faceManager;

    /**
     * 申请门禁
     * @return
     */
    @ApiOperation(value = "申请门禁")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request,
                            @RequestBody PersonDoorApply apply) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");

        String cardId = memberService.findMyByUserId(appUser.getId()).getCardId();
        Blacklist byCardId = blacklistService.getByCardId(cardId);
        if (byCardId!=null){
            return ResponseBase.expectationFailed("黑名单用户");
        }
        String faceIds = apply.getFaceIds();
        Integer memberId = apply.getMemberId();
        if (StringUtils.isBlank(faceIds) || memberId == null) {
            return ResponseBase.expectationFailed("参数不能为空！");
        }
        List<String> namesByIds = null;
        List<String> positionByIds = null;
        try {
             namesByIds = faceMachineService.findNamesByIds(faceIds);
             positionByIds=faceMachineService.findPositions(faceIds);
        } catch (MyException e) {
            e.printStackTrace();
        }
        String faceNames = StringUtil.listToString(namesByIds);
        String positions = StringUtil.listToString(positionByIds);

        Member member = memberService.getOne(memberId);
        PersonApply personApply = new PersonApply(member, faceIds, faceNames,positions);
        personApplyService.addOrUpdate(personApply);
        return ResponseBase.success();
    }


    /**
     * 门禁申请列表
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "门禁申请列表")
    @RequestMapping(value = "/applyList", method = RequestMethod.GET)
    public ResponseBase getApplyList(HttpServletRequest request,
                                     @RequestParam(required = false) Integer pageSize,
                                     @RequestParam(required = false) Integer current) {
        HttpSession session = request.getSession();
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<ApplyEasyInfo> list = personApplyService.findListByUserId(appUser.getId(), pagination);
        pagination.setTotal((long) list.size());
        PageResult<ApplyEasyInfo> pageResult = new PageResult<ApplyEasyInfo>(pagination, list);
        return ResponseBase.success(pageResult);
    }

    /**
     * 获取门禁申请的详细信息
     * @param id
     * @return
     */
    @ApiOperation(value = "获取门禁申请的详细信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase getOnePersonApply(@PathVariable(value="id") Integer id) throws MyException {
        PersonApply personApply = personApplyService.getOneById(id);
        List<String> faceNames = faceMachineService.findNamesByIds(personApply.getFaceIds());
        ApplyDetailedInfo applyDetailedInfo = new ApplyDetailedInfo(personApply, faceNames);
        return ResponseBase.success(applyDetailedInfo);
    }

    /**
     * 分页查询所有的人脸机
     *
     * @param request   请求
     * @param pageSize 一页多少条
     * @param current  第几页
     * @return 人脸机列表的分页数据
     */
    @ApiOperation(value = "查询该物业下所有的门禁列表")
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam(required = false) Integer ifNeedSort
                            ) {
        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        if (ifNeedSort==null){
            //建立分页处理类
            Pagination pagination = new Pagination(pageSize, current, 20);
            String propertyId = request.getHeader("propertyId");
            List<FaceMachine> propertyIds = faceMachineService.getByPropertyId(Integer.parseInt(propertyId), pagination);
            pagination.setTotal((long) propertyIds.size());

            PageResult<FaceMachine> pageResult = new PageResult<FaceMachine>(pagination,propertyIds);
            return ResponseBase.success(pageResult);
        }else{
            //不需要分页
            List<FaceMachine> pageResult = faceMachineService.getPropertyId(appUser.getPropertyId());
            return ResponseBase.success(pageResult);
        }
    }


    /**
     * 根据条件获取人脸机列表
     * @param name
     * @param status
     * @param position
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取人脸机列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false)Integer ifNeedSort,
                             @RequestParam(required = false) String serialNumber,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer status,
                             @RequestParam(required = false) String position,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {

        HttpSession session = request.getSession();
        //从session中获取用户信息
        AppUser appUser = (AppUser) session.getAttribute("appUser");
        Pagination pagination = new Pagination(pageSize, current);
        if (ifNeedSort==null){
            //默认分页
            ifNeedSort=2;
        }
        Page<FaceMachine> list = faceMachineService.findList(serialNumber, name, status, position,appUser.getPropertyId(),ifNeedSort, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<FaceMachine> pageResult = new PageResult<FaceMachine>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 人脸机开闸
     * @return
     */
    @ApiOperation(value = "人脸机开闸")
    @RequestMapping(value = "/open", method = RequestMethod.POST)
    public ResponseBase open(@RequestBody String serialNumber) throws MyException {
        JSONObject json = JSONObject.parseObject(serialNumber);
        String faceSn = (String) json.get("serialNumber");
        try{
            faceManager.open(faceSn);
        }catch (Exception e){
            return ResponseBase.expectationFailed("");
        }
        return ResponseBase.success();
    }


}
