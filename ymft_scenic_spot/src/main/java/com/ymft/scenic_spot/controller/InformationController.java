package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Information;
import com.ymft.scenic_spot.service.InformationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/information")
@Api(tags = "资讯API")
public class InformationController {

    @Autowired
    private InformationService informationService;

    //保存资讯
    @ApiOperation(value = "资讯新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Information information) {
        //业务操作
        informationService.add(information);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新资讯

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "资讯更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody Information information, @PathVariable(value = "id") Integer id) {
        //业务操作
        information.setId(id);
        informationService.update(information);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除资讯
    @ApiOperation(value = "根据id删除资讯")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        informationService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询资讯
    @ApiOperation(value = "根据id查询资讯")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Information information = informationService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(information);
        return result;
    }

    /**
     * 查询全部资讯列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部资讯")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<Information> all = informationService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询资讯列表
    @ApiOperation(value = "分页查询资讯列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) Information information, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Information> list = informationService.findSearch(information, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Information> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }

}
