package com.cdsi.spms.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class SubjectDto {

	private long subjectId;
	@NotBlank(message = "Subject name must not be blank.")
	private String subjectName;
	private long schoolId;
}
