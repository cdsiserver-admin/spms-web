package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.ChoiceService;
import com.cdsi.spms.service.ExamService;
import com.cdsi.spms.service.QuestionnaireService;
import com.cdsi.spms.util.ResponseConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/exams")
public class ExamController {

	@Autowired private ExamService examService;
	@Autowired private QuestionnaireService questionnaireService;
	@Autowired private ChoiceService choiceService;
	
	public void setExamService(ExamService examService) {
		this.examService = examService;
	}
	
	@PostMapping("/save")
	public String save(@Valid ExamDto examDto, HttpSession session) {
		
		UXMessage msg = new UXMessage();
		Actor actor = (Actor) session.getAttribute("actorObj");
		examDto.setSchoolId(actor.getSchoolId());
		examDto.setTeacherId(actor.getActorId());
		
		// Temp - needs UI field
		examDto.setExamType("Quiz");
		
		log.debug(String.format("Project submitted: %s", examDto));
		
		try {
		
			ExamDto exam = examService.save(examDto);
			List<QuestionnaireDto> questionList = examDto.getQuestionList();
			List<ChoiceDto> choiceListAll = new ArrayList<ChoiceDto>();
			
			for (QuestionnaireDto questionDto : questionList) {
				questionDto.setExamId(exam.getExamId());
				
				List<ChoiceDto> choiceList = questionDto.getChoiceList();
				
				for (ChoiceDto choice : choiceList) {
					if (choice.getChecked().equalsIgnoreCase("yes")) {
						questionDto.setAnswer(choice.getChoiceValue());
					}
				}
			}
			
			List<QuestionnaireDto> questionListSaved = examDto.getQuestionList();
			questionListSaved = questionnaireService.saveAll(questionList);
			
			int ctr = 0;
			
			for (QuestionnaireDto questionDto : questionList) {
				
				List<ChoiceDto> choiceList = questionDto.getChoiceList();
				for (ChoiceDto choice : choiceList) {
					choice.setQuestionnaireId(questionListSaved.get(ctr).getQuestionnaireId());
				}
				
				choiceListAll.addAll(choiceList);
				ctr++;
			}
			
			choiceService.saveAll(choiceListAll);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return "redirect:/teachers/exam";
	}
	
	@GetMapping("/findbyteacherid/{schoolId}/{teacherId}")
	public @ResponseBody ResponseEntity<List<ExamDto>> findByTeacherId(@PathVariable long schoolId, @PathVariable long teacherId) {
		return ResponseEntity.ok(examService.findBySchoolIdAndTeacherId(schoolId, teacherId));
	}
	
}
