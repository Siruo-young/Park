package com.ymft.scenic_spot.service;

import com.ymft.common.utils.IdWorker;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.domain.ticket.CTicket;
import com.ymft.scenic_spot.dao.CTicketDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class CTicketService {

    @Autowired
    private CTicketDao cTicketDao;
    @Autowired
    private IdWorker idWorker;

    /**
     * 添加景点票
     *
     * @param cTicket
     */
    public void add(CTicket cTicket) {
        //基本属性的设置
        String id = idWorker.nextId() + "";
        cTicket.setTicketNo(id);
        //默认的状态
        cTicketDao.save(cTicket);
    }

    /**
     * 更新景点票
     * 1.参数：CTicket
     * 2.根据id查询景点票对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(CTicket cTicket) {
        cTicketDao.save(cTicket);
    }


    /**
     * 删除景点票
     */
    public void deleteById(Integer id) {
        cTicketDao.deleteById(id);
    }

    /**
     * 根据id查询景点票
     */
    public CTicket findById(Integer id) {
        return cTicketDao.findById(id).get();
    }

    /**
     * 查询景点票列表
     */
    public List<CTicket> findAll() {
        return cTicketDao.findAll();
    }

    /**
     * 分页查询景点票列表
     */
    public Page<CTicket> findSearch(CTicket cTicket, Pagination pagination) {

        Specification<CTicket> specification = new Specification<CTicket>() {
            @Override
            public Predicate toPredicate(Root<CTicket> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (cTicket != null) {
                    if (!StringUtils.isEmpty(cTicket.getTicketNo())) {
                        predicate.getExpressions().add(cb.like(root.get("ticketNo").as(String.class), "%" + cTicket.getTicketNo() + "%"));
                    }
                    if (!StringUtils.isEmpty(cTicket.getScenicSpotId())) {
                        predicate.getExpressions().add(cb.equal(root.get("scenicSpotId").as(String.class), cTicket.getScenicSpotId()));
                    }
                    if (!StringUtils.isEmpty(cTicket.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + cTicket.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(cTicket.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + cTicket.getName() + "%"));
                    }
                    if (cTicket.getStartTime() != null) {
                        predicate.getExpressions().add(cb.greaterThanOrEqualTo(root.get("startTime").as(Date.class), cTicket.getStartTime()));
                    }
                    //结束日期
                    if (cTicket.getEndTime() != null) {
                        predicate.getExpressions().add(cb.lessThanOrEqualTo(root.get("endTime").as(Date.class), cTicket.getEndTime()));
                    }
                    if (cTicket.getMoney() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("money").as(BigDecimal.class), cTicket.getMoney()));
                    }
                    if (cTicket.getCount() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("count").as(Integer.class), cTicket.getCount()));
                    }

                    if (!StringUtils.isEmpty(cTicket.getType())) {
                        predicate.getExpressions().add(cb.like(root.get("type").as(String.class), "%" + cTicket.getType() + "%"));
                    }
                }
                return predicate;
            }
        };
        return cTicketDao.findAll(specification, PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize()));
    }
}
