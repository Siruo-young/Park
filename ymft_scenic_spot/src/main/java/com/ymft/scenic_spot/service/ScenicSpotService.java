package com.ymft.scenic_spot.service;

import com.ymft.common.utils.IdWorker;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.domain.common.Pagination;
import com.ymft.scenic_spot.dao.ScenicSpotDao;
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
import java.util.List;

@Service
public class ScenicSpotService {

    @Autowired
    private ScenicSpotDao scenicSpotDao;
    @Autowired
    private IdWorker idWorker;

    /**
     * 保存景区
     * 1.配置idwork到工程
     * 2.在service中注入idwork
     * 3.通过idwork生成id
     * 4.保存景区
     */
    public void add(ScenicSpot scenicSpot) {
        //基本属性的设置
        String scenicSpotId = idWorker.nextId() + "";
        scenicSpot.setScenicSpotId(scenicSpotId);
        //默认的状态
        scenicSpotDao.save(scenicSpot);
    }

    /**
     * 更新景区
     * 1.参数：ScenicSpot
     * 2.根据id查询景区对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(ScenicSpot scenicSpot) {
        scenicSpotDao.save(scenicSpot);
    }


    /**
     * 删除景区
     */
    public void deleteById(Integer id) {
        scenicSpotDao.deleteById(id);
    }

    /**
     * 根据id查询景区
     */
    public ScenicSpot findById(Integer id) {
        return scenicSpotDao.findById(id).get();
    }

    /**
     * 根据scenicSpotId查询景区
     */
    public ScenicSpot findByScenicSpotId(String scenicSpotId) {
        return scenicSpotDao.findByScenicSpotId(scenicSpotId);
    }

    /**
     * 查询景区列表
     */
    public List<ScenicSpot> findAll() {
        return scenicSpotDao.findAll();
    }

    /**
     * 分页查找景区
     *
     * @param scenicSpot
     * @param pagination
     * @return
     */
    public Page<ScenicSpot> findSearch(ScenicSpot scenicSpot, Pagination pagination) {
        Specification<ScenicSpot> specification = new Specification<ScenicSpot>() {
            @Override
            public Predicate toPredicate(Root<ScenicSpot> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (scenicSpot != null) {
                    //起始日期
                    if (!StringUtils.isEmpty(scenicSpot.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + scenicSpot.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(scenicSpot.getAddress())) {
                        predicate.getExpressions().add(cb.like(root.get("address").as(String.class), "%" + scenicSpot.getAddress() + "%"));
                    }
                    if (!StringUtils.isEmpty(scenicSpot.getPhone())) {
                        predicate.getExpressions().add(cb.like(root.get("phone").as(String.class), "%" + scenicSpot.getPhone() + "%"));
                    }
                    if (!StringUtils.isEmpty(scenicSpot.getUsername())) {
                        predicate.getExpressions().add(cb.like(root.get("username").as(String.class), "%" + scenicSpot.getUsername() + "%"));
                    }
                }
                return predicate;
            }
        };
        return scenicSpotDao.findAll(specification, PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize()));
    }
}
