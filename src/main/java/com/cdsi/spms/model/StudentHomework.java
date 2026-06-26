package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class StudentHomework {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long studentHomeworkId;
	private Long homeworkId;
	private Long studentId;
	private Long schoolYearId;
	private Long sectionId;
	private String assignmentType;
	private String status;
	private String submissionDate;
	private Integer score;
	private Integer passingScore;
	private Integer highestScore;
	private String scoreStatus;
	private Long messageThreadId;
	
}
