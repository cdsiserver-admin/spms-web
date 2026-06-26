package com.cdsi.spms.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class ProjectDto {

	private Long projectId;
	private Long schoolId;
	private Long teacherId;
	private Long subjectId;
	private String projectTitle;
	private String projectDescription;
	
	private String subjectName;
	
	private List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
}
