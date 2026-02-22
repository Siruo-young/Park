package com.ymft.scenic_spot.service;

import com.ymft.domain.scenic_spot.Park;
import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.ScenicSpot;
import com.ymft.scenic_spot.dao.ParkDao;
import com.ymft.scenic_spot.dao.ScenicSpotDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

@Service
public class ParkService {

    @Autowired
    private ParkDao parkDao;
    @Autowired
    private ScenicSpotDao scenicSpotDao;

    /**
     * 新增或修改园区
     *
     * @param park
     * @return
     */
    public Integer addOrUpdate(Park park) {
       /* Park target = parkDao.findById(park.getId()).get();
        if (!target.getScenicSpotId().equals(park.getScenicSpotId())){
            ScenicSpot scenicSpot = scenicSpotDao.findByScenicSpotId(park.getScenicSpotId());
            park.setScenicSpotName(scenicSpot.getName());
        }*/
        Park save = parkDao.save(park);
        if (save == null) {
            return 0;
        } else {
            return save.getId();
        }
    }

    /**
     * 删除园区
     *
     * @param id
     */
    public void deleteById(Integer id) {
        parkDao.deleteById(id);
    }

    /**
     * 根据id 查询某个园区信息
     *
     * @param id
     * @return
     */
    public Park findById(Integer id) {
        return parkDao.findById(id).get();
    }

    /**
     * 查询园区列表
     *
     * @return
     */
    public List<Park> findAll() {
        return parkDao.findAll();
    }

    /**
     * 查询园区列表
     *
     * @return
     */
    public List<Park> findAll(String scenicSpotId) {
        return parkDao.findAllByScenicSpotId(scenicSpotId);
    }

    /**
     * 条件分页查询
     *
     * @param park
     * @param pagination
     * @return
     */
    public Page<Park> findAll(Park park, Pagination pagination) {
        Specification<Park> specification = new Specification<Park>() {
            @Nullable
            @Override
            public Predicate toPredicate(Root<Park> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();//所有的断言
                if (park != null) {
                    if (StringUtils.isNotBlank(park.getScenicSpotId())) {
                        Predicate likeName = criteriaBuilder.equal(root.get("scenicSpotId").as(String.class), park.getScenicSpotId());
                        predicates.add(likeName);
                    }
                    if (StringUtils.isNotBlank(park.getScenicSpotName())) {
                        Predicate likeName = criteriaBuilder.like(root.get("scenicSpotName").as(String.class), "%" + park.getScenicSpotName() + "%");
                        predicates.add(likeName);
                    }
                    if (StringUtils.isNotBlank(park.getName())) {
                        Predicate likeName = criteriaBuilder.like(root.get("name").as(String.class), "%" + park.getName() + "%");
                        predicates.add(likeName);
                    }
                    if (StringUtils.isNotBlank(park.getLinkMan())) {
                        Predicate likeName = criteriaBuilder.like(root.get("linkMan").as(String.class), "%" + park.getLinkMan() + "%");
                        predicates.add(likeName);
                    }
                    if (StringUtils.isNotBlank(park.getPhone())) {
                        Predicate likeName = criteriaBuilder.like(root.get("phone").as(String.class), "%" + park.getPhone() + "%");
                        predicates.add(likeName);
                    }
                    if (StringUtils.isNotBlank(park.getStatus())) {
                        Predicate likeName = criteriaBuilder.like(root.get("status").as(String.class), "%" + park.getStatus() + "%");
                        predicates.add(likeName);
                    }
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }
        };
        Pageable pageable = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize());
        return parkDao.findAll(specification, pageable);
    }


}
