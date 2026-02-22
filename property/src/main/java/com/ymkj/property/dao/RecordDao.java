package com.ymkj.property.dao;

import com.ymkj.property.entity.Record;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 15:01
 */
public interface RecordDao extends JpaRepository<Record, Integer>,JpaSpecificationExecutor<Record> {

    List<Record> getByPropertyIdOrderByIdDesc(Integer propertyId);

    @Query(value = "SELECT * FROM record r WHERE DATEDIFF(r.create_at,NOW())=?1 and r.name=?2 ORDER BY id DESC",nativeQuery = true)
    List<Record> getByName(Integer data,String name);

    @Query(value = "SELECT DISTINCT property_id FROM record",nativeQuery = true)
    List<Integer> getAllPropertyId();

    @Query(value = "SELECT * FROM record r WHERE DATEDIFF(r.create_at,NOW())=?1 and r.propertyId=?2 and  r.direction = ?3  and r.name = ?4 and  ORDER BY id DESC",nativeQuery = true)
    List<Record> getByNameAndPropertyIdAndDirectionOrderByIdDesc(Integer data , Integer propertyId,String  direction,String name);

    @Query(value = "SELECT * FROM record r WHERE DATEDIFF(r.create_at,NOW())=?1 and r.propertyId=?2 ORDER BY id DESC",nativeQuery = true)
    List<Record> getByProperty(Integer data,Integer propertyId);


}
