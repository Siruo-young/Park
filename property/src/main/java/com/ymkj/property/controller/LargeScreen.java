package com.ymkj.property.controller;

import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.Visitor;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.AgeCountUtil;
import com.ymkj.property.utils.DateUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * @Author: lemon
 * @Date: 2020/2/21 9:06
 */
@Api(tags = "大屏相关接口")
@RestController
@RequestMapping("/largescreen")
@Slf4j
public class LargeScreen {

    @Autowired
    private MemberService memberService;
    @Autowired
    private FaceMachineService faceMachineService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private VisitorService visitorService;
    @Autowired
    private PropertyService propertyService;


    /**
     * 人行数据接口
     */
    @ApiOperation(value = "人行数据接口")
    @RequestMapping(value = "/getAllPerson", method = RequestMethod.GET)
    public ResponseBase getAllPerson(@RequestParam Integer propertyId) {
        //查询总人数s
        List<Member> allPerson = memberService.getByFatherPropertyId(propertyId);
        Map<String, Integer> returnMap = new HashMap<>();
        returnMap.put("allPersonNum", allPerson.size());
        //查询当前在社区的人数
        //1，判断当前小区的人脸机个数,如果一个小区只有一个人脸机，则不作统计
        //1.1 查询通行记录记录里面所有的小区
        List<Integer> allPropertyId = recordService.getAllPropertyId();
        //出去总人数
        Integer exitPerson = 0;
        //进来总人数
        Integer enterPerson = 0;
        //男性总人数
        Integer manUnm = 0;
        //女性总人数
        Integer wonmanUnm = 0;
        List<FaceMachine> propertyIds = faceMachineService.getPropertyId(propertyId);
        if (propertyIds.size() > 1) {
            //人脸机个数大于1则进行统计
            List<Member> man = memberService.getByFatherPropertyIdAndSex(propertyId, 0);
            manUnm += man.size();
            List<Member> woman = memberService.getByFatherPropertyIdAndSex(propertyId, 1);
            wonmanUnm += woman.size();
            List<Member> byFatherPropertyId = memberService.getByFatherPropertyId(propertyId);
            for (Member member : byFatherPropertyId) {
                //查询该物业下该人员进来的的详细通行记录
                List<Record> enter = recordService.getByNameAndPropertyIdAndDirectionOrderByIdDesc(-30, propertyId, "1", member.getName());
                //查询该物业下该人员出去的的详细通行记录
                List<Record> exit = recordService.getByNameAndPropertyIdAndDirectionOrderByIdDesc(-30, propertyId, "2", member.getName());
                if (enter.size() > exit.size()) {
                    //说明该人员进入次数大于出去次数，既该人员在小区
                    enterPerson += 1;
                } else {
                    //该人员已离开小区
                    exitPerson += 1;
                }
            }
        }
        //在小区的总人数
        returnMap.put("inProperty", enterPerson);
        //男性人数
        returnMap.put("manNum", manUnm);
        //女性人数
        returnMap.put("womanNum", wonmanUnm);
        return ResponseBase.success(returnMap);
    }

    /**
     * 年龄结构
     */
    @ApiOperation(value = "年龄结构")
    @RequestMapping(value = "/ageStructure", method = RequestMethod.GET)
    public ResponseBase ageStructure(@RequestParam Integer propertyId,
                                     @RequestParam Integer smallAge,
                                     @RequestParam(required = false) Integer largeAge) {

        List<Member> byFatherPropertyId = memberService.getByFatherPropertyId(propertyId);
        double totalPerson = byFatherPropertyId.size();
        double returnNum = 0;
        double percentage = returnNum / totalPerson;
        for (Member member : byFatherPropertyId) {
            try {
                int i = AgeCountUtil.IdNOToAge(member.getCardId());
                if (largeAge != null) {
                    if (smallAge < i && i < largeAge) {
                        returnNum += 1;
                    }
                } else {
                    if (smallAge < i) {
                        returnNum += 1;
                    }
                }
            } catch (Exception e) {
                log.info("该人员的身份证号有误，人员id：" + member.getId());
            }
        }
        return ResponseBase.success(percentage);
    }

