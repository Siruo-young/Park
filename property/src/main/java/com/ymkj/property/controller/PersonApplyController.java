package com.ymkj.property.controller;

import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.PersonApply;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MyDoorService;
import com.ymkj.property.service.PersonApplyService;
import com.ymkj.property.service.PersonManagerService;
import com.ymkj.property.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 10:14
 */
@Slf4j
@Api(tags = "人员申请")
@RestController
@RequestMapping("/personApply")
public class PersonApplyController {

    @Autowired
    private PersonApplyService personApplyService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private MyDoorService myDoorService;

    /**
     * 根据条件获取人员申请列表
     *
     * @param phone
     * @param name
     * @param status
     * @param cardId
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取人员申请列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer status,
                             @RequestParam(required = false) String cardId,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {

        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current);
        Page<PersonApply> list = personApplyService.findList(phone, name, status, cardId, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<PersonApply> pageResult = new PageResult<PersonApply>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 审批
     *
     * @param id
     * @param status
     * @param reason
     * @return
     */
    @ApiOperation(value = "审批")
    @RequestMapping(value = "/check", method = RequestMethod.GET)
    public ResponseBase check(HttpServletRequest request,
                              @RequestParam Integer id,
                              @RequestParam Integer status,
                              @RequestParam(required = false) String beginTime,
                              @RequestParam(required = false) String endTime,
                              @RequestParam(required = false) String reason) throws MyException {
        Integer propertyId = (Integer) request.getAttribute("propertyId");

        PersonApply personApply = personApplyService.getPersonApplyById(id);
        //查询该用户是否在该物业下是否已经申请过门禁
        Person byMemberIdAndPropertyId = personManagerService.getByMemberIdAndPropertyId(personApply.getMemberId(), propertyId);
        List<String> faceNamesList = faceMachineService.findNamesByIds(personApply.getFaceIds());
        String faceNames = StringUtil.listToString(faceNamesList);
        if (personApply == null) {
            return ResponseBase.expectationFailed("传入参数错误");
        }
        personApply.setStatus(status);
        if (status == 1) {
            //为空则插入，不为空，则更新
            if (byMemberIdAndPropertyId != null) {
                //不为空则更新人脸机信息
                personApply.setFaceIds(byMemberIdAndPropertyId.getFaceIds() + "," + personApply.getFaceIds());
                personApply.setFacePositions(byMemberIdAndPropertyId.getFacePositions() + "," + personApply.getFacePositions());
                personApply.setFaceNames(byMemberIdAndPropertyId.getFaceMachineNames() + "," + personApply.getFaceNames());
                personManagerService.deleteByPerson(byMemberIdAndPropertyId);
            }
            Person person = new Person(personApply, beginTime, endTime, faceNames);
            try {
                personManagerService.add(person);
            } catch (MyException e) {
                System.out.println(e.getMessage());
                return ResponseBase.expectationFailed(e.getMessage());
            }

        } else {
            personApply.setReason(reason);
        }
        PersonApply apply = personApplyService.addOrUpdate(personApply);
        return ResponseBase.success();
    }

    @RequestMapping(value = "/getPhoto", method = RequestMethod.GET)
    public String getPhoto(@RequestParam(value = "name") String name) {
        PersonApply byName = personApplyService.getByName(name);
        return byName.getPhoto();
    }


}
