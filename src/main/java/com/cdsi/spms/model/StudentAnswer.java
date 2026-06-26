package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class StudentAnswer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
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
