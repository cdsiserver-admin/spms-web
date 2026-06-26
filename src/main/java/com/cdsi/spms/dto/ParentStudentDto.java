package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class ParentStudentDto {
	private Long parentStudentId;
	private Long schoolId;
	private Long parentId;
	private Long studentId;
	
	private String studentFirstName;
	private String studentLastName;
	private Integer studentGradeLevel;
	private String studentSection;
	
}
