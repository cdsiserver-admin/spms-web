package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Choice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long choiceId;
	private long questionnaireId;
	private String choiceText;
	private String choiceValue;
	
}
