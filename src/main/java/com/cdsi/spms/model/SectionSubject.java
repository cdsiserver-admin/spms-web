package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class SectionSubject {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long sectionSubjectId;
	private long sectionId;
	private long subjectId;
	private long schoolYearId;
	
}
