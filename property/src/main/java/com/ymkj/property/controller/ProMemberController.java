package com.ymkj.property.controller;

import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: lemon
 * @Date: 2020/1/6 13:32
 */
@Slf4j
@Api(tags = "B端成员管理")
@RestController
@RequestMapping("/propertyMember")
public class ProMemberController {

    @Autowired
    private MemberService memberService;
    @Autowired
    private FaceMachineService faceMachineService;


    /**
     * 添加成员
     *
     * @return
     */
    @ApiOperation(value = "添加成员")
    @RequestMapping(value = "/addMember", method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request,
                            @RequestBody Member member,
                            @RequestParam Integer propertyId) throws MyException {
        Member byPhone = memberService.getByPhone(member.getPhone());
        if (byPhone != null) {
            return ResponseBase.expectationFailed("重复手机号，请更换手机号");
        }
        Member newMember = new Member();
        newMember.setName(member.getName());
        newMember.setPhone(member.getPhone());
        newMember.setPropertyId(propertyId);
        newMember.setPhoto(member.getPhoto());
        newMember.setCardId(member.getCardId());
        newMember.setFaceIds(member.getFaceIds());
        newMember.setSex(member.getSex());
        newMember.setBeginTime(member.getBeginTime());
        newMember.setEndTime(member.getEndTime());
        newMember.setRelated(member.getRelated());
        newMember.setJob(member.getJob());
        try {
            memberService.save(newMember);
        } catch (MyException e) {
            return ResponseBase.expectationFailed(e.getMessage());
        }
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


}
