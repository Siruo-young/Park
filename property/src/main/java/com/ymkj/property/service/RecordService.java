package com.ymkj.property.service;

import com.ymkj.property.dao.RecordDao;
import com.ymkj.property.entity.Record;
import com.ymkj.property.entity.response.Pagination;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-25 15:04
 */
@Slf4j
@Transactional(rollbackFor = Exception.class)
@Service
public class RecordService {
    @Autowired
    private RecordDao recordDao;

    /**
     * 查找根据条件查询 通行列表
     *
     * @param cardId
     * @param name
     * @param sex
     * @param recordAddress
     * @param phone
     * @param recordType
     * @param begin
     * @param end
     * @param pagination
     * @return
     */
    public Page<Record> findList(String thirdPropertyId, String cardId, String name, Integer sex, String recordAddress, String phone,
                                 Integer recordType, Date begin, Date end, Integer propertyId, Pagination pagination) {
        Specification<Record> specification = new Specification<Record>() {
            @Override
            public Predicate toPredicate(Root<Record> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(cardId)) {
                    Predicate likeName = criteriaBuilder.like(root.get("cardId").as(String.class), "%" + cardId + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(thirdPropertyId)) {
                    Predicate likeName = criteriaBuilder.like(root.get("thirdPropertyId").as(String.class), "%" + thirdPropertyId + "%");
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
                if (StringUtils.isNotBlank(recordAddress)) {
                    Predicate likeName = criteriaBuilder.like(root.get("recordAddress").as(String.class), "%" + recordAddress + "%");
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(phone)) {
                    Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + phone + "%");
                    predicates.add(likeName);
                }
                if (recordType != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("recordType").as(Integer.class), recordType);
                    predicates.add(likeName);
                }
                if (begin != null) {
                    Predicate likeName = criteriaBuilder.greaterThanOrEqualTo(root.get("recordTime").as(Date.class), begin);
                    predicates.add(likeName);
                }
                if (end != null) {
                    Predicate likeName = criteriaBuilder.lessThanOrEqualTo(root.get("recordTime").as(Date.class), end);
                    predicates.add(likeName);
                }
                if (end != null) {
                    Predicate likeName = criteriaBuilder.lessThanOrEqualTo(root.get("recordTime").as(Date.class), end);
                    predicates.add(likeName);
                }
                if (propertyId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                    predicates.add(likeName);
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return recordDao.findAll(specification, pageable);
    }

    public Page<Record> findSearch(HashMap<String, String> param, Pagination pagination) {
        Specification<Record> specification = new Specification<Record>() {
            @Override
            public Predicate toPredicate(Root<Record> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();

                if (!StringUtils.isEmpty(param.get("thirdPropertyId"))) {
                    predicate.getExpressions().add(cb.like(root.get("thirdPropertyId").as(String.class), "%" + param.get("thirdPropertyId") + "%"));
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return recordDao.findAll(specification, pageRequest);
    }

    /**
     * 根据id 获取通行记录
     *
     * @param id
     * @return
     */
    public Record getRecordById(Integer id) {
        return recordDao.findById(id).get();
    }

    public void deleteById(Integer id) {
        recordDao.deleteById(id);
    }

    /**
     * 获取某个人员固定时间的通行记录
     *
     * @param data
     * @param name
     * @return
     */
    public List<Record> getByName(Integer data, String name) {
        return recordDao.getByName(data, name);
    }

    /**
     * 根据条件查询黑名单列表
     *
     * @return
     */
    public Page<Record> findList(String startTime, String endTime, String cardId, String name, Integer sex, Integer propertyId, Pagination pagination) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdfmat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Specification<Record> specification = new Specification<Record>() {
            @Override
            public Predicate toPredicate(Root<Record> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (StringUtils.isNotBlank(cardId)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("cardId").as(String.class), cardId);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotBlank(name)) {
                    Predicate likeName = criteriaBuilder.equal(root.get("name").as(String.class), name);
                    predicates.add(likeName);
                }
                if (sex != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("sex").as(Integer.class), sex);
                    predicates.add(likeName);
                }
                if (propertyId != null) {
                    Predicate likeName = criteriaBuilder.equal(root.get("propertyId").as(Integer.class), propertyId);
                    predicates.add(likeName);
                }
                if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
                    try {
                        predicates.add(criteriaBuilder.between(root.get("statisticsData"),
                                sdfmat.parse(sdfmat.format(sdf.parse(startTime).getTime())),
                                sdfmat.parse(sdfmat.format(sdf.parse(endTime).getTime()))));
                    } catch (ParseException e) {
                        log.info("格式化时间出错");
                    }
                }

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return recordDao.findAll(specification, pageable);
    }


    /**
     * 保存通行记录
     *
     * @param record
     * @return
     */
    public Record saveRecord(Record record) {
        return recordDao.save(record);
    }

    public List<Record> getByPropertyIdOrderByIdDesc(Integer propertyId) {
        return recordDao.getByPropertyIdOrderByIdDesc(propertyId);
    }

    /**
     * 查询所有的小区名称
     *
     * @return
     */
    public List<Integer> getAllPropertyId() {
        return recordDao.getAllPropertyId();
    }

    /**
     * 查询该小区下该人员的的通行详情
     *
     * @param name
     * @param propertyId
     * @param direction
     * @return
     */
    public List<Record> getByNameAndPropertyIdAndDirectionOrderByIdDesc(Integer data , Integer propertyId,String  direction,String name){
        return recordDao.getByNameAndPropertyIdAndDirectionOrderByIdDesc(data, propertyId, direction, name);
    }

    /**
     * 根据物业id查询该物业小区特定时间的通行详情
     *
     * @param data
     * @param propertyId
     * @return
     */
    public List<Record> getByProperty(Integer data, Integer propertyId) {
        return recordDao.getByProperty(data, propertyId);
    }

}
