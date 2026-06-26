package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentAnswerDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.AssignExamForm;
import com.cdsi.spms.model.StudentExamForm;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.QuestionnaireService;
import com.cdsi.spms.service.StudentAnswerService;
import com.cdsi.spms.service.StudentExamService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.util.ResponseConstants;

@Controller
@RequestMapping("/studentexams")
public class StudentExamController {

	@Autowired private StudentExamService studentExamService;
	@Autowired private StudentSectionService studentSectionService;
	@Autowired private StudentAnswerService studentAnswerService;
	@Autowired private QuestionnaireService questionnaireService;
	
	public void setExamService(StudentExamService studentExamService) {
		this.studentExamService = studentExamService;
	}
	
	@PostMapping("/save")
	public String save(RedirectAttributes redirect, @Valid StudentExamDto examDto, HttpSession session) {		
		
		if(examDto.getScore() > 0) {
			examDto.setStatus("Taken");
			
			if (examDto.getScore() >= examDto.getPassingScore()) {
				examDto.setScoreStatus("Passed");
			} else {
				examDto.setScoreStatus("Failed");
			}
		}		
		
		studentExamService.save(examDto);
				
		redirect.addFlashAttribute("uxmessage",	new UXMessage("SUCCESS", ""));

		return "redirect:/teachers/examindividualdetails/"+examDto.getStudentExamId();

	}
	
