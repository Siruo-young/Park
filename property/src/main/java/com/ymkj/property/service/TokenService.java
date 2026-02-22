package com.ymkj.property.service;

import com.ymkj.property.dao.TokenDao;
import com.ymkj.property.entity.login.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhengyue
 * @data 2019-03-15 13:42
 */
@Service
public class TokenService {
    @Autowired
    TokenDao tokenDao;

    /**
     * 根据username 获取token值
     * @param username
     * @return
     */
    public Token findTokenByUsername(String username) {
        return tokenDao.findTopByUsernameOrderByIdDesc(username);
    }

    /**
     * 增加或修改token信息
     * @param token
     */
    public Token updateOrSave(Token token) {
        return tokenDao.save(token);
    }

    /**
     * 根据userId 删除token
     * @param userId
     */
    public void deleteTokenByUserId(Integer userId) {
        tokenDao.deleteByUserId(userId);
    }
}
