package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class TeacherSubject {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long teacherSubjectId;
	private long teacherId;
	private long subjectId;
	private long sectionId;
	private String status;
	
}
