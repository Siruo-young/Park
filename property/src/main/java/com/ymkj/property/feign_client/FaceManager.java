package com.ymkj.property.feign_client;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.*;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.entity.response.ResponseCode;
import com.ymkj.property.exception.FaceException;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.service.FaceMachineService;
import com.ymkj.property.service.MemberService;
import com.ymkj.property.service.MyDoorService;
import com.ymkj.property.service.PersonManagerService;
import com.ymkj.property.utils.DateUtils;
import com.ymkj.property.utils.FaceNewSendUtil;
import com.ymkj.property.utils.StringUtil;
import com.ymkj.property.utils.faceUtil.HttpTool;
import com.ymkj.property.utils.faceUtil.MD5;
import com.ymkj.property.utils.faceUtil.Untils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author zhengyue
 * @data 2019-08-13 11:13
 */
@Slf4j
@Component
public class FaceManager {

    @Autowired
    private FaceMachineService faceMachineService;

    @Autowired
    private FaceConnection faceConnection;

    @Autowired
    private MyDoorService myDoorService;

    @Autowired
    private PersonManagerService personManagerService;

    @Autowired
    private MemberService memberService;
    @Autowired
    private FaceNewSendUtil faceNewSendUtil;
    //人脸机开发秘钥
    private static String key = "134a2673dddb4f0b902bf0d1a4039429";

    /**
     * 区分新旧人脸机
     */
    public Map<String, List<String>> differ(String faceMachines) {
        Map<String, List<String>> map = new HashMap<>();
        String[] split = faceMachines.split(",");
        //驰显人脸机
        List<String> oldList = new ArrayList<>();
        //新人脸机
        List<String> newList = new ArrayList<>();
        for (String s : split) {
            String result = faceConnection.getOldFaceMachine(s);
            if (result.equals("201")) {
                oldList.add(s);
            } else {
                newList.add(s);
            }
        }
        map.put("oldFaceMachine", oldList);
        map.put("newFaceMachine", newList);
        return map;
    }

    /**
     * 根据人员下发
     *
     * @param person
     * @return
     * @throws MyException
     */
    public ResponseBase addFace(Person person) throws MyException {
        List<Integer> list = StringUtil.stringsToList(person.getFaceIds(), ",");
        List<String> serialNumberList = faceMachineService.findSerialNumbersByIds(list);
        String serialNumbers = StringUtil.listToString(serialNumberList, ",");
        Map<String, List<String>> differ = differ(serialNumbers);
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        //下发成功的人脸机
        Integer success = 0;
        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                faceConnection.addFace(s, person.getName(), person.gainSexName(), person.getCardId(),
                        DateUtils.dateFormat(person.getBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(person.getEndTime(), "yyyy-MM-dd HH:mm:ss"), person.getPhoto(), 1, userId);
                success += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }

        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, person.getName(), person.gainSexName(), person.getCardId(),
                        DateUtils.dateFormat(person.getBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(person.getEndTime(), "yyyy-MM-dd HH:mm:ss"), person.getPhoto(), 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            success += 1;
        }
        if (success != 0) {
            return ResponseBase.success(userId);
        } else {
            throw new MyException(203, "人脸下发失败");
        }

    }


