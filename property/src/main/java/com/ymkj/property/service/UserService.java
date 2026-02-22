package com.ymkj.property.service;

import com.ymkj.property.dao.UserDao;
import com.ymkj.property.entity.Property;
import com.ymkj.property.entity.login.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.Id;
import java.util.Optional;

/**
 * @author zhengyue
 * @data 2019-03-15 13:42
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class UserService {
    @Autowired
    UserDao userDao;

    /**
     * 新增用户
     * @param user
     * @return
     */
    public User save(User user) {
        return userDao.save(user);
    }

    /**
     * 根据用户名查找用户
     * @param phone
     * @return
     */
    public User findByPhone(String phone) {
        return userDao.findTopByPhoneOrderByIdDesc(phone);
    }

    /**
     * 根据用户id 查询所属物业id
     * @param userId
     * @return
     */
    public Integer findPropertyIdById(Integer userId) {
        User user = userDao.findById(userId).get();
        if (user != null) {
            return user.getPropertyId();
        } else {
            return null;
        }
    }

    /**
     * 根据id 获取用户
     * @param userId
     * @return
     */
    public User findOneById(Integer userId) {
        return userDao.findById(userId).get();
    }

    public void delete(User user){
        userDao.delete(user);
    }

}
