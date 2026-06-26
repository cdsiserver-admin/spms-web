package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.EventRepository;
import com.cdsi.spms.dao.QuestionnaireRepository;
import com.cdsi.spms.dao.StudentExamRepository;
import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.EventDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.model.Event;
import com.cdsi.spms.model.Questionnaire;
import com.cdsi.spms.model.StudentExam;

import javassist.NotFoundException;

@Service
public class QuestionnaireServiceImpl implements QuestionnaireService {
	
	@Autowired private ModelMapper modelMapper;
	
	private QuestionnaireRepository questionnaireRepository;
	@Autowired
	public void setQuestionnaireRepository(QuestionnaireRepository questionnaireRepository) {
		this.questionnaireRepository = questionnaireRepository;
	}

	@Override
	public QuestionnaireDto save(QuestionnaireDto questionnaire) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<QuestionnaireDto> findAllByExamId(long examId) {
		List<Questionnaire> questions = questionnaireRepository.findAllByExamId(examId);
		List<QuestionnaireDto> result = questions.stream()
				.map(item -> modelMapper.map(item, QuestionnaireDto.class))
				.collect(Collectors.toList());
		return result;
	}

	@Override
	public List<QuestionnaireDto> saveAll(List<QuestionnaireDto> questionnaireList) {

		List<Questionnaire> questions = new ArrayList<Questionnaire>();
		
		for (QuestionnaireDto q : questionnaireList) {
			Questionnaire question = modelMapper.map(q, Questionnaire.class);
			questions.add(question);
		}
		
		List<Questionnaire> resultList = questionnaireRepository.saveAll(questions);
		List<QuestionnaireDto> resultDtoList = new ArrayList<QuestionnaireDto>();
		
		for (Questionnaire result : resultList) {
			QuestionnaireDto resultDto = modelMapper.map(result, QuestionnaireDto.class);
			resultDtoList.add(resultDto);
		}
		
		return resultDtoList;
	}

	

}
