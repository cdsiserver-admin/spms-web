package com.cdsi.spms.model;

import java.util.ArrayList;
import java.util.List;

import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.QuestionnaireDto;

import lombok.Data;

@Data
public class QuestionnaireForm {
	
	private List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
	private List<ChoiceDto> choiceList = new ArrayList<ChoiceDto>();
}
