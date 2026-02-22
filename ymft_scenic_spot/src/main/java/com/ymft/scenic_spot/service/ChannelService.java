package com.ymft.scenic_spot.service;

import com.ymft.domain.common.Pagination;
import com.ymft.domain.scenic_spot.Channel;
import com.ymft.scenic_spot.dao.ChannelDao;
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
public class ChannelService {

    @Autowired
    private ChannelDao channelDao;

    /**
     * 添加通道
     *
     * @param channel
     */
    public void add(Channel channel) {
        //默认的状态
        channelDao.save(channel);
    }

    /**
     * 更新通道
     * 1.参数：Channel
     * 2.根据id查询通道对象
     * 3.设置修改的属性
     * 4.调用dao完成更新
     */
    public void update(Channel channel) {
        channelDao.save(channel);
    }


    /**
     * 删除通道
     */
    public void deleteById(Integer id) {
        channelDao.deleteById(id);
    }

    /**
     * 根据id查询通道
     */
    public Channel findById(Integer id) {
        return channelDao.findById(id).get();
    }

    /**
     * 查询通道列表
     */
    public List<Channel> findAll() {
        return channelDao.findAll();
    }

    public Page<Channel> findSearch(Channel channel, Pagination pagination) {
        Specification<Channel> specification = new Specification<Channel>() {
            @Override
            public Predicate toPredicate(Root<Channel> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();
                if (channel != null) {
                    if (!StringUtils.isEmpty(channel.getScenicSpotName())) {
                        predicate.getExpressions().add(cb.like(root.get("scenicSpotName").as(String.class), "%" + channel.getScenicSpotName() + "%"));
                    }
                    if (!StringUtils.isEmpty(channel.getParkName())) {
                        predicate.getExpressions().add(cb.like(root.get("parkName").as(String.class), "%" + channel.getParkName() + "%"));
                    }
                    if (!StringUtils.isEmpty(channel.getName())) {
                        predicate.getExpressions().add(cb.like(root.get("name").as(String.class), "%" + channel.getName() + "%"));
                    }
                    if (!StringUtils.isEmpty(channel.getFaceMachine())) {
                        predicate.getExpressions().add(cb.like(root.get("faceMachine").as(String.class), "%" + channel.getFaceMachine() + "%"));
                    }
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return channelDao.findAll(specification, pageRequest);

    }


}
