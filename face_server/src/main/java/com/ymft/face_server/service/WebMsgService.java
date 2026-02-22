package com.ymft.face_server.service;

import com.ymft.face_server.dao.WebMsgDao;
import com.ymft.face_server.entity.response.Pagination;
import com.ymft.face_server.entity.webscoket.WebMsg;
import com.ymft.face_server.exception.FaceException;
import com.ymft.face_server.webscoket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-04 18:36
 */
@Slf4j
@Service
public class WebMsgService {

    @Autowired
    private WebMsgDao webMsgDao;

    /**
     * 保存消息 并发送
     * @param list
     */
    public void saveAndSendMsgAll(List<WebMsg> list) throws FaceException {
        List<WebMsg> webMsgs = webMsgDao.saveAll(list);
        for (WebMsg webMsg : webMsgs) {
            sendMsg(webMsg.getSerialNumber(), webMsg);
        }
    }

    /**
     * 根据条件查询黑名单列表
     *
     * @return
     */
    public Page<WebMsg> findAll(String serialNumber, String action, String data,Pagination pagination) {
        Specification<WebMsg> specification = new Specification<WebMsg>() {
            @Override
            public Predicate toPredicate(Root<WebMsg> root, CriteriaQuery<?> criteriaQuery, CriteriaBuilder cb) {
                //增加筛选条件
                Predicate predicate = cb.conjunction();

                if (StringUtils.isNotBlank(data)) {
                    predicate.getExpressions().add(cb.like(root.get("data").as(String.class), "%" + data + "%"));
                }
                if (StringUtils.isNotBlank(serialNumber)) {
                    predicate.getExpressions().add(cb.like(root.get("serialNumber").as(String.class), serialNumber));
                }
                if (StringUtils.isNotBlank(action)) {
                    predicate.getExpressions().add(cb.like(root.get("action").as(String.class), action));
                }
                return predicate;
            }
        };
        Sort sort = new Sort(Sort.Direction.DESC, "id"); //创建时间降序排序
        PageRequest pageRequest = PageRequest.of(pagination.getCurrent() - 1, pagination.getPageSize(), sort);
        return webMsgDao.findAll(specification, pageRequest);
    }

    public WebMsg  getByActionAndSerialNumberAndDataLike(String action,String serial,String data){
        return webMsgDao.getByActionAndSerialNumberAndDataLikeOrderByIdDesc(action, serial, data);
    }


    public List<WebMsg> getnewWebmsg(String serialNumber,String action,String data){
        return webMsgDao.getnewWebmsg(serialNumber, action, data);
    }
    /**
     * 保存消息 并发送
     * @param webMsg
     */
    public void saveAndSendMsg(WebMsg webMsg) throws FaceException {
        WebMsg webMessage = save(webMsg);
        String serialNumber = webMessage.getSerialNumber();
        sendMsg(serialNumber, webMessage);
    }

    /**
     * 向人脸机发送消息
     * @param serialNumber
     * @param webMsg
     */
    public void sendMsg(String serialNumber, WebMsg webMsg) throws FaceException {
        try {
            WebSocketServer.sendInfo(serialNumber, webMsg);
        } catch (Exception e) {
            log.error("往"+serialNumber+"人脸机，发送数据失败！"+e.getMessage());
            webMsg.setStatus(3);
            save(webMsg);
        }
    }


    /**
     * 根据信息id 查询webscoket的发送信息
     * @param id
     * @return
     */
    public WebMsg getWebMsg(Integer id) {
        return webMsgDao.getOne(id);
    }

    /**
     * 保存发送消息
     * @param webMsg
     */
    public WebMsg save(WebMsg webMsg) {
        return webMsgDao.save(webMsg);
    }



}