    /**
     * 停留最久的人员接口和进出次数最多的人员名单
     */
    @ApiOperation(value = "停留最久的人员接口和进出次数最多的人员名单")
    @RequestMapping(value = "/abnormalPerson", method = RequestMethod.GET)
    public ResponseBase abnormalPerson(@RequestParam Integer propertyId) {
        //1，查询该小区所有进入次数大于出去次数的人员，既待在小区的人员
        List<Member> byFatherPropertyId = memberService.getByFatherPropertyId(propertyId);
        Map<String, String> map = new HashMap<>();
        List<Long> list = new ArrayList<>();
        List<Long> recordlist = new ArrayList<>();
        Map<String, String> recordmap = new HashMap<>();
        for (Member member : byFatherPropertyId) {
            //查询该物业下该人员进来的的详细通行记录
            List<Record> enter = recordService.getByNameAndPropertyIdAndDirectionOrderByIdDesc(-30, propertyId, "1", member.getName());
            recordlist.add(Long.valueOf(enter.size()));
            recordmap.put(String.valueOf(enter.size()), member.getName());
            //查询该物业下该人员出去的的详细通行记录
            List<Record> exit = recordService.getByNameAndPropertyIdAndDirectionOrderByIdDesc(-30, propertyId, "2", member.getName());
            if (enter.size() > exit.size()) {
                //说明该人员进入次数大于出去次数，既该人员在小区，获取该人员的最后进入时间
                Record record = enter.get(0);
                long time = record.getCreateAt().getTime();
                list.add(time);
                map.put(String.valueOf(time), member.getName());
            }
        }
        //2,判断时间最久的人员
        Long max = Collections.max(list);
        //获取时间最久的人员的名字
        String name = map.get(max + "");

        //判断通行次数最多的人员
        Long recordmax = Collections.max(recordlist);
        //获取名字
        String s = recordmap.get(recordmax + "");

        Map<String, String> returnResult = new HashMap<>();
        returnResult.put("stayLong", name);
        returnResult.put("recordMost", s);

        return ResponseBase.success(returnResult);
    }

    /**
     * 七日通行趋势
     */
    @ApiOperation(value = "七日通行趋势")
    @RequestMapping(value = "/sevenTrafficRecord", method = RequestMethod.GET)
    public ResponseBase sevenTrafficRecord(@RequestParam Integer propertyId) {
        Map<String, Integer> map = new HashMap<>();
        List<Visitor> one = visitorService.getByProperty(0, propertyId);
        map.put("one", one.size());
        List<Visitor> two = visitorService.getByProperty(-1, propertyId);
        map.put("two", two.size());
        List<Visitor> three = visitorService.getByProperty(-2, propertyId);
        map.put("three", three.size());
        List<Visitor> four = visitorService.getByProperty(-3, propertyId);
        map.put("four", four.size());
        List<Visitor> five = visitorService.getByProperty(-4, propertyId);
        map.put("five", five.size());
        List<Visitor> six = visitorService.getByProperty(-5, propertyId);
        map.put("six", six.size());
        List<Visitor> seven = visitorService.getByProperty(-6, propertyId);
        map.put("seven", seven.size());
        return ResponseBase.success(map);
    }

    /**
     * 七日访客趋势
     */
    @ApiOperation(value = "七日访客趋势")
    @RequestMapping(value = "/visitRecord", method = RequestMethod.GET)
    public ResponseBase visitRecord(@RequestParam Integer propertyId) {
        Map<String, Integer> map = new HashMap<>();
        List<Record> one = recordService.getByProperty(0, propertyId);
        map.put("one", one.size());
        List<Record> two = recordService.getByProperty(-1, propertyId);
        map.put("two", two.size());
        List<Record> three = recordService.getByProperty(-2, propertyId);
        map.put("three", three.size());
        List<Record> four = recordService.getByProperty(-3, propertyId);
        map.put("four", four.size());
        List<Record> five = recordService.getByProperty(-4, propertyId);
        map.put("five", five.size());
        List<Record> six = recordService.getByProperty(-5, propertyId);
        map.put("six", six.size());
        List<Record> seven = recordService.getByProperty(-6, propertyId);
        map.put("seven", seven.size());
        return ResponseBase.success(map);
    }

    //查询人员预警（最近到期日）
    @ApiOperation(value = "查询人员预警（最近到期日）")
    @RequestMapping(value = "/personWarn", method = RequestMethod.GET)
    public ResponseBase personWarn(@RequestParam Integer propertyId) {
        Date date = new Date();
        Map<String, Object> map = new HashMap<>();
        List<Member> byFatherPropertyId = memberService.getByFatherPropertyId(propertyId);
        for (Member member : byFatherPropertyId) {
            int i = DateUtils.caculateTotalTime(DateUtils.dateFormatCommonly(date), member.getEndTime().toString());
            if (i < 8) {
                map.put(member.getName(), i);
            }
        }
        return ResponseBase.success(map);
    }


    /**
     * 面积使用率
     *
     * @param propertyId
     * @return
     */
    @ApiOperation(value = "面积使用率")
    @RequestMapping(value = "/areaRate", method = RequestMethod.GET)
    public ResponseBase areaRate(@RequestParam Integer propertyId) {
        Property one = propertyService.getOne(propertyId);
        Map<String, Object> map = new HashMap<>();
        map.put("totalArea", one.getTotalArea());
        Integer usedArea = null;
        List<Property> byParentIdAndRoleId = propertyService.getByParentIdAndRoleId(propertyId, 4);
        for (Property property : byParentIdAndRoleId) {
            usedArea += Integer.valueOf(property.getTotalArea());
        }
        map.put("usedArea", usedArea);
        return ResponseBase.success(map);
    }


}
