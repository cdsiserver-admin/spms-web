package com.cdsi.spms.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class StudentExamDto {

	private Long studentExamId;
	private Long studentId;
	private Long examId;
	private Long schoolYearId;
	private Long sectionId;
	private String assignmentType;
	private String status;
	private String examDate;
	private Integer score;
	private Integer passingScore;
	private Integer highestScore;
	private String scoreStatus;
	private Long messageThreadId;
	
	private Long subjectId;
	private Long teacherId;
	private Long schoolId;
	
	private String assignmentTypeName;
	private String assignedTo;
	private String examType;
	private String examTitle;
	private String subjectName;
	private String sectionName;
	private String title;
	private String description;
	private String taken;
	private boolean checked;
	private boolean hasQuestions;
	private boolean beyondExamDate;
	
	private List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
}
