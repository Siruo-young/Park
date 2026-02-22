package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.domain.ticket.Record;
import com.ymft.scenic_spot.service.RecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/record")
@Api(tags = "进出场记录API")
public class RecordController {

    @Autowired
    private RecordService recordService;

    //新增记录
    @ApiOperation(value = "记录新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Record record) {
        //业务操作
        recordService.add(record);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除景点票
    @ApiOperation(value = "进出场记录删除(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        recordService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询景点票
    @ApiOperation(value = "进出场记录查询(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Record record = recordService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(record);
        return result;
    }

    //查询全部景点票列表
    @ApiOperation(value = "进出场记录查询(all)")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<Record> list = recordService.findAll();
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(list);
        return result;
    }

    //分页查询进出场记录列表
    @ApiOperation(value = "分页查询进出场记录列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result findAll(@RequestBody(required = false) Record record, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Record> list = recordService.findSearch(record, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Record> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }

}
