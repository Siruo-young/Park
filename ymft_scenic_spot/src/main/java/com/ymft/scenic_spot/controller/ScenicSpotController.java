package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.scenic_spot.Park;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.scenic_spot.service.ScenicSpotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/scenic_spot")
@Api(tags = "景区API")
public class ScenicSpotController {

    @Autowired
    private ScenicSpotService scenicSpotService;

    //保存景区
    @ApiOperation(value = "景区新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody ScenicSpot scenicSpot) {
        //业务操作
        scenicSpotService.add(scenicSpot);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新景区

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "景区更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody ScenicSpot scenicSpot, @PathVariable(value = "id") Integer id) {
        //业务操作
        ScenicSpot one = scenicSpotService.findById(id);
        scenicSpot.setId(id);
        scenicSpot.setScenicSpotId(one.getScenicSpotId());
        scenicSpotService.update(scenicSpot);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除景区
    @ApiOperation(value = "根据id删除景区")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        scenicSpotService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询景区
    @ApiOperation(value = "根据id查询景区")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        ScenicSpot scenicSpot = scenicSpotService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(scenicSpot);
        return result;
    }

    //分页查询景区列表
    @ApiOperation(value = "分页查询景区列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) ScenicSpot scenicSpot, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<ScenicSpot> list = scenicSpotService.findSearch(scenicSpot, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<ScenicSpot> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }

    /**
     * 查询全部景点列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部景区")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<ScenicSpot> all = scenicSpotService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }


}
