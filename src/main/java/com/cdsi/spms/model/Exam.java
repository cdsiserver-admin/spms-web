package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Exam {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long examId;
	private long schoolId;
	private long teacherId;
	private long subjectId;
	private String examType;
	private String examTitle;
	private String examDescription;
	
}
