package com.cdsi.spms.dto;

import javax.persistence.FetchType;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
public class SectionSubjectDto {

	private long sectionSubjectId;
	private long sectionId;
	private long subjectId;
	private long schoolYearId;
	
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubjectDto.class)
	private SubjectDto subjectDto;
	
	@ManyToOne(fetch = FetchType.EAGER, targetEntity=SectionDto.class)
	private SectionDto sectionDto;
	
	private int numOfStudents;
	private String sectionName;
	private String sectionIconLabel;
	private String subjectName;
	private String subjectIconLabel;
	
	private String teacherName;
	private String teacherIconLabel;
	
	private String homeworkCount;
	private String projectCount;
	private String examCount;
	
}
