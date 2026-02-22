package com.ymft.face_server.controller;

import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.ApplicationCompanyRequest;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.service.ApplicationCompanyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhengyue
 * @data 2019-08-23 14:46
 */
@Api(tags="应用方管理")
@RestController
@RequestMapping("/application")
public class ApplicationCompanyController {

    @Autowired
    private ApplicationCompanyService applicationCompanyService;


    @ApiOperation(value = "新增应用方")
    @RequestMapping(method = RequestMethod.POST)
    public ResponseBase add(@RequestBody ApplicationCompanyRequest applicationCompanyRequest) {
        ApplicationCompany applicationCompany = new ApplicationCompany(applicationCompanyRequest);
        applicationCompanyService.addApplicationCompany(applicationCompany);
        return ResponseBase.success();
    }



}
