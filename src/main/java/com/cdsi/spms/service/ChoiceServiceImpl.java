package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ChoiceRepository;
import com.cdsi.spms.dao.EventRepository;
import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.EventDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.model.Choice;
import com.cdsi.spms.model.Event;
import com.cdsi.spms.model.Questionnaire;

import javassist.NotFoundException;

@Service
public class ChoiceServiceImpl implements ChoiceService {
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	ChoiceRepository choiceRepository;

	@Override
	public ChoiceDto save(ChoiceDto choice) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<ChoiceDto> saveAll(List<ChoiceDto> choiceList) {
		
		List<Choice> choices = new ArrayList<Choice>();
		
		for (ChoiceDto ch : choiceList) {
			Choice choice = modelMapper.map(ch, Choice.class);
			choices.add(choice);
		}
		
		List<Choice> resultList = choiceRepository.saveAll(choices);
		List<ChoiceDto> resultDtoList = new ArrayList<ChoiceDto>();
		
		for (Choice result : resultList) {
			ChoiceDto resultDto = modelMapper.map(result, ChoiceDto.class);
			resultDtoList.add(resultDto);
		}
		
		return resultDtoList;
	}

	@Override
	public List<ChoiceDto> findAllByQuestionnaireId(long questionnaireId) throws NotFoundException {
		List<Choice> questions = choiceRepository.findAllByQuestionnaireId(questionnaireId);
		List<ChoiceDto> result = questions.stream()
				.map(item -> modelMapper.map(item, ChoiceDto.class))
				.collect(Collectors.toList());
		return result;
	}

	

}
