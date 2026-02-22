package com.ymkj.property.controller;

import com.ymkj.property.entity.app.AppUser;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.AppUserService;
import com.ymkj.property.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/25 9:48
 */
@Slf4j
@Api(tags = "B端成员管理")
@RestController
@RequestMapping("/memberMamager")
public class BmemberController {


    @Autowired
    private MemberService memberService;
    @Autowired
    private AppUserService appUserService;

    @ApiOperation(value = "获取member列表")
    @RequestMapping(value = "/getAllMember", method = RequestMethod.GET)
    public ResponseBase getAllMember(HttpServletRequest request,
                                     @RequestParam(required = false) Integer pageSize,
                                     @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");

        Pagination pagination = new Pagination(pageSize, current, 20);
        List<Member> byPropertyId1 = memberService.getByPropertyId(propertyId);
        List<Member> byPropertyId = memberService.getByPropertyId(propertyId, pagination);
        pagination.setTotal((long) byPropertyId1.size());
        PageResult<Member> pageResult = new PageResult<Member>(pagination, byPropertyId);
        return ResponseBase.success(pageResult);
    }

    /**
     * 修改成员信息
     *
     * @param member
     * @return
     */
    @ApiOperation(value = "修改成员信息")
    @RequestMapping(value = "/modify/{id}", method = RequestMethod.PUT)
    public ResponseBase update(HttpServletRequest request,
                               @PathVariable(value = "id") Integer id,
                               @RequestBody Member member) {
        Member oldMember = memberService.getOne(id);
        oldMember.setName(member.getName());
        oldMember.setPhoto(member.getPhoto());
        oldMember.setCardId(member.getCardId());
        oldMember.setFaceIds(member.getFaceIds());
        oldMember.setSex(member.getSex());
        oldMember.setIdCardPhoto(member.getIdCardPhoto());
        oldMember.setBeginTime(member.getBeginTime());
        oldMember.setEndTime(member.getEndTime());
        oldMember.setPhone(member.getPhone());
        oldMember.setJob(member.getJob());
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
     * TODO 相同人脸备份
     */
    /*
     @ApiOperation(value = "修改成员信息")
    @RequestMapping(value = "/modify/{id}", method = RequestMethod.PUT)
    public ResponseBase update(@PathVariable(value = "id") Integer id, @RequestBody Member member) {
        Member oldMember = memberService.getOne(id);
        oldMember.setName(member.getName());
        oldMember.setPhoto(member.getPhoto());
        oldMember.setSex(member.getSex());
        oldMember.setIdCardPhoto(member.getIdCardPhoto());
        oldMember.setBeginTime(member.getBeginTime());
        oldMember.setEndTime(member.getEndTime());
        oldMember.setCardId(member.getCardId());
        oldMember.setJob(member.getJob());
        oldMember.setIdCardPhoto(member.getIdCardPhoto());
        oldMember.setFaceMachineId(member.getFaceMachineId());

        //下发成功的人脸机
        StringBuffer faceIds = new StringBuffer();
        StringBuffer successFaceMachineIds = new StringBuffer();
        //下发失败的人脸机
        StringBuffer errorFaceIds = new StringBuffer();
        String[] split = member.getFaceIds().split(",");
        if (split.length != 0) {
            for (String s : split) {
                try {
                    ResponseBase save = memberService.save(oldMember);
                    if (save.getCode() == 200) {
                        faceIds.append(s);
                        faceIds.append(",");
                        successFaceMachineIds.append(save.getData());
                        successFaceMachineIds.append(",");
                    }
                } catch (MyException e) {
                    errorFaceIds.append(s);
                    errorFaceIds.append(",");
                }
            }
        }
        String newFaceIds = null;
        String newFaceMachineIds = null;
        String newErrorFaceIds = null;
        if (faceIds != null && faceIds.length() > 0) {
            newFaceIds = faceIds.substring(0, faceIds.length() - 1).toString();
            newFaceMachineIds = successFaceMachineIds.substring(0, successFaceMachineIds.length() - 1).toString();
            oldMember.setFaceMachineId(newFaceMachineIds);
            oldMember.setFaceIds(newFaceIds);
            memberService.saveOne(oldMember);
            //说明有成功的人脸机
            if (split.length == newFaceIds.split(",").length) {
                //如果下发成功的人脸机和选择的人脸机的数量相等
                return ResponseBase.success();
            } else {
                newErrorFaceIds = errorFaceIds.substring(0, errorFaceIds.length() - 1).toString();
                //拼接下发失败的人脸机
                ResponseBase responseBase = new ResponseBase();
                responseBase.setCode(201);
                responseBase.setMessage(newFaceIds.split(",").length + "个人脸机下发成功," + newErrorFaceIds.split(",").length + "个人脸机下发失败，请检查网络，重新下发;");
                return responseBase;
            }
        }
        return ResponseBase.expectationFailed("对不起，当下没有可用人脸机，请检查人脸机网络！");
    }
     */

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
     * 添加成员
     *
     * @return
     */
    @ApiOperation(value = "添加成员")
    @RequestMapping(value = "/addMember", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody Member member) throws MyException {
        HttpSession session = request.getSession();
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        AppUser appUser = appUserService.getByPropertyId(propertyId);
        if (appUser == null) {
            return ResponseBase.expectationFailed("请先在手机上绑定账号");
        }
        Member byPhone = memberService.getByPhone(member.getPhone());
        if (byPhone != null) {
            return ResponseBase.expectationFailed("重复手机号，请更换手机号");
        }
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
        newMember.setIdCardPhoto(member.getIdCardPhoto());
        try {
            memberService.save(newMember);
        } catch (MyException e) {
            return ResponseBase.expectationFailed(e.getMessage());
        }
        memberService.saveOne(newMember);
        return ResponseBase.success();
    }


}
