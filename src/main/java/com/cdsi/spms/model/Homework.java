package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.NotBlank;

import lombok.Data;

@Entity
@Data
public class Homework {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long homeworkId;
	private Long schoolId;
	private Long teacherId;
	private Long subjectId;
	@NotBlank(message = "Homework title is required.")
	private String homeworkTitle;
	private String homeworkDescription;
	
}
