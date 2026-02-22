package com.ymkj.property.controller;

import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.Visitor;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.service.RecordService;
import com.ymkj.property.service.VisitorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 14:34
 */
@Api(tags = "访客管理")
@RestController
@RequestMapping("/visitor")
public class VisitorController {
    @Autowired
    private VisitorService visitorService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private FaceManager faceManager;
    @Autowired
    private PropertyService propertyService;


    /**
     * 根据条件获取访客列表
     *
     * @param cardId
     * @param name
     * @param sex
     * @param phone
     * @param personId
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取访客列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String cardId,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer sex,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) Integer personId,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam(required = false) String startTime,
                             @RequestParam(required = false) String endTime) {

        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Property one = propertyService.getOne(propertyId);
        if (one.getRoleId() == 7) {
            propertyId = one.getParentId();
        }
        Pagination pagination = new Pagination(pageSize, current);
        Page<Visitor> list = visitorService.findList(startTime, endTime, cardId, name, sex, phone, personId, propertyId, null, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Visitor> pageResult = new PageResult<Visitor>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 查询访客详细信息
     *
     * @param cardId
     * @param name
     * @param sex
     * @param phone
     * @param personId
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取访客列表")
    @RequestMapping(value = "/getVisiter", method = RequestMethod.GET)
    public ResponseBase getVisiter(HttpServletRequest request,
                                   @RequestParam(required = false) String cardId,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) Integer sex,
                                   @RequestParam(required = false) String phone,
                                   @RequestParam(required = false) Integer personId,
                                   @RequestParam(required = false) Integer pageSize,
                                   @RequestParam(required = false) Integer current,
                                   @RequestParam(required = false) String startTime,
                                   @RequestParam(required = false) String endTime) {

        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Property one = propertyService.getOne(propertyId);
        if (one.getRoleId() == 7) {
            propertyId = one.getParentId();
        }
        Pagination pagination = new Pagination(pageSize, current);
        Page<Visitor> list = visitorService.findList(startTime, endTime, cardId, name, sex, phone, personId, null, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Visitor> pageResult = new PageResult<Visitor>(pagination, list.getContent());
        List<Visitor> list1 = pageResult.getList();
        List<Record> returnList = new ArrayList<>();
        for (Visitor visitor : list1) {
            //查询该访客的通行信息
            Page<Record> list2 = recordService.findList(startTime, endTime, cardId, visitor.getName(), sex, propertyId, pagination);
            pagination.setTotal(list2.getTotalElements());
            PageResult<Record> pageResult2 = new PageResult<Record>(pagination, list2.getContent());
            List<Record> list3 = pageResult2.getList();
            for (Record record : list3) {
                record.setVisitName(visitor.getVisiterName());
                returnList.add(record);
            }
        }
        pagination.setTotal(Long.valueOf(returnList.size()));
        PageResult<Record> pageResult1 = new PageResult<Record>(pagination, returnList);
        return ResponseBase.success(pageResult1);
    }




}
