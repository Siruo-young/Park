package com.ymkj.property.service;

import com.ymkj.property.dao.BlacklistDao;
import com.ymkj.property.dao.FaceMachineDao;
import com.ymkj.property.entity.Blacklist;
import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.utils.StringUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 17:21
 */
@Service
public class BlacklistService {
    @Autowired
    private BlacklistDao blacklistDao;
    @Autowired
    private FaceMachineDao faceMachineDao;
    @Autowired
    private FaceManager faceManager;

    /**
     * 根据条件查询黑名单列表
     * @param name
     * @param sex
     * @param cardId
     * @param phone
     * @param pagination
     * @return
     */
    public Page<Blacklist> findList(String name, Integer sex, String cardId, String phone, Integer propertyId,Pagination pagination) {
        Specification<Blacklist> specification = new Specification<Blacklist>() {
            @Override
            public Predicate toPredicate(Root<Blacklist> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                if (sex != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("sex").as(Integer.class), sex);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(cardId)) {
                    Predicate likeName = criteriaBuilder.like(root.get("cardId").as(String.class), "%" + cardId + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(phone)) {
                    Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + phone + "%");
                    predicates.add(likeName);
                }
                Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                predicates.add(likeName);

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return blacklistDao.findAll(specification, pageable);
    }

    /**
     * 添加 黑名单
     * @param propertyId
     * @param blacklist
     * @return
     */
    public Blacklist add(Integer propertyId, Blacklist blacklist) throws MyException {
        ResponseBase base = faceManager.addBlacklistByProperty(propertyId, blacklist);
        if (base != null && base.getCode() == 200) {
            blacklist.setFaceUserId((String) base.getData());
        } else {
            throw new MyException(ResponseBase.expectationFailed("加入黑名单失败！"));
        }
        return blacklistDao.save(blacklist);
    }

    /**
     * 删除黑名单列表
     * @param id
     */
    public void delete(Integer id) throws MyException {
        Blacklist blacklist = blacklistDao.findById(id).get();
        String faceIds = blacklist.getFaceIds();
        List<Integer> list = StringUtil.stringsToList(faceIds, ",");
        List<String> stringList = faceMachineDao.findSerialNumbersByIds(list);
        String serialNumbers = StringUtil.listToString(stringList, ",");
        faceManager.deleteOnePerson(serialNumbers, blacklist.getFaceUserId());
        blacklistDao.deleteById(id);
    }

    /**
     * 根据身份证号码查询信息
     * @param cardId
     * @return
     */
    public Blacklist getByCardId(String cardId){
       return blacklistDao.getByCardId(cardId);
    }

}
