package com.ymkj.property.controller;

import com.ymkj.property.entity.Elevator;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.ElevatorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @Author: jianshuai
 * @Date: 2020-02-26 13:49
 */
@Api(tags="梯控管理")
@RestController
@RequestMapping("/elevator")
public class ElevatorController {

    @Autowired
    private ElevatorService elevatorService;

    @ApiOperation(value = "添加梯控信息")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody Elevator elevator){
        if (elevator == null){
            return ResponseBase.expectationFailed("电梯信息不能为空");
        }
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        if (propertyId != null){
            elevator.setPropertyId(propertyId);
        }
        Elevator save = elevatorService.save(elevator);
        if (save == null){
            return ResponseBase.expectationFailed("电梯信息保存失败");
        }else {
            return ResponseBase.success(save);
        }
    }

    @ApiOperation(value = "电梯查看")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase get(@PathVariable(value = "id") Integer id) {
        //业务操作
        Elevator find = elevatorService.findById(id);
        if (find != null){
            return ResponseBase.success(find);
        }else {
            return ResponseBase.expectationFailed("电梯信息查看失败");
        }
    }

    @ApiOperation(value = "电梯更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseBase update(@RequestBody Elevator elevator, @PathVariable(value = "id") Integer id) {
        //业务操作
        Elevator update = elevatorService.update(id,elevator);
        if (update != null){
            return ResponseBase.success(update);
        }else {
            return ResponseBase.expectationFailed("电梯信息更新失败");
        }
    }

    @ApiOperation(value = "电梯删除")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseBase update(@PathVariable(value = "id") Integer id) {
        elevatorService.delete(id);
        return ResponseBase.success();
    }

    @ApiOperation(value = "分页查询电梯列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String sn,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer building,
                             @RequestParam(required = false) Integer number,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {

        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current);
        Page<Elevator> list = elevatorService.findList(sn, name, building, number, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Elevator> pageResult = new PageResult<>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }
}