    /**
     * 下发法人或房东人脸
     */
    public ResponseBase addPropertyFace(Property propert) throws MyException {

        Map<String, List<String>> differ = differ(propert.getSerialNumbers());
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        //下发成功的人脸机
        Integer num = 0;

        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(s, propert.getLegalPerson(), propert.gainSexName(), propert.getCardId(),
                        "2019-10-11 23:59:00", "2100-10-11 23:59:00", propert.getHeadPhoto(), 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, propert.getLegalPerson(), propert.gainSexName(), propert.getCardId(),
                        "2019-10-11 23:59:00", "2100-10-11 23:59:00", propert.getHeadPhoto(), 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }
        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            throw new MyException(203, "人脸下发失败");
        }
    }

    /**
     * 根据人员下发
     *
     * @param propertyId
     * @param visitor
     * @return
     */
    public ResponseBase addVisitorByProperty(Integer propertyId, Visitor visitor) {
        List<FaceMachine> list = faceMachineService.findListByProperty(propertyId);
        StringBuffer serialNumbers = new StringBuffer();
        for (FaceMachine face : list) {
            serialNumbers.append(face.getSerialNumber());
            serialNumbers.append(",");
        }
        String substring = serialNumbers.substring(0, serialNumbers.length() - 1);
        Map<String, List<String>> differ = differ(substring);
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        //下发成功的人脸机
        Integer num = 0;

        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(s, visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), null, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }
        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            return ResponseBase.expectationFailed("人脸下发失败");
        }

    }

    /**
     * 根据人员下发
     *
     * @param propertyId
     * @param visitor
     * @return
     */
    public ResponseBase addVisitorByThirdProperty(Integer propertyId, Visitor visitor) {
        Integer pageSize = null;
        Integer current = null;
        Pagination pagination = new Pagination(pageSize, current);
        Page<FaceMachine> list = faceMachineService.findList(propertyId.toString(), pagination);
        StringBuffer serialNumbers = new StringBuffer();
        for (FaceMachine face : list) {
            serialNumbers.append(face.getSerialNumber());
            serialNumbers.append(",");
        }
        String substring = serialNumbers.substring(0, serialNumbers.length() - 1);
        Map<String, List<String>> differ = differ(substring);
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        //下发成功的人脸机
        Integer num = 0;

        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(s, visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }
        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            return ResponseBase.expectationFailed("人脸下发失败");
        }
    }

    /**
     * 添加黑名单
     * TODO 添加新人脸机
     *
     * @param propertyId
     * @param blacklist
     * @return
     * @throws MyException
     */
    public ResponseBase addBlacklistByProperty(Integer propertyId, Blacklist blacklist) throws MyException {
        String faceIds = blacklist.getFaceIds();
        String serialNumbers = "";
        if (StringUtils.isBlank(faceIds)) {
            List<FaceMachine> list = faceMachineService.findListByProperty(propertyId);
            StringBuffer serialNumberBuffer = new StringBuffer();
            for (FaceMachine face : list) {
                serialNumberBuffer.append(face.getSerialNumber());
                serialNumberBuffer.append(",");
            }
            serialNumbers = serialNumberBuffer.substring(0, serialNumbers.length() - 1);
        } else {
            List<Integer> list = StringUtil.stringsToList(faceIds, ",");
            List<String> stringList = faceMachineService.findSerialNumbersByIds(list);
            serialNumbers = StringUtil.listToString(stringList, ",");
        }
        return faceConnection.addFace(serialNumbers, blacklist.getName(), blacklist.gainSexName(), blacklist.getCardId(),
                "1970-01-01 00:00:00", "2100-12-30 23:59:59", blacklist.getPhoto(), 0, null);
    }

    /**
     * 根据人员下发
     *
     * @param memberId
     * @param visitor
     * @return
     */
    public ResponseBase addVisitorByMember(Integer memberId, Visitor visitor) {
//        List<MyDoor> list = myDoorService.findByMember(memberId);
//        StringBuffer serialNumbers = new StringBuffer();
//        for (MyDoor door : list) {
//            serialNumbers.append(door.getSerialNumber());
//            serialNumbers.append(",");
//        }
//        String substring = serialNumbers.substring(0, serialNumbers.length() - 1);
        //查询该用户所拥有的的门禁
        Member one = memberService.getOne(memberId);
        Map<String, List<String>> differ = differ(one.getFaceIds());
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        //下发成功的人脸机
        Integer num = 0;

        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(one.getFaceIds(), visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(one.getFaceIds(), visitor.getName(), visitor.gainSexName(), visitor.getCardId(),
                        DateUtils.dateFormat(visitor.getVisitBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(visitor.getVisitEndTime(), "yyyy-MM-dd HH:mm:ss"), visitor.getPhoto(), 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }
        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            return ResponseBase.expectationFailed("人脸下发失败");
        }
    }

    /**
     * 通用添加人脸
     *
     * @param faceIds
     * @param name
     * @param sexName
     * @param cardId
     * @param beginTime
     * @param endTime
     * @param photo
     * @return
     */
    public ResponseBase addFace(String faceIds, String name, String sexName, String cardId, String beginTime, String endTime, String photo) {

        Map<String, List<String>> differ = differ(faceIds);
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        //下发成功的人脸机
        Integer num = 0;
        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(s, name, sexName, cardId, beginTime, endTime, photo, 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机

        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, name, sexName, cardId, beginTime, endTime, photo, 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }

        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            return ResponseBase.expectationFailed("人脸下发失败");
        }
    }


    /**
     * 根据member添加人脸
     *
     * @param member
     * @return
     */
    public ResponseBase addByMember(Member member) {

        Map<String, List<String>> differ = differ(member.getFaceIds());
        List<String> oldFace = differ.get("oldFaceMachine");
        List<String> newFace = differ.get("newFaceMachine");
        //下发成功的人脸机
        Integer num = 0;
        String userId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        //说明是驰显人脸机
        for (String s : oldFace) {
            try {
                //说明是驰显人脸机
                faceConnection.addFace(s, member.getName(), member.gainSexName(), member.getCardId(),
                        DateUtils.dateFormat(member.getBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(member.getEndTime(), "yyyy-MM-dd HH:mm:ss"), member.getPhoto(), 1, userId);
                num += 1;
            } catch (Exception e) {
                log.info("下发人脸失败，失败人脸机编号");
            }
        }
        //下发新人脸机
        for (String s : newFace) {
            try {
                faceNewSendUtil.add(s, member.getName(), member.gainSexName(), member.getCardId(),
                        DateUtils.dateFormat(member.getBeginTime(), "yyyy-MM-dd HH:mm:ss"),
                        DateUtils.dateFormat(member.getEndTime(), "yyyy-MM-dd HH:mm:ss"), member.getPhoto(), 1, userId);
            } catch (FaceException e) {
                log.info("新人脸机添加人脸失败");
            }
            num += 1;
        }
        if (num != 0) {
            return ResponseBase.success(userId);
        } else {
            return ResponseBase.expectationFailed("人脸下发失败");
        }
    }

    /**
     * 获取人脸机状态
     *
     * @param serialNumber
     * @return
     */
    public int getFaceMachineStatus(String serialNumber) throws MyException {
        String result = faceConnection.getOldFaceMachine(serialNumber);
        if (result.equals("201")) {
            //驰显人脸机
            ResponseBase base = faceConnection.getStatus(serialNumber);
            if (base.getCode() == 200) {
                return 200;
            } else {
                throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "没有找到该人脸机，请先将人脸机联网。");
            }
        } else {
            return 200;
        }
    }

    /**
     * 删除人脸机中所有的人脸
     * TODO 添加新人脸机
     *
     * @param serialNumber
     * @return
     */
    public boolean deleteAllPerson(String serialNumber) throws MyException {
        ResponseBase base = faceConnection.deleteAll(serialNumber);
        if (base.getCode() == 200) {
            return true;
        } else {
            throw new MyException(ResponseCode.EXPECTATION_FAILED.code, "删除失败，请手动清除！");
        }
    }

    /**
     * 人脸机开闸
     * TODO 添加新人脸机
     *
     * @param serialNumber
     * @throws MyException
     */
    public void open(String serialNumber) throws MyException {
        faceConnection.open(serialNumber);
    }

    /**
     * 从很多人脸机中删除单个人脸
     * TODO 添加新人脸机
     *
     * @param serialNumbers
     * @param faceUserId
     */
    public void deleteOnePerson(String serialNumbers, String faceUserId) throws MyException {
        faceConnection.delete(serialNumbers, faceUserId);
    }
}
