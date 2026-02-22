package com.ymkj.property.service;

import com.sun.istack.Nullable;
import com.ymkj.property.dao.MemberDao;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.app.response.Door;
import com.ymkj.property.entity.app.response.MemberResponse;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-08-01 15:52
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class MemberService {
    @Autowired
    private MemberDao memberDao;
    @Autowired
    private FaceManager faceManager;

    /**
     * 保存member
     *
     * @param member
     * @return
     */
    public ResponseBase save(Member member) throws MyException {

        ResponseBase base = faceManager.addByMember(member);
        log.info("添加的人脸机：" + member.getFaceIds() + ";添加结果：" + base.getMessage());
        if (base.getCode() == 200) {
            return ResponseBase.success(String.valueOf(base.getData()));
        } else {
            throw new MyException(base);
        }
    }

    public Member saveOne(Member member) {
        member.setIfAuth("0");
        return memberDao.save(member);
    }

    /**
     * 根据id 删除member
     *
     * @param id
     */
    public void deleteById(Integer id) {
        memberDao.deleteById(id);
    }

    /**
     * 查询所有人员
     *
     * @return
     */
    public List<Member> getAllPerson() {
        return memberDao.findAll();
    }

    /**
     * 根据id 查询唯一
     *
     * @param id
     * @return
     */
    public Member getOne(Integer id) {
        return memberDao.findById(id).get();
    }

    /**
     * 根据条件获取列表
     *
     * @param userId
     * @param pagination
     * @return
     */
    public List<MemberResponse> findList(@Nullable Integer userId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return memberDao.findListByUserId(userId, pageable);
    }

    /**
     * 查询该小区下男性和女性人数
     *
     * @param fatherPropertyId
     * @param sex
     * @return
     */
    public List<Member> getByFatherPropertyIdAndSex(Integer fatherPropertyId, Integer sex) {
        return memberDao.getByFatherPropertyIdAndSex(fatherPropertyId, sex);
    }

    /**
     * 根据姓名查询
     *
     * @param name
     * @return
     */
    public Member getByName(String name) {
        return memberDao.getByName(name);
    }

    /**
     * 获取该公司下的成员列表
     *
     * @return
     */
    public Page<Member> getByPropertyId(Integer propertyId, Integer ifNeedCheck, String name, String phone, String job, String ifAuth, Pagination pagination) {
        Specification<Member> specification = new Specification<Member>() {
            @Override
            public Predicate toPredicate(Root<Member> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                //拼接and
                predicates.add(criteriaBuilder.equal(root.get("propertyId"), propertyId));
                predicates.add(criteriaBuilder.equal(root.get("ifNeedCheck"), ifNeedCheck));
                //拼接or
                List<Predicate> usernameOrAgePredicate = new ArrayList<>();
                if (!StringUtils.isEmpty(name)) {
                    // 用户名这里，用模糊匹配
                    usernameOrAgePredicate.add(criteriaBuilder.like(root.get("name"), "%" + name + "%"));
                }
                if (StringUtils.isNotBlank(phone)) {
                    usernameOrAgePredicate.add(criteriaBuilder.like(root.get("phone"), "%" + phone + "%"));
                }
                if (StringUtils.isNotBlank(job)) {
                    usernameOrAgePredicate.add(criteriaBuilder.like(root.get("job"), "%" + job + "%"));
                }
                if (StringUtils.isNotBlank(ifAuth)) {
                    usernameOrAgePredicate.add(criteriaBuilder.like(root.get("ifAuth"), "%" + ifAuth + "%"));
                }
                predicates.add(criteriaBuilder.or(usernameOrAgePredicate.toArray(new Predicate[0])));
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return memberDao.findAll(specification, pageable);
    }

    public List<Member> getByPropertyId(Integer propertyId) {
        return memberDao.getByPropertyId(propertyId, null);
    }

    public List<Member> getByPropertyIdAndIfNeedCheck(Integer propertyId, Integer ifNeedCheck) {
        return memberDao.getByPropertyIdAndIfNeedCheck(propertyId, ifNeedCheck);
    }


    public List<Member> getByPropertyId(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return memberDao.getByPropertyId(propertyId, pageable);
    }

    /**
     * 查询某个部门的所有人员
     *
     * @param job
     * @return
     */
    public List<Member> getByJob(String job) {
        return memberDao.getByJob(job);
    }

    /**
     * 查找符合条件的列表
     *
     * @param phone
     * @param name
     * @param pagination
     * @return
     */
    public Page<Member> findList(Integer propertyId, String phone, String name, String job, Integer sex, Pagination pagination) {
        Specification<Member> specification = new Specification<Member>() {
            @Override
            public Predicate toPredicate(Root<Member> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(phone)) {
                    Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + phone + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                if (sex != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("sex").as(Integer.class), sex);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(job)) {
                    Predicate likeName = criteriaBuilder.like(root.get("job").as(String.class), "%" + job + "%");
                    predicates.add(likeName);
                }
                Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                predicates.add(likeName);

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return memberDao.findAll(specification, pageable);
    }


    /**
     * 根据memberId 获取门禁列表
     *
     * @param memberId
     * @param pagination
     * @return
     */
    public List<Door> findListByMemberId(Integer memberId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return memberDao.findListByMemberId(memberId, pageable);
    }

    /**
     * 获取所有成员
     *
     * @param userId
     * @return
     */
    public List<MemberResponse> findAll(Integer userId) {
        return memberDao.findAllByUserId(userId);
    }

    /**
     * 查找自己的详细信息
     *
     * @param userId
     * @return
     */
    public Member findMyByUserId(Integer userId) {
        return memberDao.findTopByUserIdAndAndRelated(userId, 1);
    }

    /**
     * 查找自己的详细信息
     *
     * @param userId
     * @return
     */
    public Member findByUserId(Integer userId) {
        return memberDao.findByUserId(userId);
    }

    /**
     * 查询被访人的信息
     *
     * @param appUserId
     * @return
     */
    public Member getByAppUserId(Integer appUserId) {
        return memberDao.getByAppUserId(appUserId);
    }

    /**
     * 查找自己的详细信息
     *
     * @param phone
     * @return
     */
    public Member findMyByPhone(String phone, Integer propertyId) {
        return memberDao.getByPhoneAndPropertyId(phone, propertyId);
    }

    /**
     * 根据手机号码和物业id查询成员
     *
     * @param phone
     * @param propertyId
     * @return
     */
    public Member getUserName(String phone, Integer propertyId) {
        return memberDao.getUserName(phone, propertyId);
    }

    /**
     * 根据证件号码查询成员
     *
     * @param cardId
     * @return
     */
    public Member getByCardId(String cardId) {
        return memberDao.getByCardId(cardId);
    }

    /**
     * 我的门禁
     *
     * @param phone
     * @return
     */
    public Member getByPhone(String phone) {
        return memberDao.getByPhone(phone);
    }

    public List<Member> getByUserId(Integer userId) {
        return memberDao.getByUserId(userId);
    }



    /**
     * 根据小区id查询该小区的所有人员列表
     *
     * @param fatherPropertyId
     * @return
     */
    public List<Member> getByFatherPropertyId(Integer fatherPropertyId) {
        return memberDao.getByFatherPropertyId(fatherPropertyId);
    }

}
