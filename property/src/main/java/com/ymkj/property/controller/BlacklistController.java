package com.ymkj.property.controller;

import com.netflix.ribbon.proxy.annotation.Http;
import com.ymkj.property.entity.Blacklist;
import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.Visitor;
import com.ymkj.property.entity.request.AddBlacklist;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.BlacklistService;
import com.ymkj.property.service.PersonManagerService;
import com.ymkj.property.service.RecordService;
import com.ymkj.property.service.VisitorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @author zhengyue
 * @data 2019-07-25 17:22
 */
@Api(tags="黑名单管理")
@RestController
@RequestMapping("/blacklist")
public class BlacklistController {
    @Autowired
    private BlacklistService blacklistService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private VisitorService visitorService;
    @Autowired
    private PersonManagerService personManagerService;

    /**
     * 根据条件查询黑名单列表
     * @param name
     * @param sex
     * @param cardId
     * @param phone
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件查询黑名单列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer sex,
                             @RequestParam(required = false) String cardId,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current);
        Page<Blacklist> list = blacklistService.findList(name, sex, cardId, phone, propertyId,pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Blacklist> pageResult = new PageResult<Blacklist>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 加入黑名单
     * @param request
     * @param addBlacklist
     * @return
     */
    @ApiOperation(value = "加入黑名单")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody AddBlacklist addBlacklist) throws MyException {
        Integer propertyId = (Integer) request.getAttribute("propertyId");

         String type = addBlacklist.getType();
        if ("record".equals(type)) {
            Record record = recordService.getRecordById(addBlacklist.getId());
            Blacklist blacklist = new Blacklist(record, addBlacklist);
            recordService.deleteById(record.getId());
            blacklistService.add(propertyId, blacklist);
        } else if ("visitor".equals(type)) {
            Visitor visitor = visitorService.getById(addBlacklist.getId());
            Blacklist blacklist = new Blacklist(visitor, addBlacklist);
            visitorService.deleteVisitorById(visitor.getId());
            blacklistService.add(propertyId, blacklist);
        } else if ("person".equals(type)) {
            Person person = personManagerService.getById(addBlacklist.getId());
            Blacklist blacklist = new Blacklist(person, addBlacklist);
            blacklist.setPropertyId(person.getPropertyId());
            personManagerService.deleteById(person.getId());

            blacklistService.add(propertyId, blacklist);
        }
        return ResponseBase.success();
    }

    /**
     * 取消黑名单
     * @param id
     * @return
     */
    @ApiOperation(value = "取消黑名单")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseBase delete(@PathVariable(value="id") Integer id) throws MyException {
        blacklistService.delete(id);
        return ResponseBase.success();
    }


}
