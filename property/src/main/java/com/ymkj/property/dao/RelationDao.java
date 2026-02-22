package com.ymkj.property.dao;

import com.ymkj.property.entity.app.Relation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface RelationDao extends JpaRepository<Relation, Integer>,JpaSpecificationExecutor<Relation> {
}
