package com.ymkj.property.service;

import com.ymkj.property.dao.FaceMachineDao;
import com.ymkj.property.dao.PersonManagerDao;
import com.ymkj.property.entity.Person;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.feign_client.FaceManager;
import com.ymkj.property.utils.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
 * @data 2019-07-24 16:57
 */
@Transactional(rollbackFor = Exception.class)
@Slf4j
@Service
public class PersonManagerService {

    @Autowired
    private PersonManagerDao personManagerDao;
    @Autowired
    private FaceMachineDao faceMachineDao;
    @Autowired
    private FaceManager faceManager;


    /**
     * 保存 人脸信息
     *
     * @param person
     * @return
     */
    public ResponseBase add(Person person) throws MyException {
        String faceIds = person.getFaceIds();
        if (StringUtils.isNotBlank(faceIds)) {
            ResponseBase base = faceManager.addFace(person);
            log.info("添加的人脸机：" + person.getFaceIds() + ";添加结果：" + base.getMessage());
            if (base.getCode() == 200) {
                person.setFaceUserId((String) base.getData());
            } else {
                throw new MyException(base);
            }
        }
        return ResponseBase.success();
    }

    /**
     * 根据id 获取人员信息
     *
     * @param id
     * @return
     */
    public Person getPersonById(Integer id) {
        return personManagerDao.findById(id).get();
    }

    public Person save(Person person) {
        return personManagerDao.save(person);
    }

    /**
     * 删除根据id 删除数据库中的人员信息
     *
     * @param id
     */
    public void deleteById(Integer id) throws MyException {
        Person person = getPersonById(id);
        String faceIds = person.getFaceIds();
        if (StringUtils.isNotBlank(faceIds)) {
            List<Integer> list = StringUtil.stringsToList(faceIds, ",");
            List<String> stringList = faceMachineDao.findSerialNumbersByIds(list);
            String serialNumbers = StringUtil.listToString(stringList, ",");
            faceManager.deleteOnePerson(serialNumbers, person.getFaceUserId());
        }
        personManagerDao.deleteById(id);
    }

    public void deletePerson(Integer id) {
        Person person = personManagerDao.getById(id);
        personManagerDao.delete(person);
    }

    /**
     * 根据条件 查询人员信息列表
     *
     * @param name
     * @param sex
     * @param cardId
     * @param phone
     * @param pagination
     * @return
     */
    public Page<Person> findList(String name, Integer sex, String cardId, String phone, Integer propertyId, String job, Pagination pagination) {
        Specification<Person> specification = new Specification<Person>() {
            @Override
            public Predicate toPredicate(Root<Person> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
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
                if (StringUtils.isNotBlank(job)) {
                    Predicate likeName = criteriaBuilder.like(root.get("job").as(String.class), "%" + phone + "%");
                    predicates.add(likeName);
                }
                Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                predicates.add(likeName);

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return personManagerDao.findAll(specification, pageable);
    }

    /**
     * 根据id 查询单个通行人员信息
     *
     * @param id
     * @return
     */
    public Person getOneById(Integer id) {
        //return personManagerDao.getOne(id);
        return personManagerDao.findById(id).get();
    }


    public Person getById(Integer persionId) {
        return personManagerDao.getById(persionId);
    }


    /**
     * 批量添加
     *
     * @param list
     * @return
     */
    public List<Person> addList(List<Person> list) {
        //TODO 批量下发
        return personManagerDao.saveAll(list);
    }

    /**
     * 修改人员信息
     *
     * @param person
     * @throws MyException
     */
    public void update(Person person) throws MyException {
        Person oldPerson = getPersonById(person.getId());
        if (oldPerson == null) {
            throw new MyException(ResponseBase.expectationFailed("找不到该人员！"));
        }
        //先将所有人脸机中的旧数据删除，然后重新添加，更新faceUserId
        if (StringUtils.isNotBlank(oldPerson.getFaceIds())) {
            List<Integer> list = StringUtil.stringsToList(person.getFaceIds(), ",");
            List<String> stringList = faceMachineDao.findSerialNumbersByIds(list);
            String serialNumbers = StringUtil.listToString(stringList, ",");
            faceManager.deleteOnePerson(serialNumbers, person.getFaceUserId());
        }
        ResponseBase base = faceManager.addFace(person);
        if (base.getCode() == 200) {
            person.setFaceUserId((String) base.getData());
        } else {
            throw new MyException(base);
        }
        personManagerDao.save(person);
    }


    /**
     * 根据手机号查询人员对象
     *
     * @param phone
     * @return
     */
    public Person getByPhone(String phone) {
        return personManagerDao.getByPhone(phone);
    }

    /**
     * 根据memberId查询人员记录
     *
     * @param memberId
     * @return
     */
    public List<Person> getByMemberId(Integer memberId) {
        return personManagerDao.getByMemberId(memberId);
    }

    public Person getByMemberIdAndPropertyId(Integer memberId, Integer propertyId) {
        return personManagerDao.getByMemberIdAndPropertyId(memberId, propertyId);
    }

    public void deleteByPerson(Person person) {
        personManagerDao.delete(person);
    }

    public Person getByName(String name) {
        return personManagerDao.getByName(name);
    }

}
