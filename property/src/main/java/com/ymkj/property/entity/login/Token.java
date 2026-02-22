package com.ymkj.property.entity.login;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "token")
public class Token {
	
	/**
	 * id
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	/**
	 * 登录后生成token
	 */
	private String oldToken;
	
	/**
	 * 登录后生成token
	 */
	private String token;

	/**
	 * 物业id
	 */
	private Integer propertyId;

	/**
	 * 登录用户id
	 */
	private Integer userId;

	/**
	 * 登录用户名
	 */
	private String username;

	/**
	 * 用户角色id
	 */
	private Integer roleId;
	
	/**
	 * 登录时ip地址
	 */
	private String ip;

	/**
	 * 最后请求时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastRequestDate;

}
