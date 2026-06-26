package com.cdsi.spms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TeacherSubjectDto {

	private long teacherSubjectId;
	private long teacherId;
	private long subjectId;
	private long sectionId;
	private String status = "A";
	private long schoolYearId;
	
	private SubjectDto subjectDto;
	private TeacherDto teacherDto;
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
	private String sectionClassUrl;
	
	
	
	// add schoolYear ID after the DEMO, then search by schoolYearId, sectionId, and teacherId/subjectId.
	// private long schoolYearId;
	
}
