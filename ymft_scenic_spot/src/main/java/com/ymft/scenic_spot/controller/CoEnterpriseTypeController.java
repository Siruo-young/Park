package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CoEnterpriseType;
import com.ymft.scenic_spot.service.CoEnterpriseTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/coEnterpriseType")
@Api(tags = "企业类型API")
public class CoEnterpriseTypeController {

    @Autowired
    private CoEnterpriseTypeService coEnterpriseTypeService;

    //保存企业类型
    @ApiOperation(value = "企业类型新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody CoEnterpriseType coEnterpriseType) {
        //业务操作
        coEnterpriseTypeService.add(coEnterpriseType);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新企业类型

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "企业类型更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody CoEnterpriseType coEnterpriseType, @PathVariable(value = "id") Integer id) {
        //业务操作
        coEnterpriseType.setId(id);
        coEnterpriseTypeService.update(coEnterpriseType);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除企业类型
    @ApiOperation(value = "根据id删除企业类型")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        coEnterpriseTypeService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询企业类型
    @ApiOperation(value = "根据id查询企业类型")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        CoEnterpriseType coEnterpriseType = coEnterpriseTypeService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(coEnterpriseType);
        return result;
    }

    /**
     * 查询全部企业类型列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部企业类型")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<CoEnterpriseType> all = coEnterpriseTypeService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询企业类型列表
    @ApiOperation(value = "分页查询企业类型列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) CoEnterpriseType coEnterpriseType, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<CoEnterpriseType> list = coEnterpriseTypeService.findSearch(coEnterpriseType, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<CoEnterpriseType> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }

}
