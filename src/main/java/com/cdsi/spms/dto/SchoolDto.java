package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class SchoolDto {

	private Integer schoolId;
	private String schoolName;
	private String address;
	private String landline;
	private String mobile;
	private String contactPerson;
	private byte[] logo;
	private String schoolPrefix;
	private String colorTheme;
}
