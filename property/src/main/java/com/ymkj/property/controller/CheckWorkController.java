package com.ymkj.property.controller;

import com.ymkj.property.entity.CheckClass;
import com.ymkj.property.entity.CheckRules;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.CheckMemDetail;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.DateUtils;
import com.ymkj.property.utils.ExcllUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/24 14:32
 */
@Api(tags = "考勤管理")
@RestController
@RequestMapping("/checkwork")
@Slf4j
public class CheckWorkController {

    @Autowired
    private CheckRulesService checkRulesService;
    @Autowired
    private CheckClassService checkClassService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private CheckMemDetailService checkMemDetailService;
    @Autowired
    private ExcllUtil excllUtil;


    @ApiOperation(value = "考勤班次")
    @RequestMapping(value = "/getAllCheck", method = RequestMethod.GET)
    public ResponseBase getAllCheck(HttpServletRequest request,
                                    @RequestParam(required = false) Integer pageSize,
                                    @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<CheckClass> byUserIdOrderByIdDesc = checkClassService.getByPropertyId(propertyId, pagination);
        pagination.setTotal((long) byUserIdOrderByIdDesc.size());
        PageResult<CheckClass> pageResult = new PageResult<CheckClass>(pagination, byUserIdOrderByIdDesc);
        return ResponseBase.success(pageResult);
    }

