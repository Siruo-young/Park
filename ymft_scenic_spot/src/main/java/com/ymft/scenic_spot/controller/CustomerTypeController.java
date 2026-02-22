package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.CustomerType;
import com.ymft.scenic_spot.service.CustomerTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/customerType")
@Api(tags = "游客类型API")
public class CustomerTypeController {

    @Autowired
    private CustomerTypeService customerTypeService;

    //保存游客类型
    @ApiOperation(value = "游客类型新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody CustomerType customerType) {
        //业务操作
        customerTypeService.add(customerType);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新游客类型

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "游客类型更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody CustomerType customerType, @PathVariable(value = "id") Integer id) {
        //业务操作
        customerType.setId(id);
        customerTypeService.update(customerType);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除游客类型
    @ApiOperation(value = "根据id删除游客类型")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        customerTypeService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询游客类型
    @ApiOperation(value = "根据id查询游客类型")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        CustomerType customerType = customerTypeService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(customerType);
        return result;
    }

    /**
     * 查询全部游客类型列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部游客类型")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<CustomerType> all = customerTypeService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询游客类型列表
    @ApiOperation(value = "分页查询游客类型列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) CustomerType customerType, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<CustomerType> list = customerTypeService.findSearch(customerType, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<CustomerType> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }


}
