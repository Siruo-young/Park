package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Park;
import com.ymft.domain.ticket.CTicket;
import com.ymft.domain.ticket.response.CTicketResult;
import com.ymft.scenic_spot.service.CTicketService;
import com.ymft.scenic_spot.service.ParkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/c_ticket")
@Api(tags = "景区票API")
public class CTicketController {

    @Autowired
    private CTicketService cTicketService;
    @Autowired
    private ParkService parkService;

    //保存景点票
    @ApiOperation(value = "景区票新增")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result save(@RequestBody CTicket cTicket) {
        //业务操作
        cTicketService.add(cTicket);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id更新景点票

    /**
     * 1.方法
     * 2.请求参数
     * 3.响应
     */
    @ApiOperation(value = "景区票修改")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Result update(@PathVariable(value = "id") Integer id, @RequestBody CTicket cTicket) {
        //业务操作
        cTicket.setId(id);
        cTicketService.update(cTicket);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id删除景点票
    @ApiOperation(value = "景区票删除(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        cTicketService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询景点票
    @ApiOperation(value = "景区票查询(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        CTicket cTicket = cTicketService.findById(id);
        CTicketResult cTicketResult = ticketTranResult(cTicket);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(cTicketResult);
        return result;
    }

    //查询全部景点票列表
    @ApiOperation(value = "景区票查询(all)")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll() {
        List<CTicket> list = cTicketService.findAll();
        List<CTicketResult> cTicketResults = ticketListTran(list);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(cTicketResults);
        return result;
    }

    //分页查询景区票列表
    @ApiOperation(value = "分页查询景区票列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result findAll(@RequestBody(required = false) CTicket cTicket, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<CTicket> list = cTicketService.findSearch(cTicket, pagination);
        pagination.setTotal(list.getTotalElements());
        List<CTicket> content = list.getContent();
        List<CTicketResult> cTicketResults = ticketListTran(content);
        PageResult<CTicketResult> pageResult = new PageResult<>(pagination, cTicketResults);
        return new Result(ResultCode.SUCCESS, pageResult);
    }

    public List<CTicketResult> ticketListTran(List<CTicket> tickets) {
        if (tickets == null) return null;
        List<CTicketResult> cTicketResults = new ArrayList<>();
        for (CTicket t : tickets) {
            CTicketResult cTicketResult = ticketTranResult(t);
            cTicketResults.add(cTicketResult);
        }
        return cTicketResults;
    }

    public CTicketResult ticketTranResult(CTicket cTicket) {
        CTicketResult cTicketResult = new CTicketResult();
        BeanUtils.copyProperties(cTicket, cTicketResult);
        String parkIds = cTicket.getParkIds();
        HashSet<Park> parks = new HashSet<>();
        if (!StringUtils.isEmpty(parkIds)) {
            String[] split = parkIds.split(",");
            for (String id : split) {
                Park park = parkService.findById(Integer.parseInt(id));
                parks.add(park);
            }
        }
        cTicketResult.setParkList(parks);
        return cTicketResult;
    }


}
