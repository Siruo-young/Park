package com.ymft.face_server.service;

import com.ymft.face_server.dao.FaceServiceDao;
import com.ymft.face_server.entity.ApplicationCompany;
import com.ymft.face_server.entity.face.FaceInfo;
import com.ymft.face_server.utils.AppPushUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhengyue
 * @data 2019-07-01 18:22
 */
@Slf4j
@Service
public class FaceService {
    @Autowired
    private FaceServiceDao faceServiceDao;
    @Autowired
    private ApplicationCompanyService applicationCompanyService;

    /**
     * 根据人脸机序列号查询人脸机信息
     *
     * @param serialNumber
     * @return
     */
    public FaceInfo getFaceInfo(String serialNumber) {
        return faceServiceDao.getBySerialNumber(serialNumber);
    }

    /**
     * 保存或者修改人脸机信息
     *
     * @param faceInfo
     */
    public void save(FaceInfo faceInfo) {
        if (faceInfo == null || StringUtils.isBlank(faceInfo.getSerialNumber())) {
            log.warn("传入的人脸机或者人脸机序号为空！");
            return;
        }
        faceInfo.setStatus(1);
        FaceInfo oldFaceInfo = faceServiceDao.getBySerialNumber(faceInfo.getSerialNumber());
        if (oldFaceInfo == null) {
            faceInfo.setAppId(0);
            faceServiceDao.save(faceInfo);
        } else if (!oldFaceInfo.equals(faceInfo)) {
            faceInfo.setId(oldFaceInfo.getId());
            faceInfo.setAppId(oldFaceInfo.getAppId());
            faceServiceDao.save(faceInfo);
        }
        if (faceInfo != null && faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
            ApplicationCompany company = applicationCompanyService.findById(faceInfo.getAppId());
            AppPushUtils.pushStatus(company, faceInfo);
        }
    }

    /**
     * 修改人脸机状态
     *
     * @param serialNumber
     * @param status
     */
    public void updateStatusBySerialNumber(String serialNumber, Integer status) {
        faceServiceDao.updateStatusBySerialNumber(serialNumber, status);
        FaceInfo faceInfo = faceServiceDao.getBySerialNumber(serialNumber);
        if (faceInfo != null && faceInfo.getAppId() != null && faceInfo.getAppId() != 0) {
            ApplicationCompany company = applicationCompanyService.findById(faceInfo.getAppId());
            AppPushUtils.pushStatus(company, faceInfo);
        }
    }

    /**
     * 更改人脸机的appId
     *
     * @param serialNumber
     * @param appId
     */
    public void updateAppIdBySerialNumber(String serialNumber, Integer appId) {
        faceServiceDao.updateAppIdBySerialNumber(serialNumber, appId);
    }


}
