package com.ymkj.property.controller;

import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.PersonManagerService;
import com.ymkj.property.service.PropertyService;
import com.ymkj.property.utils.FileUtils;
import com.ymkj.property.utils.ReadExcelUtil;
import com.ymkj.property.utils.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 16:19
 */
@Api(tags="人员管理")
@RestController
@RequestMapping("/personManager")
public class PersonManagerController {

    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private PropertyService propertyService;



        /**
         * 添加人员信息
         * @return
         */
    @ApiOperation(value = "添加人员信息")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(HttpServletRequest request,@RequestBody Person person) throws MyException {
        if (person == null) {
            return ResponseBase.expectationFailed("人脸信息不可为空！");
        }
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        List<FaceMachine> propertyId1 = faceMachineService.getPropertyId(propertyId);
        StringBuffer stringBuffer = new StringBuffer();
        for (FaceMachine faceMachine : propertyId1) {
            stringBuffer.append(faceMachine.getId());
            stringBuffer.append(",");
        }
       String ids = stringBuffer.substring(0, stringBuffer.length() - 1);
        person.setFaceIds(ids);
        person.setPropertyId(propertyId);
        ResponseBase add = personManagerService.add(person);
        return add;
    }

    /**
     * 根据条件获取人脸机列表
     * @param name
     * @param sex
     * @param cardId
     * @param phone
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件查询人员列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer sex,
                             @RequestParam(required = false) String cardId,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current,
                             @RequestParam(required = false) Integer thirdProperty,
                             @RequestParam(required = false) String job) {
        Integer propertyId = null;
        if (thirdProperty==null){
            //查询物业员工
            propertyId = (Integer) request.getAttribute("propertyId");
        }else {
            //查询公司或家庭成员
            propertyId = thirdProperty;
        }
        Pagination pagination = new Pagination(pageSize, current);
        Page<Person> list = personManagerService.findList(name, sex, cardId, phone,propertyId, job,pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Person> pageResult = new PageResult<Person>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    /**
     * 删除通行人员
     * @param id
     * @return
     */
    @ApiOperation(value = "删除通行人员")
    @RequestMapping(value = "/deletePerson/{id}", method = RequestMethod.DELETE)
    public ResponseBase delete(@PathVariable(value="id") Integer id) throws MyException {
        personManagerService.deletePerson(id);
        return ResponseBase.success();
    }

    /**
     * 修改通行人员信息
     * @param person
     * @return
     */
    @ApiOperation(value = "修改通行人员信息")
    @RequestMapping(value = "/updatePerson/{id}", method = RequestMethod.PUT)
    public ResponseBase update(@PathVariable(value="id") Integer id, @RequestBody Person person) throws MyException {
        person.setId(id);
        try{
            personManagerService.update(person);
        }catch (Exception e){
            ResponseBase responseBase = new ResponseBase();
            responseBase.setCode(418);
            responseBase.setMessage("人脸机已掉线");
            return responseBase;
        }
        return ResponseBase.success();
    }


    /**
     * 获取单个通行人员信息
     * @param id
     * @return
     */
    @ApiOperation(value = "获取单个通行人员信息")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseBase get(@PathVariable(value="id") Integer id) {
        Person person = personManagerService.getOneById(id);
        return ResponseBase.success(person);
    }


    /**
     * 人脸图片批量上传
     * @return
     */
    @ApiOperation(value = "批量上传")
    @RequestMapping(value = "/batch", method = RequestMethod.POST)
    public ResponseBase batch(@RequestParam(value = "file") MultipartFile file) throws Exception {
        File myFile = FileUtils.multipartFileToFile(file);
        int countRow = ReadExcelUtil.getCountRow(myFile);
        int number = countRow / 1000;
        for (int i = 0; i < number; i++) {//每1000条 添加一次
            List<Person> list = ReadExcelUtil.readExcelInfo(myFile, i * 1000 + 1, (i + 1) * 1000);
            personManagerService.addList(list);
        }
        List<Person> list = ReadExcelUtil.readExcelInfo(myFile, number  * 1000 + 1, countRow);
        personManagerService.addList(list);
        return ResponseBase.success();
    }


}
