package com.ymkj.property.dao;

import com.ymkj.property.entity.app.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface AppUserDao extends JpaRepository<AppUser, Integer>, JpaSpecificationExecutor<AppUser> {

    /**
     * 根据openId 获取唯一用户信息
     *
     * @param openId
     * @return
     */
    AppUser findByOpenid(String openId);

    /**
     * 根据用户id查询该用户信息
     *
     * @param userId 用户id
     * @return
     */
    AppUser getById(Integer userId);

    /**
     * 根据openId和物业id查询用户信息
     *
     * @param openId
     * @param propertyId
     * @return
     */
    AppUser getByOpenidAndPropertyId(String openId, Integer propertyId);

    /**
     * 根据openId查询不重复的用户信息
     * @param openId
     * @return
     */
    @Query(value = "SELECT appUser from AppUser  appUser WHERE appUser.openid = ?1 GROUP BY appUser.openid")
    AppUser getUserByOpenid(String openId);

    @Query(value = "select fm from AppUser fm where fm.propertyId in (?1) and fm.openid=(?2)")
    AppUser getByPropertyId(List<Integer> propertyIds,String openId);

    List<AppUser> getByOpenid(String openId);

    AppUser getByPropertyId(Integer propertyId);

    AppUser getByPhone(String phone);
}
