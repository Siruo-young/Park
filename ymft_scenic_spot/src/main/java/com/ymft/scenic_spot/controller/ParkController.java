package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.scenic_spot.Park;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.scenic_spot.service.ParkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/park")
@Api(tags = "景点管理API")
public class ParkController {

    @Autowired
    private ParkService parkService;

    /**
     * 新增景点
     *
     * @param park
     * @return
     */
    @ApiOperation(value = "添加景点")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Park park) {
        //业务操作
        parkService.addOrUpdate(park);
        return new Result(ResultCode.SUCCESS);
    }

    /**
     * 更新景点信息
     *
     * @param id
     * @param park
     * @return
     */
    @ApiOperation(value = "更新景点信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@PathVariable(value = "id") Integer id, @RequestBody Park park) {
        //业务操作
        park.setId(id);
        parkService.addOrUpdate(park);
        return new Result(ResultCode.SUCCESS);
    }

    /**
     * 根据id删除景点
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除景点")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        parkService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    /**
     * 根据id查询景点
     *
     * @param id
     * @return
     * @throws CommonException
     */
    @ApiOperation(value = "根据id查询景点")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Park park = parkService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(park);
        return result;
    }

    /**
     * 查询全部景点列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部景点列表")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll(@RequestParam String scenicSpotId) {
        //int i = 1/0;
        List<Park> list = parkService.findAll(scenicSpotId);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(list);
        return result;
    }

    /**
     * 分页查询
     *
     * @param park
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "条件分页查询")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody Park park, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Park> page = parkService.findAll(park, pagination);
        pagination.setTotal(page.getTotalElements());
        PageResult<Park> pageResult = new PageResult<>(pagination, page.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }


}
