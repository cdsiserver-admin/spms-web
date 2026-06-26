package com.cdsi.spms.model;

import java.util.ArrayList;
import java.util.List;

import com.cdsi.spms.dto.StudentExamDto;

import lombok.Data;

@Data
public class StudentExamForm {
	
	private List<StudentExamDto> studentExamList = new ArrayList<StudentExamDto>();
	private StudentExamDto studentExamSectionObject;
	private Integer scoreToApply;
	private String pressedButton;
	private long studentExamId;
	private String examDate;
}
