package com.ymkj.property.dao;

import com.ymkj.property.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 16:55
 */
public interface PersonManagerDao extends JpaRepository<Person, Integer>,JpaSpecificationExecutor<Person> {

    Person getById(Integer persionId);

    //@Query(value = "SELECT person from Person  person  WHERE person.phone = ?1 GROUP BY person.phone")
    Person getByPhone(String phone);

    List<Person> getByMemberId(Integer memberId);

    Person getByMemberIdAndPropertyId(Integer memberId,Integer propertyId);

    Person getByName(String name);
}
