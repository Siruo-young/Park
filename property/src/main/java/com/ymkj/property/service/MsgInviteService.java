package com.ymkj.property.service;

import com.ymkj.property.dao.MsgInviteDao;
import com.ymkj.property.entity.MsgInviteRecord;
import com.ymkj.property.entity.response.Pagination;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/10 15:07
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class MsgInviteService {

    @Autowired
    private MsgInviteDao msgInviteDao;

    public MsgInviteRecord save(MsgInviteRecord msgInviteRecord) {
        MsgInviteRecord save = msgInviteDao.save(msgInviteRecord);
        return save;
    }


    /**
     * 查询邀请记录
     * @param appUserId
     * @param pagination
     * @return
     */
    public List<MsgInviteRecord> getByAppUserId(Integer appUserId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return msgInviteDao.getByAppUserId(appUserId, pageable);
    }


}
