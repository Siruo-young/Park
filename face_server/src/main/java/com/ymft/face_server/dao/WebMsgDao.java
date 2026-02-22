package com.ymft.face_server.dao;

import com.ymft.face_server.entity.webscoket.WebMsg;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-03-15 13:47
 */
public interface WebMsgDao extends JpaRepository<WebMsg, Integer>,JpaSpecificationExecutor<WebMsg> {

    WebMsg  getByActionAndSerialNumberAndDataLikeOrderByIdDesc(String action,String serial,String data);

    @Modifying(clearAutomatically = true)
    @Query(value = "select new WebMsg (s.id,s.action,s.data,s.serialNumber,s.status,s.statusMsg,s.createTime)from WebMsg s where s.serialNumber=?1 and s.action=?2 and s.data like concat('%',?3,'%') order by s.id desc")
    List<WebMsg> getnewWebmsg(String serialNumber,String action,String data);

}
