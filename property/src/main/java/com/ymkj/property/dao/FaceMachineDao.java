package com.ymkj.property.dao;

import com.ymkj.property.entity.FaceMachine;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @author zhengyue
 * @data 2019-07-24 13:39
 */
public interface FaceMachineDao extends JpaRepository<FaceMachine, Integer>, JpaSpecificationExecutor<FaceMachine> {

    /**
     * 根据人脸机序列号 查询人脸机
     *
     * @param serialNumber
     * @return
     */
    FaceMachine findBySerialNumber(String serialNumber);

    /**
     * 根据ids 查询names
     *
     * @param list
     * @return
     */
    @Query(value = "select fm.name as names from FaceMachine fm where id in (?1)")
    List<String> findNamesByIds(List<Integer> list);

    /**
     * 根据ids 查询位置
     *
     * @param list
     * @return
     */
    @Query(value = "select fm.position as positions from FaceMachine fm where id in (?1)")
    List<String> findPositionByIds(List<Integer> list);


    /**
     * 根据人脸机序列号查询人脸机信息
     * @param list
     * @return
     */
    @Query(value = "select fm as positions from FaceMachine fm where serialNumber in (?1)")
    List<FaceMachine> getAllFaceMachine(List<String> list);

    /**
     * 根据id 查询人脸机序列号
     *
     * @param list
     * @return
     */
    @Query(value = "select fm.serialNumber from FaceMachine fm where id in (?1)")
    List<String> findSerialNumbersByIds(List<Integer> list);

    /**
     * 查询所有物业id
     *
     * @param propertyId
     * @return
     */
    List<FaceMachine> findAllByPropertyId(Integer propertyId);

    /**
     * 更新人脸机的状态
     *
     * @param serialNumber
     * @param status
     * @return
     */
    @Query("update FaceMachine f set f.status=?2 where f.serialNumber=?1")
    int updateStatusBySerialNumber(String serialNumber, Integer status);

    /**
     * 查询该物业下所有的人脸机列表
     *
     * @param propertyId 物业id
     * @return 返回人脸机列表
     */
    List<FaceMachine> getByPropertyIdAndStatus(Integer propertyId, Integer status, Pageable pageable);

    /**
     * 查询公司或家庭的人脸机
     *
     * @param propertyId
     * @param thirdPropertyId
     * @return
     */
    @Query("select m from FaceMachine  m where m.propertyId = ?1 and m.thirdProperty in (?2)")
    List<FaceMachine> getByPropertyIdAndThirdProperty(Integer propertyId, String thirdPropertyId);


    @Query("select m from FaceMachine  m where  m.thirdProperty like '%?1%'")
    List<FaceMachine> getByThirdPropertyLike(String thirdPropertyId);

//    @Query(value = "SELECT * from face_machine m WHERE  m.third_property in (:styleIds)",nativeQuery = true)
//    List<FaceMachine> getByThirdProperty(@Param("styleIds")Integer propertyId);

    FaceMachine getBySerialNumber(String serialNumber);


}
