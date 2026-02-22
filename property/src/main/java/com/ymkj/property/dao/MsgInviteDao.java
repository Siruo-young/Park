package com.ymkj.property.dao;

import com.ymkj.property.entity.MsgInviteRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

/**
 * @Author: lemon
 * @Date: 2019/12/10 15:06
 */
public interface MsgInviteDao extends JpaRepository<MsgInviteRecord, Integer>, JpaSpecificationExecutor<MsgInviteRecord> {

    List<MsgInviteRecord> getByAppUserId(Integer appUserId,Pageable pageable);

}
