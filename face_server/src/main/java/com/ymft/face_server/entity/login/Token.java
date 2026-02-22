package com.ymft.face_server.entity.login;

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
	 * 登录用户id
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
	private Date lastRequestDate;

}
