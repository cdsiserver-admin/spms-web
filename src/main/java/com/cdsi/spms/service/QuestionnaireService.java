package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.QuestionnaireDto;

import javassist.NotFoundException;

public interface QuestionnaireService {

	QuestionnaireDto save(QuestionnaireDto questionnaire);
	List<QuestionnaireDto> saveAll(List<QuestionnaireDto> questionnaireList);
	List<QuestionnaireDto> findAllByExamId(long examId);
}
