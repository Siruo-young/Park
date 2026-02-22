package com.ymkj.property.dao;

import com.ymkj.property.entity.Visitor;
import com.ymkj.property.entity.response.AuthorizList;
import com.ymkj.property.entity.response.RecordDetail;
import com.ymkj.property.entity.response.VisitList;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 15:01
 */
public interface VisitorDao extends JpaRepository<Visitor, Integer>, JpaSpecificationExecutor<Visitor> {

    Visitor findByUserIdAndId(Integer userId, Integer id);


    @Query(value = "select new com.ymkj.property.entity.response.VisitList(md.name, md.photo,md.id,md.visitReason,md.status)" +
            " from com.ymkj.property.entity.Visitor md  where md.userId=?1 order by id DESC")
    List<VisitList> getByUserIdOrderByIdDesc(Integer userId, Pageable pageable);


    Visitor getById(Integer visitId);

    @Query(value = "select new com.ymkj.property.entity.response.AuthorizList(vi.photo,vi.name,vi.phone,vi.createAt,us.nickname,vi.id) " +
            "from com.ymkj.property.entity.Visitor vi " +
            "join com.ymkj.property.entity.Authorize au on vi.id = au.visiterId " +
            "join  com.ymkj.property.entity.app.AppUser us on vi.userId = us.id where  au.authorizeId = ?1")
    List<AuthorizList> getAuthorizeList(Integer authorityId, Pageable pageable);


    @Query(value = "select new com.ymkj.property.entity.response.RecordDetail(vi.name,vi.phone,re.createAt,re.recordAddress,vi.photo) " +
            " from com.ymkj.property.entity.Visitor vi " +
            " join com.ymkj.property.entity.Record re on vi.id = re.visitId  where  vi.userId = ?1")
    List<RecordDetail> getRecordDetail(Integer userId, Pageable pageable);

    @Query(value = "select new com.ymkj.property.entity.response.RecordDetail(re.name,re.phone,re.createAt,re.recordAddress,re.photo) " +
            " from com.ymkj.property.entity.Record re  where  re.thirdPropertyId = ?1")
    List<RecordDetail> getRecordList(Integer propertyId, Pageable pageable);

    @Query(value = "select visitor from Visitor visitor where visitor.cardId = ?1 group by visitor.cardId")
    Visitor getPhone(String cardId);


    @Query(value = "SELECT * FROM visitor v WHERE DATEDIFF(v.create_at,NOW())=?1 and v.parent_property_id=?2 ORDER BY id DESC",nativeQuery = true)
    List<Visitor> getByProperty(Integer data,Integer propertyId);

    @Query(value = "SELECT * from visitor WHERE `name` = ?1 LIMIT 1",nativeQuery = true)
    Visitor getByName(String name);





}

