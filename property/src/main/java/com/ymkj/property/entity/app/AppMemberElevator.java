package com.ymkj.property.entity.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

/**
 * @Author: jianshuai
 * @Date: 2020-02-27 09:34
 */
@Data
@Entity
@Table(name = "app_member_elevator")
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class AppMemberElevator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;
    /**
     * app会员id
     */
    private Integer appMemberId;
    /**
     * 电梯的id
     */
    private Integer elevatorId;
}
