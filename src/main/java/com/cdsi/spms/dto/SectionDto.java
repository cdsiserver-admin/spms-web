package com.cdsi.spms.dto;

import javax.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class SectionDto {

	private long sectionId;
	private long schoolId;
	@NotBlank(message = "Section name must not be blank.")
	private String sectionName;
	private long teacherId;
	
	private boolean checked;
	private String sectionClassUrl;
}
