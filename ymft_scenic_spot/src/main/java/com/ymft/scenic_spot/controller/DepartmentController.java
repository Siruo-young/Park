package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Department;
import com.ymft.scenic_spot.service.DepartmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/department")
@Api(tags = "部门API")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    //保存部门
    @ApiOperation(value = "部门新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Department department) {
        //业务操作
        departmentService.add(department);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新部门

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "部门更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody Department department, @PathVariable(value = "id") Integer id) {
        //业务操作
        department.setId(id);
        departmentService.update(department);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除部门
    @ApiOperation(value = "根据id删除部门")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        departmentService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询部门
    @ApiOperation(value = "根据id查询部门")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Department department = departmentService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(department);
        return result;
    }

    /**
     * 查询全部部门列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部部门")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll(@RequestParam String scenicSpotId) {
        List<Department> all = departmentService.findAll(scenicSpotId);
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询部门列表
    @ApiOperation(value = "分页查询部门列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) Department department, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Department> list = departmentService.findSearch(department, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Department> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }


}
