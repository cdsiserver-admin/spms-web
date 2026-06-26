package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class LoginForm {

	private long schoolId;
	private String username;
	private String password;
}
