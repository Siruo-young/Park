package com.ymkj.property.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceConnection;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.service.FaceMachineService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:11
 */
@Api(tags = "人脸机管理")
@RestController
@RequestMapping("/faceMachine")
@Slf4j
public class FaceMachineController {
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private FaceManager faceManager;
    @Autowired
    private FaceConnection faceConnection;
    //开发者应用ID
    @Value("${custom.newface.appid}")
    private String appid;
    //添加人脸机地址
    @Value("${custom.newface.addFaceMachine}")
    private String addFaceMachine;

    /**
     * 更新人脸机的状态
     *
     * @param serialNumber
     * @param status
     * @return
     */
    @RequestMapping(value = "/updateStatus", method = RequestMethod.POST)
    public ResponseBase updateStatus(@RequestParam String serialNumber, @RequestParam Integer status) {
        faceMachineService.updateStatusBySerialNumber(serialNumber, status);
        return ResponseBase.success();
    }

    /**
     * 添加人脸机
     *
     * @param faceMachine
     * @return
     */
    @ApiOperation(value = "新增人脸机")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request, @RequestBody FaceMachine faceMachine) throws MyException {

        FaceMachine oldFaceMachine = faceMachineService.getFaceMachineBySerialNumber(faceMachine.getSerialNumber());//查重
        Integer status = 0;
        //当前时间戳
        long currentTimeMillis = System.currentTimeMillis();
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        if (oldFaceMachine != null) {
            return ResponseBase.expectationFailed("此人脸机序列号已存在，请更换序列号，或在列表中更改对应信息");
        }

        //判断人脸机类型
        String oldFaceMachine1 = faceConnection.getOldFaceMachine(faceMachine.getSerialNumber());
        if (oldFaceMachine1.equals("201")) {
            try {
                status = faceManager.getFaceMachineStatus(faceMachine.getSerialNumber());
            } catch (Exception e) {
                ResponseBase responseBase = new ResponseBase();
                responseBase.setCode(ResponseCode.NOSUCKSERIAL.code);
                responseBase.setMessage(ResponseCode.NOSUCKSERIAL.reasonPhrase);
                return responseBase;
            }
            faceMachine.setStatus(status);
            faceMachine.setPropertyId(propertyId);
            FaceMachine save = faceMachineService.addOrUpdate(faceMachine);
            return ResponseBase.success();
        } else {
            faceMachine.setStatus(1);
            faceMachine.setPropertyId(propertyId);
            FaceMachine save = faceMachineService.addOrUpdate(faceMachine);
            return ResponseBase.success();
        }
    }


    /**
     * 获取单个人脸机信息
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "获取单个人脸机信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase get(@PathVariable(value = "id") Integer id) {
        FaceMachine faceMachine = faceMachineService.getOneById(id);
        return ResponseBase.success(faceMachine);
    }

    /**
     * 删除人脸机
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除人脸机")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseBase delete(@PathVariable(value = "id") Integer id, @RequestParam(required = false) Integer delAllPerson) throws MyException {
        if (delAllPerson != null && delAllPerson == 1) {
            FaceMachine faceMachine = faceMachineService.getOneById(id);
            faceManager.deleteAllPerson(faceMachine.getSerialNumber());
        }
        faceMachineService.delete(id);
        return ResponseBase.success();
    }

    /**
     * 修改人脸机信息
     *
     * @param id
     * @param serialNumber
     * @param name
     * @param position
     * @return
     */
    @ApiOperation(value = "修改人脸机信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseBase update(HttpServletRequest request,
                               @PathVariable(value = "id") Integer id,
                               @RequestParam String serialNumber,
                               @RequestParam String name,
                               @RequestParam String position) throws MyException {
        FaceMachine faceMachine = new FaceMachine();
        faceMachine.setId(id);
        faceMachine.setSerialNumber(serialNumber);
        faceMachine.setName(name);
        faceMachine.setPosition(position);
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        log.info("propertyId:" + propertyId);
        faceMachine.setPropertyId(propertyId);
        int status = faceManager.getFaceMachineStatus(faceMachine.getSerialNumber());
        faceMachine.setStatus(status);
        FaceMachine save = faceMachineService.addOrUpdate(faceMachine);
        return ResponseBase.success();
    }

    /**
     * 查询该物业下的公司或家庭的人脸机
     *
     * @return
     */
    @ApiOperation(value = "查询该物业下的公司或家庭的人脸机")
    @RequestMapping(value = "/getThirdPropertyProperty", method = RequestMethod.GET)
    public ResponseBase update(HttpServletRequest request, @RequestParam Integer thirdPropertyId) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        List<FaceMachine> property = faceMachineService.getByPropertyIdAndThirdProperty(propertyId, thirdPropertyId);
        return ResponseBase.success(property);
    }

    /**
     * 查询该物业下的公司或家庭的人脸机
     *
     * @return
     */
    @ApiOperation(value = "查询公司人脸机")
    @RequestMapping(value = "/getCompanyFaceManager", method = RequestMethod.GET)
    public ResponseBase getCompanyFaceMana(HttpServletRequest request,
                                           @RequestParam(required = false) Integer pageSize,
                                           @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");

        Pagination pagination = new Pagination(pageSize, current, Integer.MAX_VALUE);
        Page<FaceMachine> list = faceMachineService.findList(propertyId.toString(), null, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<FaceMachine> pageResult = new PageResult<FaceMachine>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 根据条件获取人脸机列表
     *
     * @param name
     * @param status
     * @param position
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取人脸机列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) Integer ifNeedSort,
                             @RequestParam(required = false) String serialNumber,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer status,
                             @RequestParam(required = false) String position,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {
        Pagination pagination = new Pagination(pageSize, current);
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        if (ifNeedSort == null) {
            //默认分页
            ifNeedSort = 2;
        }
        Page<FaceMachine> list = faceMachineService.findList(serialNumber, name, status, position, propertyId, ifNeedSort, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<FaceMachine> pageResult = new PageResult<FaceMachine>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 获取所有人脸机列表
     *
     * @return
     */
    @ApiOperation(value = "获取所有人脸机列表")
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public ResponseBase all() {
        List<FaceMachine> list = faceMachineService.findAll();
        return ResponseBase.success(list);
    }

    /**
     * 人脸机开闸
     *
     * @return
     */
    @ApiOperation(value = "人脸机开闸")
    @RequestMapping(value = "/open", method = RequestMethod.POST)
    public ResponseBase open(@RequestBody String serialNumber) throws MyException {
        JSONObject json = JSONObject.parseObject(serialNumber);
        String faceSn = (String) json.get("serialNumber");
        try {
            faceManager.open(faceSn);
        } catch (Exception e) {
            return ResponseBase.expectationFailed("");
        }
        return ResponseBase.success();
    }


}
