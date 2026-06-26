package com.cdsi.spms.dto.changepassword;

import lombok.Data;

@Data
public class ChangePasswordDto {

	private String email;
	private Long schoolId;
	private Long actorId;
	private String actorRole;
	private String forgotPasswordToken;
	private String tokenStatus;
	private String dateCreation;
	
	// this is for changing password
	private String oldPassword;
	private String newPassword;
	private String confirmNewPassword;
	
}
