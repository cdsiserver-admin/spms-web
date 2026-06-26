package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;

import lombok.Data;

@Entity
@Table(uniqueConstraints = {
		@UniqueConstraint(name = "unique_subject_name", columnNames = "subjectName")})
@Data
public class Subject {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long subjectId;
	@NotBlank(message = "Subject name must not be blank.")
	private String subjectName;
	private long schoolId;
	
}
