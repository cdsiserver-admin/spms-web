package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class ChoiceDto {
	
	private long choiceId;
	private long questionnaireId;
	private String choiceText;
	private String choiceValue;
	
	private String checked;
}
