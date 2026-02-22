package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CoEnterprise;
import com.ymft.scenic_spot.service.CoEnterpriseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/coEnterprise")
@Api(tags = "合作企业API")
public class CoEnterpriseController {
    @Autowired
    private CoEnterpriseService coEnterpriseService;

    //保存合作企业
    @ApiOperation(value = "合作企业新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody CoEnterprise coEnterprise) {
        //业务操作
        coEnterpriseService.add(coEnterprise);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新合作企业

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "合作企业更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody CoEnterprise coEnterprise, @PathVariable(value = "id") Integer id) {
        //业务操作
        coEnterprise.setId(id);
        coEnterpriseService.update(coEnterprise);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除合作企业
    @ApiOperation(value = "根据id删除合作企业")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        coEnterpriseService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询合作企业
    @ApiOperation(value = "根据id查询合作企业")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        CoEnterprise coEnterprise = coEnterpriseService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(coEnterprise);
        return result;
    }

    /**
     * 查询全部合作企业列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部合作企业")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<CoEnterprise> all = coEnterpriseService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询合作企业列表
    @ApiOperation(value = "分页查询合作企业列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) CoEnterprise coEnterprise, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<CoEnterprise> list = coEnterpriseService.findSearch(coEnterprise, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<CoEnterprise> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }
}
