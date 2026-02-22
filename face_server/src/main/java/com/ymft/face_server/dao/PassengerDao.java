package com.ymft.face_server.dao;

import com.ymft.face_server.entity.face.Passenger;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-02 14:08
 */
public interface PassengerDao extends JpaRepository<Passenger, Integer>,JpaSpecificationExecutor<Passenger> {

    //@Modifying(clearAutomatically = true)
    @Modifying
    @Query("update Passenger p set p.status=?2,p.message=?3 where p.userId=?1")
    int updateStatusByUserId(String userId, Boolean status, String message);

    List<Passenger> getAllByIdIn(List<Integer> ids);

    Passenger getByUserId(String userId);

    void deleteByUserId(String userId);

    @Query("select new Passenger (p.id,p.userId,p.name,p.sex,p.cardId,p.type,p.validityTime,p.photo,p.status,p.message) from Passenger p where p.userId=?1")
    Passenger findByUserId(String userId);

}
