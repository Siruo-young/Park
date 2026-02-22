package com.ymft.scenic_spot.service;

import com.ymft.common.utils.IdWorker;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.ticket.Record;
import com.ymft.domain.ticket.Record;
import com.ymft.scenic_spot.dao.RecordDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class RecordService {

    @Autowired
    private RecordDao recordDao;

    /**
     * 添加进出场记录
     *
     * @param record
     */
    public void add(Record record) {
        //默认的状态
        recordDao.save(record);
    }

    /**
     * 更新进出场记录
     * 1.参数：Record
     * 2.根据id查询进出场记录对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Record record) {
        recordDao.save(record);
    }


    /**
     * 删除进出场记录
     */
    public void deleteById(Integer id) {
        recordDao.deleteById(id);
    }

    /**
     * 根据id查询进出场记录
     */
    public Record findById(Integer id) {
        return recordDao.findById(id).get();
    }

    /**
     * 查询进出场记录列表
     */
    public List<Record> findAll() {
        return recordDao.findAll();
    }

    /**
     * 分页查询进出场记录列表
     */
    public Page<Record> findSearch(Record record, Pagination pagination) {

        Specification<Record> specification = new Specification<Record>() {
            @Override
            public Predicate toPredicate(Root<Record> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (record != null) {
                    if (!StringUtils.isEmpty(record.getScenicSpotId())) {
                        predicate.getExpressions().add(cb.equal(root.get("scenicSpotId").as(String.class), record.getScenicSpotId()));
                    }
                    if (!StringUtils.isEmpty(record.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + record.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(record.getParkName())) {
                        predicate.getExpressions().add(cb.like(root.get("parkName").as(String.class), "%" + record.getParkName() + "%"));
                    }
                    if (record.getIntime() != null) {
                        predicate.getExpressions().add(cb.greaterThanOrEqualTo(root.get("intime").as(Date.class), record.getIntime()));
                    }
                    if (!StringUtils.isEmpty(record.getInChannel())) {
                        predicate.getExpressions().add(cb.like(root.get("inChannel").as(String.class), "%" + record.getInChannel() + "%"));
                    }
                    //结束日期
                    if (record.getOuttime() != null) {
                        predicate.getExpressions().add(cb.lessThanOrEqualTo(root.get("outtime").as(Date.class), record.getOuttime()));
                    }
                    if (!StringUtils.isEmpty(record.getOutChannel())) {
                        predicate.getExpressions().add(cb.like(root.get("outChannel").as(String.class), "%" + record.getOutChannel() + "%"));
                    }
                    if (!StringUtils.isEmpty(record.getCustomerName())) {
                        predicate.getExpressions().add(cb.like(root.get("customerName").as(String.class), "%" + record.getCustomerName() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return recordDao.findAll(specification, pageRequest);
    }
}
