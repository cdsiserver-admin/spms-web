package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class StudentSectionDto {

	private long studentSectionId;
	private long studentId;
	private StudentDto student;
	private long sectionId;
	private SectionDto section;
	private long schoolYearId;
	
	private String photo;
	private String fullName;
	private String sectionName;
	private int totalProjects;
	private int totalHomeworks;
	private int totalExams;
	
	private int submittedProjects;
	private int completedHomeworks;
	private int completedExams;
}
