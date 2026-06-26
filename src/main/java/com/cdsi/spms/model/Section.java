package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;

import lombok.Data;

@Entity
@Data
public class Section {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long sectionId;
	private long schoolId;
	@NotBlank
	private String sectionName;
	//private long adviser;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "teacherId")
	Teacher adviser;
	private String sectionClassUrl;
}
