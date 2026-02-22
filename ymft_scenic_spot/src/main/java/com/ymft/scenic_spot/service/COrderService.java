package com.ymft.scenic_spot.service;

import com.ymft.common.utils.IdWorker;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.ticket.COrder;
import com.ymft.scenic_spot.dao.COrderDao;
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
import java.util.List;

@Service
public class COrderService {
    @Autowired
    private COrderDao cOrderDao;
    @Autowired
    private IdWorker idWorker;

    /**
     * 添加订单
     *
     * @param cOrder
     */
    public void add(COrder cOrder) {
        //基本属性的设置
        String id = idWorker.nextId() + "";
        cOrder.setOrderNo(id);
        //默认的状态
        cOrderDao.save(cOrder);
    }

    /**
     * 更新订单
     * 1.参数：COrder
     * 2.根据id查询订单对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(COrder cOrder) {
        cOrderDao.save(cOrder);
    }


    /**
     * 删除订单
     */
    public void deleteById(Integer id) {
        cOrderDao.deleteById(id);
    }

    /**
     * 根据id查询订单
     */
    public COrder findById(Integer id) {
        return cOrderDao.findById(id).get();
    }

    /**
     * 查询订单列表
     *
     * @param scenicSpotId
     */
    public List<COrder> findAll(String scenicSpotId) {
        return cOrderDao.findAllByScenicSpotId(scenicSpotId);
    }

    public Page<COrder> findSearch(COrder cOrder, Pagination pagination) {
        Specification<COrder> specification = new Specification<COrder>() {
            @Override
            public Predicate toPredicate(Root<COrder> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (cOrder != null) {
                    if (!StringUtils.isEmpty(cOrder.getScenicSpotId())) {
                        predicate.getExpressions().add(cb.equal(root.get("scenicSpotId").as(String.class), cOrder.getScenicSpotId()));
                    }
                    if (!StringUtils.isEmpty(cOrder.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + cOrder.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(cOrder.getOrderNo())) {
                        predicate.getExpressions().add(cb.like(root.get("orderNo").as(String.class), "%" + cOrder.getOrderNo() + "%"));
                    }
                    if (!StringUtils.isEmpty(cOrder.getBuyerName())) {
                        predicate.getExpressions().add(cb.like(root.get("buyerName").as(String.class), "%" + cOrder.getBuyerName() + "%"));
                    }
                    if (!StringUtils.isEmpty(cOrder.getTicketName())) {
                        predicate.getExpressions().add(cb.like(root.get("ticketName").as(String.class), "%" + cOrder.getTicketName() + "%"));
                    }
                    if (cOrder.getNeedmoney() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("needmoney").as(BigDecimal.class), cOrder.getNeedmoney()));
                    }
                    if (cOrder.getRealmoney() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("realmoney").as(BigDecimal.class), cOrder.getRealmoney()));
                    }
                    if (cOrder.getAgiomoney() != null) {
                        predicate.getExpressions().add(cb.equal(root.get("agiomoney").as(BigDecimal.class), cOrder.getAgiomoney()));
                    }
                    if (!StringUtils.isEmpty(cOrder.getPayWay())) {
                        predicate.getExpressions().add(cb.like(root.get("payWay").as(String.class), "%" + cOrder.getPayWay() + "%"));
                    }
                    if (!StringUtils.isEmpty(cOrder.getPayStaus())) {
                        predicate.getExpressions().add(cb.like(root.get("payStaus").as(String.class), "%" + cOrder.getPayStaus() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return cOrderDao.findAll(specification, pageRequest);

    }
}
