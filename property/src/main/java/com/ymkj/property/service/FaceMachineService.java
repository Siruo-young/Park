package com.ymkj.property.service;

import com.ymkj.property.dao.FaceMachineDao;
import com.ymkj.property.entity.FaceMachine;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.exception.MyException;
import com.ymkj.property.utils.StringUtil;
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
 * @data 2019-07-24 13:33
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class FaceMachineService {
    @Autowired
    private FaceMachineDao faceMachineDao;

    /**
     * 根据人脸机序列号查询人脸机
     *
     * @param serialNumber
     * @return
     */
    public FaceMachine getFaceMachineBySerialNumber(String serialNumber) {
        return faceMachineDao.findBySerialNumber(serialNumber);
    }

    /**
     * 保存或者修改人脸机相关信息
     *
     * @param faceMachine
     * @return
     */
    public FaceMachine addOrUpdate(FaceMachine faceMachine) {
        return faceMachineDao.save(faceMachine);
    }

    /**
     * 根据id 查询单个人脸机信息
     *
     * @param id
     * @return
     */
    public FaceMachine getOneById(Integer id) {
        return faceMachineDao.findById(id).get();
    }

    /**
     * 根据id删除人脸机
     *
     * @param id
     */
    public void delete(Integer id) {
        faceMachineDao.deleteById(id);
    }

    /**
     * 获取所有的人脸机信息
     *
     * @return
     */
    public List<FaceMachine> findAll() {
        return faceMachineDao.findAll();
    }

    /**
     * 根据条件分页查询 人脸机列表
     *
     * @param serialNumber
     * @param name
     * @param status
     * @param position
     * @param pagination
     * @return
     */
    public Page<FaceMachine> findList(String serialNumber, String name, Integer status, String position, Integer propertyId, Integer ifNeedSort, Pagination pagination) {
        Specification<FaceMachine> specification = new Specification<FaceMachine>() {
            @Override
            public Predicate toPredicate(Root<FaceMachine> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(serialNumber)) {
                    Predicate likeName = criteriaBuilder.like(root.get("serialNumber").as(String.class), "%" + serialNumber + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                if (status != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("status").as(Integer.class), status);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(position)) {
                    Predicate likeName = criteriaBuilder.like(root.get("position").as(String.class), "%" + position + "%");
                    predicates.add(likeName);
                }
                Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                predicates.add(likeName);
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = null;
        if (ifNeedSort == 1) {
            //不需要分页
            pageable = PageRequest.of(0, Integer.MAX_VALUE);
        } else {
            pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        }

        return faceMachineDao.findAll(specification, pageable);
    }

    /**
     * 根据ids 查询names
     *
     * @param faceIds
     * @return
     * @throws MyException
     */
    public List<String> findNamesByIds(String faceIds) throws MyException {
        List<Integer> list = StringUtil.stringsToList(faceIds, ",");
        return faceMachineDao.findNamesByIds(list);
    }

    /**
     * 根据ids 查询位置
     *
     * @param faceIds
     * @return
     * @throws MyException
     */
    public List<String> findPositions(String faceIds) throws MyException {
        List<Integer> list = StringUtil.stringsToList(faceIds, ",");
        return faceMachineDao.findPositionByIds(list);
    }

    /**
     * 根据序列号查询人脸机详情
     */
    public List<FaceMachine> getBySerialNumbers(List<String> list) {
        return faceMachineDao.getAllFaceMachine(list);
    }

    /**
     * 根据id 查询所有的 人脸机的序列号
     *
     * @param list
     * @return
     */
    public List<String> findSerialNumbersByIds(List<Integer> list) {
        return faceMachineDao.findSerialNumbersByIds(list);
    }

    /**
     * 查询物业下所有的人脸机
     *
     * @param propertyId
     * @return
     */
    public List<FaceMachine> findListByProperty(Integer propertyId) {
        return faceMachineDao.findAllByPropertyId(propertyId);
    }

    /**
     * 更改人脸机状态
     *
     * @param serialNumber
     * @param status
     */
    public void updateStatusBySerialNumber(String serialNumber, Integer status) {
        faceMachineDao.updateStatusBySerialNumber(serialNumber, status);
    }

    /**
     * 查询该物业下所有的人脸机列表(分页)
     *
     * @param propertyId 物业id
     * @return 返回人脸机列表
     */
    public List<FaceMachine> getByPropertyId(Integer propertyId, Pagination pagination) {
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return faceMachineDao.getByPropertyIdAndStatus(propertyId, 1, pageable);
    }


    /**
     * 查询该物业下所有的人脸机列表（不分页）
     *
     * @param propertyId 物业id
     * @return 返回人脸机列表
     */
    public List<FaceMachine> getPropertyId(Integer propertyId) {
        return faceMachineDao.getByPropertyIdAndStatus(propertyId, 1, null);
    }

    /**
     * 查询公司或家庭的人脸机
     *
     * @param propertyId
     * @param thirdPropertyId
     * @return
     */
    public List<FaceMachine> getByPropertyIdAndThirdProperty(Integer propertyId, Integer thirdPropertyId) {
        return faceMachineDao.getByPropertyIdAndThirdProperty(propertyId, thirdPropertyId.toString());
    }

    /**
     * 查询公司或房东下的人脸机列表
     *
     * @param propertyId
     * @return
     */
    public List<FaceMachine> getByThirdProperty(Integer propertyId) {
        return faceMachineDao.getByThirdPropertyLike(propertyId.toString());
    }

    public Page<FaceMachine> findList(String thirdProperty, String name, Pagination pagination) {
        Specification<FaceMachine> specification = new Specification<FaceMachine>() {
            @Override
            public Predicate toPredicate(Root<FaceMachine> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(thirdProperty)) {
                    Predicate likeName = criteriaBuilder.like(root.get("thirdProperty").as(String.class), "%" + thirdProperty + "%");
                    predicates.add(likeName);
                }
                if (name != null) {
                    Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + name + "%");
                    predicates.add(likeName);
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return faceMachineDao.findAll(specification, pageable);
    }

    public Page<FaceMachine> findList(String thirdProperty, Pagination pagination) {
        Specification<FaceMachine> specification = new Specification<FaceMachine>() {
            @Override
            public Predicate toPredicate(Root<FaceMachine> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(thirdProperty)) {
                    Predicate likeName = criteriaBuilder.like(root.get("thirdProperty").as(String.class), "%" + thirdProperty + "%");
                    predicates.add(likeName);
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return faceMachineDao.findAll(specification, pageable);
    }


    public FaceMachine getBySerialNumber(String serialNumber) {
        return faceMachineDao.getBySerialNumber(serialNumber);
    }

    public FaceMachine save(FaceMachine faceMachine) {
        return faceMachineDao.save(faceMachine);
    }

}