    @ApiOperation(value = "新增考勤班次")
    @RequestMapping(value = "/addCheckClass", method = RequestMethod.POST)
    public ResponseBase addCheckClass(HttpServletRequest request,
                                      @RequestBody CheckClass checkClass) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        checkClass.setPropertyId(propertyId);
        CheckClass save = checkClassService.save(checkClass);
        return ResponseBase.success(save);
    }

    @ApiOperation(value = "编辑考勤班次")
    @RequestMapping(value = "editCheck", method = RequestMethod.POST)
    public ResponseBase editCheck(HttpServletRequest request,
                                  @RequestParam Integer checkId,
                                  @RequestParam(required = false) String checktitle,
                                  @RequestParam(required = false) String signOnTime,
                                  @RequestParam(required = false) String signOnBeginTime,
                                  @RequestParam(required = false) String signOnEndTime,
                                  @RequestParam(required = false) String signOutTime,
                                  @RequestParam(required = false) String signOutBeginTime,
                                  @RequestParam(required = false) String signOutEndTime) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        CheckClass checkClass = checkClassService.getById(checkId);
        checkClass.setSignOnTime(signOnTime);
        checkClass.setChecktitle(checktitle);
        checkClass.setSignOnBeginTime(signOnBeginTime);
        checkClass.setSignOnEndTime(signOnEndTime);
        checkClass.setSignOutTime(signOutTime);
        checkClass.setSignOutBeginTime(signOutBeginTime);
        checkClass.setSignOutEndTime(signOutEndTime);
        checkClassService.save(checkClass);
        return ResponseBase.success();
    }

    @ApiOperation(value = "删除考勤班次")
    @RequestMapping(value = "deleteCheck", method = RequestMethod.DELETE)
    public ResponseBase editCheck(HttpServletRequest request,
                                  @RequestParam Integer id) {
        checkClassService.delete(id);
        return ResponseBase.success();
    }

    @ApiOperation(value = "考勤规则")
    @RequestMapping(value = "/getCheckRules", method = RequestMethod.GET)
    public ResponseBase delet(HttpServletRequest request,
                              @RequestParam(required = false) Integer pageSize,
                              @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current, 20);
        List<CheckRules> byUserIdOrderByIdDesc = checkRulesService.getByPropertyId(propertyId, pagination);
        pagination.setTotal((long) byUserIdOrderByIdDesc.size());
        PageResult<CheckRules> pageResult = new PageResult<CheckRules>(pagination, byUserIdOrderByIdDesc);
        return ResponseBase.success(pageResult);
    }

    @ApiOperation(value = "新增考勤规则")
    @RequestMapping(value = "/addCheckRules", method = RequestMethod.POST)
    public ResponseBase delet(HttpServletRequest request,
                              @RequestBody CheckRules checkRules) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        checkRules.setPropertyId(propertyId);
        checkRulesService.save(checkRules);
        return ResponseBase.success();
    }

    @ApiOperation(value = "删除考勤规则")
    @RequestMapping(value = "/deleteCheckRules", method = RequestMethod.DELETE)
    public ResponseBase deleteCheckRules(HttpServletRequest request,
                                         @RequestParam Integer id) {
        checkRulesService.deleteById(id);
        return ResponseBase.success();
    }

    @ApiOperation(value = "编辑考勤规则")
    @RequestMapping(value = "/editCheckRules", method = RequestMethod.POST)
    public ResponseBase editCheckRules(HttpServletRequest request,
                                       @RequestParam Integer id,
                                       @RequestBody CheckRules checkRules) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        checkRules.setId(id);
        checkRules.setPropertyId(propertyId);
        checkRulesService.save(checkRules);
        return ResponseBase.success();
    }

    @ApiOperation(value = "添加考勤人员")
    @RequestMapping(value = "/addCheckMem", method = RequestMethod.POST)
    public ResponseBase addCheckMem(HttpServletRequest request,
                                    @RequestParam Integer type,
                                    @RequestParam String addList,
                                    @RequestParam Integer checkId) {
        //添加方式，1:按部门添加   2:按个人添加
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        CheckRules byId = checkRulesService.getById(checkId);
        String[] split = addList.split(",");
        if (type == 1) {
            //按照部门添加
            for (String s : split) {
                List<Member> byJob = memberService.getByJob(s);
                if (byJob.size() != 0) {
                    for (Member member : byJob) {
                        member.setIfNeedCheck(0);
                        member.setCheckRules(checkId);
                        member.setAddCheckDate(DateUtils.dateFormatCommonly(new Date()));
                        member.setCheckRuleName(byId.getChecktitle());
                        memberService.saveOne(member);
                    }
                }
            }
        } else if (type == 2) {
            for (String s : split) {
                Member one = memberService.getOne(Integer.valueOf(s));
                one.setIfNeedCheck(0);
                one.setCheckRules(checkId);
                one.setAddCheckDate(DateUtils.dateFormatCommonly(new Date()));
                one.setCheckRuleName(byId.getChecktitle());
                memberService.saveOne(one);
            }
        }
        return ResponseBase.success();
    }

    @ApiOperation(value = "删除考勤人员")
    @RequestMapping(value = "/deleteCheckMem", method = RequestMethod.DELETE)
    public ResponseBase deleteCheckMem(HttpServletRequest request,
                                       @RequestParam Integer id) {

        Member one = memberService.getOne(id);
        one.setIfNeedCheck(1);
        one.setCheckRules(null);
        memberService.saveOne(one);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return ResponseBase.success();
    }

    @ApiOperation(value = "获取考勤人员列表")
    @RequestMapping(value = "/getCheckMemList", method = RequestMethod.GET)
    public ResponseBase getCheckMemList(HttpServletRequest request,
                                        @RequestParam(required = false) Integer pageSize,
                                        @RequestParam(required = false) Integer current,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String job) {

        Pagination pagination = new Pagination(pageSize, current, 20);
        String ifAuth = null;
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (StringUtils.isEmpty(keyword)&&StringUtils.isEmpty(job)){
            //筛选条件为空，表示查询所有
            ifAuth = "0";
        }
//        Integer propertyId = 19;
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Page<Member> byPropertyId = memberService.getByPropertyId(propertyId, 0, keyword,keyword,job,ifAuth,pagination);
        pagination.setTotal(byPropertyId.getTotalElements());
        PageResult<Member> pageResult = new PageResult<Member>(pagination, byPropertyId.getContent());
        return ResponseBase.success(pageResult);
    }


    @ApiOperation(value = "考勤明细")
    @RequestMapping(value = "/detailCheckList", method = RequestMethod.GET)
    public ResponseBase detailCheckList(HttpServletRequest request,
                                        @RequestParam(required = false) String job,
                                        @RequestParam(required = false) String beginTime,
                                        @RequestParam(required = false) String endTime,
                                        @RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Integer pageSize,
                                        @RequestParam(required = false) Integer current) {

        //默认查询当天的
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current, 20);
        Page<CheckMemDetail> list = checkMemDetailService.findList(beginTime, endTime, job, keyword, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<CheckMemDetail> pageResult = new PageResult<CheckMemDetail>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    @ApiOperation(value = "下载考勤列表")
    @RequestMapping(value = "/downloadCheckDetail", method = RequestMethod.GET)
    public ResponseBase downloadCheckDetail(HttpServletRequest request,
                                            HttpServletResponse response,
                                            @RequestParam(required = false) String beginTime,
                                            @RequestParam(required = false) String endTime) throws IOException {
        //Integer propertyId = 19;
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(Integer.MAX_VALUE, 1, Integer.MAX_VALUE);
        Page<CheckMemDetail> list = checkMemDetailService.findList(beginTime, endTime, null, null, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<CheckMemDetail> pageResult = new PageResult<CheckMemDetail>(pagination, list.getContent());
        List<CheckMemDetail> list1 = pageResult.getList();
        String s = null;
        response.setContentType("application/x-download");
        String filedisplay = URLEncoder.encode("考勤明细.xlsx", "UTF-8");
        response.addHeader("Content-Disposition", "attachment;filename=" + filedisplay);
        OutputStream outputStream = response.getOutputStream();
        response.flushBuffer();
        excllUtil.outPutToAExcel(list1, outputStream);

        return ResponseBase.success();

    }

}
