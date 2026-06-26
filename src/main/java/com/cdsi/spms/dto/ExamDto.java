package com.cdsi.spms.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class ExamDto {
	
	private Long examId;
	private Long schoolId;
	private Long teacherId;
	private Long subjectId;
	private String examType;
	private String examTitle;
	private String examDescription;
	
	private List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
	
	private String subjectName;
	
	private List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
}
