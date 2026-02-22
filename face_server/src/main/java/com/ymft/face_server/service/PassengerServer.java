package com.ymft.face_server.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ymft.face_server.dao.PassengerDao;
import com.ymft.face_server.entity.face.Passenger;
import com.ymft.face_server.entity.response.ResponseBase;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.webscoket.MsgType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-02 14:07
 */
@Slf4j
@Service
@Transactional
public class PassengerServer {

    @Autowired
    private PassengerDao passengerDao;
    @Autowired
    private WebMsgService webMsgService;

    /**
     * 人脸信息下发确认
     *
     * @param userId
     * @param result
     * @param msg
     */
    @Transactional
    public void passengerConfirm(String userId, boolean result, String msg) {
        if (result) {
            msg = "成功";
        }
        int i = passengerDao.updateStatusByUserId(userId, result, msg);
    }


    public void delete(Passenger passenger) {
        passengerDao.delete(passenger);
    }

    public Passenger getById(String userId) {
        return passengerDao.getByUserId(userId);
    }

    public void deleteByUserId(String userId) {
        passengerDao.deleteByUserId(userId);
    }

    /**
     * 保存信息
     *
     * @param serialNumbers
     * @param passenger
     */
    public ResponseBase savePassenger(String[] serialNumbers, Passenger passenger, String dataTime) throws FaceException {

        //拼接多字段
        List<String> listDateTime = new ArrayList<>();

        Passenger save = passengerDao.save(passenger);
        List<WebMsg> list = new ArrayList<WebMsg>(serialNumbers.length);
        List<Passenger> data = new ArrayList<Passenger>(1);
        data.add(save);
        for (String serialNumber : serialNumbers) {
            WebMsg webMsg = new WebMsg();
            webMsg.setAction(MsgType.add.name());
            webMsg.setStatus(0);
            String result = JSONArray.toJSONString(data);
            String passJson = null;
            if (dataTime != null) {
                String strip = StringUtils.strip(result, "[]");
                JSONObject jsonObject = JSONObject.parseObject(strip);
                String[] moreSplit = dataTime.split(";");
                List<String> moreList = new ArrayList<>();
                for (String s : moreSplit) {
                    moreList.add(s);
                }
                jsonObject.put("DateTime", moreList);
                List<String> reusltList = new ArrayList<>();
                reusltList.add(jsonObject.toJSONString());
                passJson = reusltList.toString();
            } else {
                passJson = result;
            }
            System.out.println("passjson:" + passJson);
            webMsg.setData(JSONArray.parseArray(passJson));
            webMsg.setSerialNumber(serialNumber);
            webMsg.setCreateTime(new Date());
            list.add(webMsg);
        }
        webMsgService.saveAndSendMsgAll(list);
        return passengerMsgConfirm(passenger.getUserId());
    }

    public static void main(String[] args) {

        //多字段
        String moreField = "{\"SDate\": \"2019-09-22 00:18:11\",\"EDate\": \"2019-10-22 00:18:11\"};{\"SDate\": \"2019-09-23 00:18:11\",\"EDate\": \"2019-10-23 00:18:11\"}";
        String[] moreSplit = moreField.split(";");
        List<String> moreList = new ArrayList<>();
        for (String s : moreSplit) {
            moreList.add(s);
        }
        System.out.println("多字段：" + moreList.toString());
        String bb = "[{\"CardID\":\"140702199610217078\",\"Name\":\"白鹏\",\"Photo\":\"http://zk1.f3322.net:8066/upload/2019-09/02/000222.jpg\",\"Sex\":\"man\",\"Type\":1,\"UserID\":\"685ff748-91fc-4796-ae0e-79f037be6d3c\",\"ValidityTime\":\"2019/09/23 00:00:00-2019/09/23 23:00:00\"}]";
        System.out.println("原始字符串：" + bb);
        String strip = StringUtils.strip(bb, "[]");
        JSONObject jsonObject = JSONObject.parseObject(strip);
        jsonObject.put("DateTime", moreList);
        System.out.println("拼接完成后：" + jsonObject);
        List<String> reusltList = new ArrayList<>();
        reusltList.add(jsonObject.toJSONString());
        System.out.println("完成后的json：" + reusltList.toString());

    }

    /**
     * 删除人脸信息
     *
     * @param userId
     * @param result
     * @param msg
     */
    public void deletePassenger(String userId, Boolean result, String msg) {
        if (result) {
            Passenger passenger = passengerDao.getByUserId(userId);
            passenger.setStatus(false);
            passenger.setMessage(msg);
        }
    }

    public Passenger findByUserId(String userId) {
        Passenger byUserId = passengerDao.findByUserId(userId);
        return byUserId;
    }

    /**
     * 查询消息回复
     *
     * @param userId
     * @return
     */
    public ResponseBase passengerMsgConfirm(String userId) {
        ResponseBase base = ResponseBase.expectationFailed("人脸机已掉线！");
        int count = 0;
        Passenger newPassenger;
        while (count <= 20) {
            count++;
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            newPassenger = passengerDao.findByUserId(userId);
            if (newPassenger != null && newPassenger.getMessage() != null && newPassenger.getMessage().length() != 0) {
                if (newPassenger.getMessage().equals("成功")) {
                    base = ResponseBase.success(userId);
                } else {
                    base = ResponseBase.expectationFailed(newPassenger.getMessage());
                }
                break;
            }
        }
        return base;
    }

}
