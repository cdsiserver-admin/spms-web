package com.cdsi.spms.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class HomeworkDto {

	private Long homeworkId;
	private Long schoolId;
	private Long teacherId;
	private Long subjectId;
	private String homeworkTitle;
	private String homeworkDescription;
	
	private String subjectName;
	
	private List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
}
