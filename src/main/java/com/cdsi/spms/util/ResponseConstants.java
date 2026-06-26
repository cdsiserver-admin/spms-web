package com.cdsi.spms.util;

public class ResponseConstants {

	public static final String SUCCESS_CODE = "SUCCESS";
	public static final String SUCCESS_SAVED = "Successfully saved.";
	public static final String SUCCESS_UPDATED = "Successfully updated.";
	public static final String SUCCESS_ASSIGN_STUDENT = "Successfully assigned student.";
	public static final String SUCCESS_PASSWORD_CHANGED = "Your password has been changed successfully.";
	
	public static final String ERROR_CODE = "ERROR";
	public static final String ERROR_GENERIC_CODE = "ERROR_GENERIC";
	public static final String ERROR_GENERIC = "Internal service error.";
	
	public static final String ERROR_USERNAME_EXIST_CODE = "ERROR_USERNAME_EXIST";
	public static final String ERROR_USERNAME_EXIST = "Username already exists.";
	
	public static final String ERROR_SCHOOL_YEAR_ID_NOT_EXIST_CODE = "SCHOOL_YEAR_ID_NOT_EXIST";
	public static final String ERROR_SCHOOL_YEAR_ID_NOT_EXIST = "School Year cannot be found.";
	
	public static final String ERROR_PARENT_ID_DOES_NOT_EXIST_CODE = "PARENT_ID_NOT_EXIST";
	public static final String ERROR_PARENT_DOES_NOT_EXIST = "Parent cannot be found";
	
	public static final String ERROR_LRNID_ALREADY_EXISTS_CODE = "LRN_ID_EXISTS";
	public static final String ERROR_LRNID_ALREADY_EXISTS = "LRN ID already exists.";
	
	public static final String ERROR_STUDENT_DOES_NOT_EXIST_CODE = "STUDENT_DOES_NOT_EXIST";
	public static final String ERROR_STUDENT_DOES_NOT_EXIST = "Student cannot be found.";
	
	public static final String ERROR_TEACHER_DOES_NOT_EXIST_CODE = "TEACHER_DOES_NOT_EXIST";
	public static final String ERROR_TEACHER_DOES_NOT_EXIST = "Teacher cannot be found.";
	
	public static final String ERROR_SUBJECT_DOES_NOT_EXIST_CODE = "SUBJECT_DOES_NOT_EXIST";
	public static final String ERROR_SUBJECT_DOES_NOT_EXIST = "Subject cannot be found.";
	
	public static final String ERROR_HOMEWORK_DOES_NOT_EXIST_CODE = "HOMEOWRK_DOES_NOT_EXIST";
	public static final String ERROR_HOMEWORK_DOES_NOT_EXIST = "Homework cannot be found.";
	
	public static final String ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT_CODE = "STUDENT_ALREADY_ASSIGNED_TO_PARENT";
	public static final String ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT = "Student is already added in the selected parent.";
	
	public static final String ERROR_OLD_PASSWORD_NOT_MATCH_CODE = "INCORRECT_OLD_PASSWORD";
	public static final String ERROR_OLD_PASSWORD_NOT_MATCH = "Incorrect old password";
	
	public static final String ERROR_EMAIL_NOT_EXIST_CODE = "EMAIL_NOT_EXIST";
	public static final String ERROR_EMAIL_NOT_EXIST = "Email address does not exist.";
	
	public static final String ERROR_FORGOT_PASSWORD_TOKEN_NOT_FOUND_CODE = "INVALID_FORGOT_PASSWORD_TOKEN";
	public static final String ERROR_FORGOT_PASSWORD_TOKEN_NOT_FOUND = "Invalid forgot password token.";
	
	public static final String ERROR_INCORRECT_PASSWORD_CODE = "INCORRECT_PASSWORD";
	public static final String ERROR_INCORRECT_OLD_PASSWORD = "Old password is incorrect.";
	public static final String ERROR_INCORRECT_PASSWORD_INPUTED = "Incorrect password.";
	
	public static final String ERROR_INVALID_PASSWORD_CODE = "INVALID_PASSWORD";
	public static final String ERROR_SAME_OLD_PASSWORD_AND_NEW_PASSWORD = "New password should not same with old password";
}
