package com.ymft.scenic_spot.controller;

import com.ymft.common.entity.Result;
import com.ymft.common.entity.ResultCode;
import com.ymft.common.exception.CommonException;
import com.ymft.common.utils.IdWorker;
import com.ymft.domain.common.PageResult;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Customer;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.domain.ticket.COrder;
import com.ymft.domain.ticket.CTicket;
import com.ymft.domain.ticket.response.COrderResult;
import com.ymft.scenic_spot.service.COrderService;
import com.ymft.scenic_spot.service.CTicketService;
import com.ymft.scenic_spot.service.CustomerService;
import com.ymft.scenic_spot.service.ScenicSpotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//解决跨域问题
@CrossOrigin
@RestController
@RequestMapping(value = "/c_order")
@Api(tags = "订单API")
public class COrderController {

    @Autowired
    private COrderService cOrderService;
    @Autowired
    private ScenicSpotService scenicSpotService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private CTicketService cTicketService;

    //保存景点票
    @ApiOperation(value = "创建订单")
    @RequestMapping(value = "", method = RequestMethod.POST)
    public Result add(@RequestParam String scenicSpotId,
                      @RequestParam Integer buyerId,
                      @RequestParam Integer ticketId,
                      @RequestParam(required = false) String customerIds) {

        COrder cOrder = new COrder();
        //景区信息
        ScenicSpot scenicSpot = scenicSpotService.findByScenicSpotId(scenicSpotId);
        cOrder.setScenicSpotId(scenicSpotId);
        if (scenicSpot != null) cOrder.setScenicSpotName(scenicSpot.getName());
        //购买人信息
        cOrder.setBuyerId(buyerId);
        Customer customer = customerService.findById(buyerId);
        if (customer != null) cOrder.setBuyerName(customer.getName());
        //购票信息
        cOrder.setTicketId(ticketId);
        CTicket ticket = cTicketService.findById(ticketId);
        if (ticket != null) cOrder.setTicketName(ticket.getName());
        Integer count = 1;
        cOrder.setCustomerIds(customerIds);
        //添加人数
        cOrder.setCount(count);
        //设置订单金额
        BigDecimal needMoney = ticket.getMoney().multiply(new BigDecimal(count));
        cOrder.setNeedmoney(needMoney);
        BigDecimal agiomoney = new BigDecimal(0);
        BigDecimal realMoney = needMoney.subtract(agiomoney);
        cOrder.setRealmoney(realMoney);
        cOrder.setAgiomoney(agiomoney);
        //设置支付状态
        cOrder.setPayStaus("待付");
        //设置创建时间
        cOrder.setCreateTime(new Date());
        //业务操作
        cOrderService.add(cOrder);
        return new Result(ResultCode.SUCCESS);
    }


    //根据id删除景点票
    @ApiOperation(value = "订单删除(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(value = "id") Integer id) {
        cOrderService.deleteById(id);
        return new Result(ResultCode.SUCCESS);
    }

    //根据id查询景点票
    @ApiOperation(value = "订单查询(ID)")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public Result findById(@PathVariable(value = "id") Integer id) throws CommonException {
        //throw new CommonException(ResultCode.UNAUTHORISE);
        COrder cOrder = cOrderService.findById(id);
        COrderResult cOrderResult = cOrderTran(cOrder);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(cOrderResult);
        return result;
    }

    //查询全部景点票列表
    @ApiOperation(value = "订单查询(all)")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public Result findAll(@RequestParam String scenicSpotId) {
        List<COrder> list = cOrderService.findAll(scenicSpotId);
        Result result = new Result(ResultCode.SUCCESS);
        result.setData(list);
        return result;
    }

    //分页查询订单列表
    @ApiOperation(value = "分页查询订单列表")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public Result findAll(@RequestBody(required = false) COrder cOrder, @RequestParam Integer pageSize, @RequestParam Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Page<COrder> list = cOrderService.findSearch(cOrder, pagination);
        pagination.setTotal(list.getTotalElements());
        List<COrder> content = list.getContent();
        List<COrderResult> cOrderResults = cOrderListTran(content);
        PageResult<COrderResult> pageResult = new PageResult<>(pagination, cOrderResults);
        return new Result(ResultCode.SUCCESS, pageResult);
    }

    public COrderResult cOrderTran(COrder cOrder) {
        COrderResult cOrderResult = new COrderResult();
        BeanUtils.copyProperties(cOrder, cOrderResult);
        String customerIds = cOrder.getCustomerIds();
        if (!StringUtils.isEmpty(customerIds)) {
            ArrayList<Customer> customers = new ArrayList<>();
            String[] split = customerIds.split(",");
            for (String id : split) {
                Customer customer = customerService.findById(Integer.parseInt(id));
                customers.add(customer);
            }
            cOrderResult.setCustomerList(customers);
        }
        return cOrderResult;
    }

    public List<COrderResult> cOrderListTran(List<COrder> cOrders) {
        if (cOrders == null) return null;
        ArrayList<COrderResult> cOrderResults = new ArrayList<>();
        for (COrder cOrder : cOrders) {
            COrderResult cOrderResult = cOrderTran(cOrder);
            cOrderResults.add(cOrderResult);
        }
        return cOrderResults;
    }


}
