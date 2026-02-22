package com.ymkj.property.controller;

import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.login.User;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.service.UserService;
import com.ymkj.property.utils.MD5Utils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @Author: banban
 * @Date: 2019/10/8 11:00
 */
@Api(tags = "第三方管理")
@RestController
@RequestMapping("/thirdManage")
public class ThirdPlatController {

    @Autowired
    private PropertyService propertyService;
    @Autowired
    private UserService userService;
    @Autowired
    private FaceMachineService faceMachineService;

    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 新增第三方平台
     */
    @ApiOperation(value = "新增第三方平台或房东及公司")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase addPlate(HttpServletRequest request,
                                 @RequestBody Property property) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Integer userId = (Integer) request.getAttribute("userId");
        Property oldProperty = propertyService.findOneByPhoto(property.getPhone());
        User oldUser = userService.findByPhone(property.getPhone());
        if (oldProperty != null || oldUser != null) {
            return new ResponseBase(ResponseCode.CREATED, "此手机号已被注册，请更换手机号！");
        }
        property.setStatus(1);
        //设置父极id
        property.setParentId(propertyId);

        Property newProperty = propertyService.save(property);
        if (property.getRoleId() == 4 || property.getRoleId() == 5) {
            //如果是物业公司，新增企业或家庭的时候需要指定人脸机
            String[] serialNumberList = property.getSerialNumbers().split(",");
            for (String s : serialNumberList) {
                FaceMachine machine = faceMachineService.getFaceMachineBySerialNumber(s);
                String thirdProperty = machine.getThirdProperty();
                thirdProperty = thirdProperty + "," + newProperty.getId();
                machine.setThirdProperty(thirdProperty);
                faceMachineService.addOrUpdate(machine);
            }
        }
        User user = new User(property.getPhone(), DEFAULT_PASSWORD, newProperty.getRoleId(), newProperty.getId(), new Date());
        //设置user父极id
        user.setParentId(userId);
        user.setPassword(MD5Utils.getPassword(user));
        User save = userService.save(user);
        //更新property的userid
        Property property1 = propertyService.getOne(newProperty.getId());
        property1.setUserId(user.getId());
        propertyService.save(property1);
        return ResponseBase.success();
    }

    /**
     * 展示所有的第三方用户信息
     *
     * @param name
     * @param address
     * @param status
     * @param pageSize
     * @param current
     * @param roleId   跟页面绑定
     * @return
     */
    @ApiOperation(value = "展示所有的第三方用户信息")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) String address,
                             @RequestParam(required = false) Integer status,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam Integer roleId,
                             @RequestParam(required = false) String phone) {
        Integer parentId = (Integer) request.getAttribute("propertyId");
        Pagination pagination = new Pagination(pageSize, current);
        Page<Property> list = propertyService.findList(name, address, status, roleId, parentId, phone, null,pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Property> pageResult = new PageResult<Property>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 启用/停用 物业
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "启用/停用")
    @RequestMapping(value = "/operation", method = RequestMethod.PUT)
    public ResponseBase operation(@RequestParam Integer id, @RequestParam Integer status) {
        Property property = propertyService.getOne(id);
        property.setStatus(status);
        propertyService.save(property);
        return ResponseBase.success();
    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除")
    @RequestMapping(value = "/delete", method = RequestMethod.PUT)
    public ResponseBase delete(HttpServletRequest request, @RequestParam Integer id) {

        Property property = propertyService.getOne(id);
        User oneById = userService.findByPhone(property.getPhone());
        //property.setDeleted(-1);
        propertyService.delete(property);
        userService.delete(oneById);
        return ResponseBase.success();
    }


    /**
     * 修改物业信息
     *
     * @param id
     * @param name
     * @param address
     * @param phone
     * @return
     */
    @ApiOperation(value = "修改第三方信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseBase update(@PathVariable(value = "id") Integer id,
                               @RequestParam String name,
                               @RequestParam String area,
                               @RequestParam String address,
                               @RequestParam String phone,
                               @RequestParam Integer status,
                               @RequestParam(required = false) String faceIds,
                               @RequestParam String branchList,
                               @RequestParam(required = false) String totalBlock,
                               @RequestParam(required = false) String totalFloor,
                               @RequestParam(required = false) String headPhoto,
                               @RequestParam String dataPhoto,
                               @RequestParam String legalPerson,
                               @RequestParam String legalPerIdCard) {
        Property property = propertyService.getOne(id);
        String oldPhoto = property.getPhone();
        Set<String> temp = new HashSet<String>();  //用来存放数组a中的元素
        if (faceIds != null) {
            String[] oldSplit = property.getSerialNumbers().split(",");
            String[] newSplit = faceIds.split(",");
            //比较两个数组的不同
            Map<String, Set<String>> ids = getIds(oldSplit, newSplit);
            Set<String> addData = ids.get("addData");
            Set<String> reduceData = ids.get("reduceData");
            if (!addData.isEmpty()) {
                //增加的人脸机不为空
                for (String addDatum : addData) {
                    //根据人脸机序列号查询人脸机详情
                    FaceMachine bySerialNumber = faceMachineService.getBySerialNumber(addDatum);
                    //向该人脸机添加propertyId
                    String thirdProperty = bySerialNumber.getThirdProperty() + "," + id;
                    bySerialNumber.setThirdProperty(thirdProperty);
                    faceMachineService.save(bySerialNumber);
                }
            }
            if (!reduceData.isEmpty()) {
                //减少人脸机不为空
                for (String reduceDatum : reduceData) {
                    FaceMachine bySerialNumber = faceMachineService.getBySerialNumber(reduceDatum);
                    String s = bySerialNumber.getThirdProperty().replaceAll(id.toString(), "");
                    bySerialNumber.setThirdProperty(s);
                    faceMachineService.save(bySerialNumber);
                }
            }
        }
        property.setName(name);
        property.setArea(area);
        property.setHeadPhoto(headPhoto);
        property.setDataPhoto(dataPhoto);
        property.setLegalPerson(legalPerson);
        property.setAddress(address);
        property.setPhone(phone);
        property.setBranchList(branchList);
        property.setStatus(status);
        property.setSerialNumbers(faceIds);
        property.setLegalPerIdCard(legalPerIdCard);
        property.setTotalBlock(totalBlock);
        property.setTotalFloor(totalFloor);
        User byPhone = userService.findByPhone(oldPhoto);
        byPhone.setPhone(phone);
        userService.save(byPhone);
        propertyService.save(property);
        return ResponseBase.success();
    }

    public static Map<String, Set<String>> getIds(String[] oldData, String[] newData) {

        Set<String> same = new HashSet<String>();  //用来存放两个数组中相同的元素
        Set<String> different = new HashSet<String>();  //用来存放两个数组中不同的元素
        Set<String> temp = new HashSet<String>();  //用来存放数组a中的元素
        Set<String> addData = new HashSet<String>();  //用来存放新增的元素
        Set<String> reduceData = new HashSet<String>();  //用来存放减少的元素

        for (int i = 0; i < oldData.length; i++) {
            temp.add(oldData[i]);   //把数组a中的元素放到Set中，可以去除重复的元素
            reduceData.add(oldData[i]);
        }

        for (int j = 0; j < newData.length; j++) {
            //把数组b中的元素添加到temp中
            //如果temp中已存在相同的元素，则temp.add（b[j]）返回false
            if (!temp.add(newData[j])) {
                same.add(newData[j]);
                //删除相同的，留下的就是减少的人脸机id
                reduceData.remove(newData[j]);
            } else {
                addData.add(newData[j]);
                different.add(newData[j]);
            }
        }
        Map<String, Set<String>> map = new HashMap<>();
        map.put("same", same);
        map.put("different", different);
        map.put("addData", addData);
        map.put("reduceData", reduceData);
        return map;
    }

    public static void main(String[] arg) {
        String[] old = {"1", "2", "3", "4"};

        String[] newD = {"1", "2", "5", "6"};

        Map<String, Set<String>> ids = getIds(old, newD);
        Set<String> same = ids.get("same");
        for (String o : same) {
            System.out.println("相同的：" + o);
        }

        Set<String> diff = ids.get("different");
        for (String integer : diff) {
            System.out.println("不同的：" + integer);
        }

        Set<String> addData = ids.get("addData");
        for (String integer : addData) {
            System.out.println("增加的人脸机：" + integer);
        }

        Set<String> reduceData = ids.get("reduceData");
        for (String integer : reduceData) {
            System.out.println("减少的人脸机：" + integer);
        }

    }



}



