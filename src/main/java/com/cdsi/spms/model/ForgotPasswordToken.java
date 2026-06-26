package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class ForgotPasswordToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String email;
	private Long schoolId;
	private Long actorId;
	private String actorRole;
	private String forgotPasswordToken;
	private String tokenStatus;
	private String dateCreation;
	
}
