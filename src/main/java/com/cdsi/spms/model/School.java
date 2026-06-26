package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.NotBlank;

import lombok.Data;

@Entity
@Data
public class School {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long schoolId;
	@NotBlank
	private String schoolName;
	private String address;
	private String landline;
	private String mobile;
	private String contactPerson;
	private String logo;
	private String schoolPrefix;
	private String colorTheme;
	
}
