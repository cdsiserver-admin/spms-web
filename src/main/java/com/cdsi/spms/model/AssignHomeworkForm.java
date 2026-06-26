package com.cdsi.spms.model;

import java.util.ArrayList;
import java.util.List;

import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentHomeworkDto;

import lombok.Data;

@Data
public class AssignHomeworkForm {
	
	// List of sections that will be assigned to the homework
	private List<SectionDto> sectionList = new ArrayList<SectionDto>();
	
	// List of student ids that will be assigned to the homework
	private List<StudentDto> studentList = new ArrayList<StudentDto>();
	
	private Long homeworkId;
	private String submissionDate;
	private int passingScore;
	private int highestScore;
}
