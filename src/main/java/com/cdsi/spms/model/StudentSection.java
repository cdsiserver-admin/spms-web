package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class StudentSection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long studentSectionId;
	private long studentId;
	private long sectionId;
	private long schoolYearId;
	
}
