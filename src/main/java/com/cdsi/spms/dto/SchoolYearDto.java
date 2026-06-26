package com.cdsi.spms.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class SchoolYearDto {

	private long schoolYearId;
	private long schoolId;
	@NotBlank(message = "School year must not be blank.")
	private String schoolYearDesc;
	private String status = "INACTIVE";
}
