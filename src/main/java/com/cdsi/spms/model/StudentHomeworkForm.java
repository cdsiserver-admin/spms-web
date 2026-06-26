package com.cdsi.spms.model;

import java.util.ArrayList;
import java.util.List;

import com.cdsi.spms.dto.StudentHomeworkDto;

import lombok.Data;

@Data
public class StudentHomeworkForm {
	
	private List<StudentHomeworkDto> studentHomeworkList = new ArrayList<StudentHomeworkDto>();
	private StudentHomeworkDto studentHomeworkSectionObject;
	private Integer scoreToApply;
	private String pressedButton;
	private long studentHomeworkId;
	private String submissionDate;
}