	@PostMapping("/saveStudent")
	public String saveStudent(RedirectAttributes redirect, @Valid StudentExamDto examDto, HttpSession session) {
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		List<QuestionnaireDto> questionList = examDto.getQuestionList();
		
		List<StudentAnswerDto> studentAnswerList = new ArrayList<StudentAnswerDto>();
		
		int correctAnswerCtr = 0;
		
		for (QuestionnaireDto questionDto : questionList) {
			
			StudentAnswerDto studentAnswer = studentAnswerService.findByQuestionnaireIdAndStudentId(questionDto.getQuestionnaireId(), actor.getActorId());
			
			if (studentAnswer == null) {
				studentAnswer = new StudentAnswerDto();
				studentAnswer.setExamId(questionDto.getExamId());
				studentAnswer.setQuestionnaireId(questionDto.getQuestionnaireId());
				studentAnswer.setQuestion(questionDto.getQuestion());
				studentAnswer.setCorrectValue(questionDto.getAnswer());
				studentAnswer.setCorrectText(questionDto.getAnswer());
				studentAnswer.setSchoolId(examDto.getSchoolId());
				studentAnswer.setSectionId(examDto.getSectionId());
				studentAnswer.setStudentId(actor.getActorId());
				studentAnswer.setSchoolYearId(actor.getActiveSchoolYearId());
				studentAnswer.setStatus("Created");
			} else {
				List<ChoiceDto> choiceList = questionDto.getChoiceList();
				
				for (ChoiceDto choice : choiceList) {
					
					//System.out.println("Choice: " + choice.getChoiceValue() + " >> " + choice.getChecked() + " >> " + choice.getChoiceText());
					
					if (choice.getChecked().equalsIgnoreCase("yes")) {
						studentAnswer.setAnswerValue(choice.getChoiceValue());
						studentAnswer.setAnswerText(choice.getChoiceText());
						
						if (choice.getChoiceValue().equalsIgnoreCase(studentAnswer.getCorrectValue())) {
							studentAnswer.setCorrect(true);
							correctAnswerCtr++;
						} else {
							studentAnswer.setCorrect(false);
						}
					}
				}
				studentAnswer.setStatus("Completed");
			}
			
			studentAnswerList.add(studentAnswer);
		}
		
		examDto.setScore(correctAnswerCtr);
		examDto.setStatus("Taken");
		
		//For now always set scoreStatus to Submitted if student submits
		examDto.setScoreStatus("Submitted");
		
//		if (correctAnswerCtr >= examDto.getPassingScore()) {
//			examDto.setScoreStatus("Passed");
//		} else {
//			examDto.setScoreStatus("Failed");
//		}
		
		try {
			studentExamService.save(examDto);
			studentAnswerService.saveAll(studentAnswerList);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		
		redirect.addFlashAttribute("uxmessage",	new UXMessage("SUCCESS", ""));
//		System.out.println("examDto.getSubjectId() " + examDto.getSubjectId());
//		return "redirect:/students/subject_dashboard/" + examDto.getSubjectId();
		return "redirect:/students/exam/viewdetails/"+examDto.getStudentExamId();
		//students/exam/viewdetails/56
//		return "redirect:/teachers/examindividualdetails/"+examDto.getStudentExamId();
	}
	
	@PostMapping("/saveAll")
	public String saveAll(@Valid @ModelAttribute("studentExamform") StudentExamForm studentExamForm, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		for (StudentExamDto se : studentExamForm.getStudentExamList()) {
			se.setExamDate(studentExamForm.getExamDate());
		}
		
		//System.out.println("studentExamForm.getStudentExamId(): " + studentExamForm.getStudentExamId());
		StudentExamDto studentSectionExam = studentExamService.findByStudentExamId(studentExamForm.getStudentExamId());
		studentSectionExam.setExamDate(studentExamForm.getExamDate());
		
		try {
			studentExamService.save(studentSectionExam);
			studentExamService.saveAll(studentExamForm.getStudentExamList());
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
//		return "redirect:/teachers/exam/assignment";
		return "redirect:/teachers/examsectiondetails/"+studentExamForm.getStudentExamId();
	}
	
	@PostMapping("/assign")
	public String assign(@Valid @ModelAttribute("assignExamform") AssignExamForm assignExamForm, HttpSession session) {

		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolYearId = actor.getActiveSchoolYearId();
		
		UXMessage msg = new UXMessage();
		
		// This will be the object list that will be passed to saveAll()
		List<StudentExamDto> studentExamList = new ArrayList<StudentExamDto>();
		List<StudentAnswerDto> studentAnswerList = new ArrayList<StudentAnswerDto>();
		
		// For Section assignment
		for (SectionDto section : assignExamForm.getSectionList()) {
			// Get all selected sections from the list of checkboxes in the UI
			if (section.isChecked()) {
				// Check if this exam has already been assigned to the section, if YES, skip 
				List<StudentExamDto> shSec = studentExamService.findByExamIdAndSectionIdAndSchoolYearId(
						assignExamForm.getExamId(), section.getSectionId(), schoolYearId);
				if (shSec != null && shSec.size() > 0) {
					continue;
				}
				
				System.out.println(">>>>>> Highest score: " + assignExamForm.getHighestScore());
				
				// Create the section dummy object
				StudentExamDto sectionExam = new StudentExamDto();
				sectionExam.setStudentId(0L);
				sectionExam.setExamId(assignExamForm.getExamId());
				sectionExam.setSchoolYearId(schoolYearId);
				sectionExam.setSectionId(section.getSectionId());
				sectionExam.setStatus("Not Taken");
				sectionExam.setAssignmentType("S");
				sectionExam.setExamDate(assignExamForm.getExamDate());
				sectionExam.setScore(0);
				sectionExam.setPassingScore(assignExamForm.getPassingScore());
				sectionExam.setHighestScore(assignExamForm.getHighestScore());
				sectionExam.setMessageThreadId(0L);
				studentExamList.add(sectionExam);
				
				// Obtain all the students of that section
				List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
				
				for (StudentSectionDto studentSection : studentSectionList) {
					StudentExamDto studentExam = new StudentExamDto();
					
					// Check if this exam has already been assigned to the specific student, if YES, update the entry and change assignment type to 'S'
					List<StudentExamDto> shStu = studentExamService.findByExamIdAndStudentIdAndSchoolYearId(
							assignExamForm.getExamId(), studentSection.getStudentId(), schoolYearId);
					if (shStu != null && shStu.size() > 0) {
						studentExam.setStudentExamId(shStu.get(0).getStudentExamId());
					} 
					
					// Populate the student exam data
					studentExam.setStudentId(studentSection.getStudentId());
					studentExam.setExamId(assignExamForm.getExamId());
					studentExam.setSchoolYearId(schoolYearId);
					studentExam.setSectionId(section.getSectionId());
					studentExam.setStatus("Not Taken");
					studentExam.setAssignmentType("S");
					studentExam.setExamDate(assignExamForm.getExamDate());
					studentExam.setScore(0);
					studentExam.setPassingScore(assignExamForm.getPassingScore());
					studentExam.setHighestScore(assignExamForm.getHighestScore());
					studentExam.setScoreStatus("Not Submitted");
					studentExam.setMessageThreadId(0L);
					
					// Insert student answer entries
					List<QuestionnaireDto> questionList = questionnaireService.findAllByExamId(studentExam.getExamId());
							
					if (questionList != null && questionList.size() > 0) {
						for (QuestionnaireDto questionDto : questionList) {
							StudentAnswerDto studentAnswer = new StudentAnswerDto();
							studentAnswer.setExamId(questionDto.getExamId());
							studentAnswer.setQuestionnaireId(questionDto.getQuestionnaireId());
							studentAnswer.setQuestion(questionDto.getQuestion());
							studentAnswer.setCorrectValue(questionDto.getAnswer());
							studentAnswer.setCorrectText(questionDto.getAnswer());
							studentAnswer.setSchoolId(actor.getSchoolId());
							studentAnswer.setSectionId(studentExam.getSectionId());
							studentAnswer.setStudentId(studentExam.getStudentId());
							studentAnswer.setSchoolYearId(actor.getActiveSchoolYearId());
							studentAnswer.setStatus("Created");
							studentAnswerList.add(studentAnswer);
						}
					}
					
					
					studentExamList.add(studentExam);
				}
			}
		}
		
		// For individual student assignment
		for (StudentDto student : assignExamForm.getStudentList()) {
			// Get all selected students from the list of checkboxes in the UI
			if (student.isChecked()) {
				StudentExamDto studentExam = new StudentExamDto();
				
				// Check if this exam has already been assigned to the student, if YES, skip 
				List<StudentExamDto> shStu = studentExamService.findByExamIdAndStudentIdAndSchoolYearId(
						assignExamForm.getExamId(), student.getStudentId(), schoolYearId);
				if (shStu != null && shStu.size() > 0) {
					continue;
				}
				
				StudentSectionDto studentSection = studentSectionService.findByStudentIdAndSchoolYearId(student.getStudentId(), schoolYearId);
				
				// Populate the student exam data
				studentExam.setStudentId(student.getStudentId());
				studentExam.setExamId(assignExamForm.getExamId());
				studentExam.setSchoolYearId(schoolYearId);
				studentExam.setSectionId(studentSection.getSectionId());
				studentExam.setStatus("Not Taken");
				studentExam.setAssignmentType("I");
				studentExam.setExamDate(assignExamForm.getExamDate());
				studentExam.setScore(0);
				studentExam.setPassingScore(assignExamForm.getPassingScore());
				studentExam.setHighestScore(assignExamForm.getHighestScore());
				studentExam.setScoreStatus("Not Submitted");
				studentExam.setMessageThreadId(0L);
				
				// Insert student answer entries
				List<QuestionnaireDto> questionList = questionnaireService.findAllByExamId(studentExam.getExamId());
						
				if (questionList != null && questionList.size() > 0) {
					for (QuestionnaireDto questionDto : questionList) {
						StudentAnswerDto studentAnswer = new StudentAnswerDto();
						studentAnswer.setExamId(questionDto.getExamId());
						studentAnswer.setQuestionnaireId(questionDto.getQuestionnaireId());
						studentAnswer.setQuestion(questionDto.getQuestion());
						studentAnswer.setCorrectValue(questionDto.getAnswer());
						studentAnswer.setCorrectText(questionDto.getAnswer());
						studentAnswer.setSchoolId(actor.getSchoolId());
						studentAnswer.setSectionId(studentExam.getSectionId());
						studentAnswer.setStudentId(studentExam.getStudentId());
						studentAnswer.setSchoolYearId(actor.getActiveSchoolYearId());
						studentAnswer.setStatus("Created");
						studentAnswerList.add(studentAnswer);
					}
				}
				
				studentExamList.add(studentExam);
			}
		}
		
		/* TODO:
		 * 1. Fetch all section ids
		 * 2. Fetch all studentIds per section
		 * 3. Loop through each section then inside, loop through each student
		 * 4. Check if the exam has already been assigned to the student, no need to assign
		 */
		
		try {
			studentExamService.saveAll(studentExamList);
			studentAnswerService.saveAll(studentAnswerList);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/exam/";
	}
}
