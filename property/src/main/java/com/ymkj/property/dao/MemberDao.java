package com.ymkj.property.dao;

import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.app.response.Door;
import com.ymkj.property.entity.app.response.MemberResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface MemberDao extends JpaRepository<Member, Integer>, JpaSpecificationExecutor<Member> {

    @Query(value = "select new com.ymkj.property.entity.app.response.Door(md.id, fm.name, fm.position, md.beginTime, md.endTime)" +
            " from com.ymkj.property.entity.app.MyDoor md " +
            " join com.ymkj.property.entity.FaceMachine fm on md.serialNumber= fm.serialNumber where 1=1")
    List<Door> findListByMemberId(Integer memberId, Pageable pageable);

    @Query(value = "select new com.ymkj.property.entity.app.response.MemberResponse(m.id, m.name, m.photo, m.cardId, m.sex, m.phone,r.relation)" +
            " from com.ymkj.property.entity.app.Member m " +
            " join com.ymkj.property.entity.app.Relation r on m.related=r.id where m.userId=?1")
    List<MemberResponse> findAllByUserId(Integer userId);

    @Query(value = "select new com.ymkj.property.entity.app.response.MemberResponse(m.id, m.name, m.photo, m.cardId, m.sex, m.phone,r.relation)" +
            " from com.ymkj.property.entity.app.Member m " +
            " join com.ymkj.property.entity.app.Relation r on m.related=r.id where m.userId=?1")
    List<MemberResponse> findListByUserId(Integer userId, Pageable pageable);

    List<Member> getByFatherPropertyIdAndSex(Integer fatherPropertyId, Integer sex);

    Member findTopByUserIdAndAndRelated(Integer userId, Integer related);

    Member findByUserId(Integer userId);

    Member getByAppUserId(Integer appUserId);

    Member getByPhone(String phone);

    Member getByName(String name);

    Member getByPhoneAndRelatedAndPropertyId(String phone, Integer related, Integer propertyId);

    Member getByPhoneAndPropertyId(String phone, Integer property);

    @Query(value = "select m from com.ymkj.property.entity.app.AppUser u  join com.ymkj.property.entity.app.Member m on u.id = m.userId" +
            " where m.phone = ?1 and m.related = 1 and m.propertyId = ?2")
    Member getUserName(String phone, Integer propertyId);

    /**
     * 根据证件号码查询成员
     *
     * @param cardId
     * @return
     */
    Member getByCardId(String cardId);

    List<Member> getByUserId(Integer userId);

    List<Member> getByPropertyId(Integer propertyId, Pageable pageable);

    List<Member> getByPropertyIdAndIfNeedCheck(Integer propertyId, Integer ifNeedCheck);

    List<Member> getByJob(String job);

    List<Member> getByFatherPropertyId(Integer fatherPropertyId);



}
