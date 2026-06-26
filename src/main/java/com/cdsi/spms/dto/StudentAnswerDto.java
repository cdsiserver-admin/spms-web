package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class StudentAnswerDto {
	
	private long studentAnswerId;
	private long questionnaireId;
	private long examId;
	private String question;
	private String answerValue;
	private String answerText;
	private String correctValue;
	private String correctText;
	private boolean correct;
	private String status;
	private long studentId;
	private long schoolId;
	private long schoolYearId;
	private long sectionId;
}
