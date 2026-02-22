package com.ymkj.property.service;

import com.ymkj.property.dao.AppUserDao;
import com.ymkj.property.entity.app.AppUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-15 17:48
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class AppUserService {
    @Autowired
    private AppUserDao appUserDao;

    /**
     * 添加或修改人员基本信息
     *
     * @param appUser
     * @return
     */
    public AppUser addOrUpdate(AppUser appUser) {
        if (appUser.getId() == null) {
            AppUser oldAppUser = findOneByOpenId(appUser.getOpenid());
            if (oldAppUser != null) {
                appUser.setId(oldAppUser.getId());
            }
        }
        return appUserDao.save(appUser);
    }

    public AppUser save(AppUser appUser) {
        return appUserDao.save(appUser);
    }

    public void delete(AppUser appUser) {
        appUserDao.delete(appUser);
    }

    /**
     * 根据id删除
     */
    public void deleteById(Integer appUserId){
        appUserDao.deleteById(appUserId);
    }

    /**
     * 根据openId 获取用户信息
     *
     * @param openId
     * @return
     */
    public AppUser findOneByOpenId(String openId) {
        return appUserDao.findByOpenid(openId);
    }


    /**
     * 根据用户id查询该用户信息
     *
     * @param userId 用户id
     * @return
     */
    public AppUser getById(Integer userId) {
        return appUserDao.getById(userId);
    }


    /**
     * 根据openId和物业id查询用户信息
     *
     * @param openId
     * @param propertyId
     * @return
     */
    public AppUser getByOpenidAndPropertyId(String openId, Integer propertyId) {
        return appUserDao.getByOpenidAndPropertyId(openId, propertyId);
    }

    /**
     * 新增一条用户信息记录
     *
     * @param appUser
     * @return
     */
    public AppUser saveAppUser(AppUser appUser) {
        return appUserDao.save(appUser);
    }

    /**
     * 根据openId查询不重复的用户信息
     *
     * @param openId
     * @return
     */
    public AppUser getUserByOpenid(String openId) {
        return appUserDao.getUserByOpenid(openId);
    }

    public AppUser getByPropertyId(List<Integer> propertyIds, String openId) {
        return appUserDao.getByPropertyId(propertyIds, openId);
    }

    public List<AppUser> getByOpenid(String openId) {
        return appUserDao.getByOpenid(openId);
    }

    public AppUser getByPropertyId(Integer propertyId) {
        return appUserDao.getByPropertyId(propertyId);
    }

    public AppUser getByPhone(String phone) {
        return appUserDao.getByPhone(phone);
    }
}
