package com.cdsi.spms.model;

import java.util.ArrayList;
import java.util.List;

import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentProjectDto;

import lombok.Data;

@Data
public class StudentProjectForm {
	
	private List<StudentProjectDto> studentProjectList = new ArrayList<StudentProjectDto>();
	private StudentProjectDto studentProjectSectionObject;
	private Integer scoreToApply;
	private String pressedButton;
	private long studentProjectId;
	private String submissionDate;
}
