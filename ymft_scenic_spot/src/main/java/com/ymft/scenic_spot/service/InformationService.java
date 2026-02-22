package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Information;
import com.ymft.scenic_spot.dao.InformationDao;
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
import java.util.List;

@Service
public class InformationService {

    @Autowired
    private InformationDao informationDao;

    /**
     * 添加资讯
     *
     * @param information
     */
    public void add(Information information) {
        //默认的状态
        informationDao.save(information);
    }

    /**
     * 更新资讯
     * 1.参数：Information
     * 2.根据id查询资讯对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Information information) {
        informationDao.save(information);
    }


    /**
     * 删除资讯
     */
    public void deleteById(Integer id) {
        informationDao.deleteById(id);
    }

    /**
     * 根据id查询资讯
     */
    public Information findById(Integer id) {
        return informationDao.findById(id).get();
    }

    /**
     * 查询资讯列表
     */
    public List<Information> findAll() {
        return informationDao.findAll();
    }

    public Page<Information> findSearch(Information information, Pagination pagination) {
        Specification<Information> specification = new Specification<Information>() {
            @Override
            public Predicate toPredicate(Root<Information> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (information != null) {
                    if (!StringUtils.isEmpty(information.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + information.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(information.getTitle())) {
                        predicate.getExpressions().add(cb.like(root.get("title").as(String.class), "%" + information.getTitle() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return informationDao.findAll(specification, pageRequest);
    }
}
