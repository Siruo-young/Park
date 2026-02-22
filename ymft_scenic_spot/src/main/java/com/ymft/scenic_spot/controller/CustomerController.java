package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Customer;
import com.ymft.scenic_spot.service.CustomerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/customer")
@Api(tags = "游客API")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    //保存游客
    @ApiOperation(value = "游客新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Customer customer) {
        //业务操作
        customerService.add(customer);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新游客

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "游客更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody Customer customer, @PathVariable(value = "id") Integer id) {
        //业务操作
        customer.setId(id);
        customerService.update(customer);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除游客
    @ApiOperation(value = "根据id删除游客")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        customerService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询游客
    @ApiOperation(value = "根据id查询游客")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Customer customer = customerService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(customer);
        return result;
    }

    /**
     * 查询全部游客列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部游客")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<Customer> all = customerService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询游客列表
    @ApiOperation(value = "分页查询游客列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) Customer customer, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Customer> list = customerService.findSearch(customer, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Customer> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }


}
