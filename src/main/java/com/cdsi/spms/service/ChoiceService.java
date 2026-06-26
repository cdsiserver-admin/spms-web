package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.ChoiceDto;

import javassist.NotFoundException;

public interface ChoiceService {

	ChoiceDto save(ChoiceDto choice);
	List<ChoiceDto> saveAll(List<ChoiceDto> choiceList);
	List<ChoiceDto> findAllByQuestionnaireId(long questionnaireId) throws NotFoundException;
}
