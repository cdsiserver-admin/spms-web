package com.cdsi.spms.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class QuestionnaireDto {
	
	private long questionnaireId;
	private long examId;
	private String question;
	private String answer;
	private List<ChoiceDto> choiceList = new ArrayList<ChoiceDto>();
	
}
