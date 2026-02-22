package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Channel;
import com.ymft.scenic_spot.service.ChannelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/channel")
@Api(tags = "通道API")
public class ChannelController {

    @Autowired
    private ChannelService channelService;

    //保存通道
    @ApiOperation(value = "通道新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody Channel channel) {
        //业务操作
        channelService.add(channel);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新通道

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "通道更新")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@RequestBody Channel channel, @PathVariable(value = "id") Integer id) {
        //业务操作
        channel.setId(id);
        channelService.update(channel);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除通道
    @ApiOperation(value = "根据id删除通道")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        channelService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询通道
    @ApiOperation(value = "根据id查询通道")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        Channel channel = channelService.findById(id);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(channel);
        return result;
    }

    /**
     * 查询全部通道列表
     *
     * @return
     */
    @ApiOperation(value = "查询全部通道")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<Channel> all = channelService.findAll();
        return new Result(ResultCode.SUCCESS, all);
    }

    //分页查询通道列表
    @ApiOperation(value = "分页查询通道列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result list(@RequestBody(required = false) Channel channel, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<Channel> list = channelService.findSearch(channel, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Channel> pageResult = new PageResult<>(pagination, list.getContent());
        return new Result(ResultCode.SUCCESS, pageResult);
    }


}
