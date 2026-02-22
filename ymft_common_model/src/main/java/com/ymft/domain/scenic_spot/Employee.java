package com.ymft.domain.scenic_spot;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 员工
 */
@Entity
@Table(name = "employee")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class Employee implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(hidden = true)
    private Integer id;
    /**
     * 所属 景区id
     */
    private String scenicSpotId;
    /**
     * 所属 景区name
     */
    private String scenicSpotName;
    /**
     * 部门id
     */
    private Integer departmentId;
    /**
     * 部门name
     */
    private String departmentName;
    /**
     * 职位
     */
    private String jobName;
    /**
     * 员工名
     */
    private String name;
    /**
     * 员工电话
     */
    private String phone;
    /**
     * 人脸图片
     */
    private String img;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2019-03-07 08:00:00")
    private Date startTime;
    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(example = "2020-03-07 22:00:00")
    private Date endTime;

    @ApiModelProperty(hidden = true)
    private Date createTime;


}
