package com.cdsi.spms.service;

import com.cdsi.spms.dto.changepassword.ChangePasswordDto;

public interface ChangePasswordService {

	public ChangePasswordDto requestForgotPassword(ChangePasswordDto forgotPasswordDto) throws Exception;

	public ChangePasswordDto findRequestByToken(String token) throws Exception;

	public void changePassword(ChangePasswordDto changePasswordDto) throws Exception;
	
	public boolean oldPasswordChecker(ChangePasswordDto changePasswordDto) throws Exception;

}
