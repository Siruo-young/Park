package com.ymkj.property.dao;

import com.ymkj.property.entity.login.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhengyue
 * @data 2019-03-15 13:47
 */
public interface TokenDao extends JpaRepository<Token, Integer>,JpaSpecificationExecutor<Token> {

    Token findTopByTokenOrderByIdDesc(String token);

    Token findTopByOldTokenOrderByIdDesc(String oldToken);

    Token findTopByUsernameOrderByIdDesc(String username);

    @Transactional
    int deleteByUserId(Integer userId);

}
