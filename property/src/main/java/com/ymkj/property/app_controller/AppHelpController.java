package com.ymkj.property.app_controller;

import com.ymkj.property.entity.HelpRecord;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.HelpRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/5 14:23
 */
@Slf4j
@Api(tags = "帮助中心")
@RestController
@RequestMapping("/app/help")
public class AppHelpController {


    @Autowired
    private HelpRecordService helpRecordService;

    /**
     * 查询所有的帮助列表
     * @return
     */
    @ApiOperation(value = "查询所有的帮助列表")
    @RequestMapping(value = "/getAllhelpList", method = RequestMethod.DELETE)
    public ResponseBase getAllhelpList() {
        List<HelpRecord> allHelp = helpRecordService.getAll();
        return ResponseBase.success(allHelp);
    }


    /**
     * 根据id查询帮助信息
     * @return
     */
    @ApiOperation(value = "根据id查询帮助信息")
    @RequestMapping(value = "/getOnehelp", method = RequestMethod.DELETE)
    public ResponseBase getOnehelp(@RequestParam Integer id) {
        HelpRecord byId = helpRecordService.getById(id);
        return ResponseBase.success(byId);
    }




}
