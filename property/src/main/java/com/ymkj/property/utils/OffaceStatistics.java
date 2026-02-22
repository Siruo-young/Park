package com.ymkj.property.utils;

import com.ymkj.property.entity.CheckClass;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.CheckMemDetail;
import com.ymkj.property.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/31 13:23
 */
@Slf4j
@Component
@EnableScheduling
public class OffaceStatistics {

    /**
     * 每天统计每位员工的考勤
     */

    @Autowired
    private PropertyService propertyService;
    @Autowired
    private RecordService recordService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CheckClassService checkClassService;
    @Autowired
    private CheckMemDetailService checkMemDetailService;

    //@Scheduled(cron = "59 30 23 * * ?")
    public void statistics() {
        //获取所有的公司
        List<Property> all = propertyService.getByCheckWork(1);
        for (Property property : all) {
            if (property.getCheckWork() == 1) {
                //已经开启考勤，开始统计
                //1,查询该公司下所有需要考勤的员工
                List<Member> byPropertyId = memberService.getByPropertyIdAndIfNeedCheck(property.getId(), 0);
                for (Member member : byPropertyId) {
                    //2，查询需要考勤的员工的考勤详情
                    List<Record> byName = recordService.getByName(0, member.getName());
                    if (byName.size() == 0) {
                        continue;
                    }
                    //3,获取该员工对应考勤班次的信息
                    CheckClass byId = checkClassService.getById(member.getCheckClassId());
                    //如果打卡时间多于两次
                    //取第一次打卡时间
                    Record startRecord = byName.get(byName.size() - 1);
                    //7,计算考勤日期
                    String s = DateUtils.dateFormat(new Date());
                    Date date = DateUtils.stringToDateNomis(s);

                    if (byName.size() > 1) {
                        //当天打卡次数超过两次，判定为正常
                        //取最后一次打卡时间
                        Record endRecord = byName.get(0);
                        //4,计算迟到时长
                        long lateTime = 0;
                        long time = startRecord.getCreateAt().getTime();
                        String newSignOnEndTime = DateUtils.dateFormat(new Date()) + " " + byId.getSignOnEndTime();
                        long time1 = DateUtils.stringToDate(newSignOnEndTime).getTime();
                        long sumTime = time - time1;
                        if (sumTime > 0) {
                            lateTime = sumTime / 1000 / 60;
                        }
                        //5，计算早退时长
                        long leaveEarlyTime = 0;
                        String newSignOutBeginTime = DateUtils.dateFormat(new Date()) + " " + byId.getSignOutBeginTime();
                        long time2 = DateUtils.stringToDate(newSignOutBeginTime).getTime();
                        long time3 = endRecord.getCreateAt().getTime();
                        if (time3 < time2) {
                            leaveEarlyTime = (time3 - time2) / 1000 / 60;
                        }
                        //6,计算工作时长
                        long time4 = endRecord.getCreateAt().getTime() - startRecord.getCreateAt().getTime();
                        long time5 = time4 / 1000 / 60;

                        CheckMemDetail checkMemDetail = CheckMemDetail.
                                builder().
                                memberId(member.getId()).
                                propertyId(property.getId()).
                                name(member.getName()).
                                statisticsData(date).
                                checkRuleName(member.getCheckRuleName()).
                                checkClassName(byId.getChecktitle()).
                                onWorkTime(byId.getSignOnTime()).
                                endWorkTime(byId.getSignOutTime()).
                                signOnTime(startRecord.getCreateAt().toString()).
                                signEndTime(endRecord.getCreateAt().toString()).
                                lateTimeSec(String.valueOf(lateTime)).
                                leaveEarly(String.valueOf(leaveEarlyTime)).
                                workTime(String.valueOf(time5)).
                                checkStatus(1).
                                job(member.getJob()).
                                phone(member.getPhone()).
                                build();
                        checkMemDetailService.save(checkMemDetail);
                    } else {
                        //当天打卡时间小于等于一次，则判定为考勤异常
                        CheckMemDetail checkMemDetail = CheckMemDetail.
                                builder().
                                memberId(member.getId()).
                                propertyId(property.getId()).
                                name(member.getName()).
                                statisticsData(date).
                                checkRuleName(member.getCheckRuleName()).
                                checkClassName(byId.getChecktitle()).
                                onWorkTime(byId.getSignOnTime()).
                                endWorkTime(byId.getSignOutTime()).
                                signOnTime(startRecord.getCreateAt().toString()).
                                checkStatus(2).
                                job(member.getJob()).
                                phone(member.getPhone()).
                                build();
                        checkMemDetailService.save(checkMemDetail);
                    }
                }
            }
        }
    }
}
