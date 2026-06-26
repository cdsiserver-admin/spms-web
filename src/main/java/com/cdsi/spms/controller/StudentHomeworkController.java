package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.AssignHomeworkForm;
import com.cdsi.spms.model.StudentHomeworkForm;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.StudentHomeworkService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.util.ResponseConstants;

@Controller
@RequestMapping(value = "/studenthomeworks")
public class StudentHomeworkController {

	@Autowired
	private StudentHomeworkService studentHomeworkService;
	
	@Autowired
	private StudentSectionService studentSectionService; 
	
	@PostMapping("/save")
	public String save(RedirectAttributes redirect, @Valid StudentHomeworkDto studentHomeworkDto, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		try {
			int score = studentHomeworkDto.getScore() != null ? studentHomeworkDto.getScore() : 0;
			int passingScore = studentHomeworkDto.getPassingScore() != null ? studentHomeworkDto.getPassingScore() : 0;
			
			if(score == 0) {
				studentHomeworkDto.setScoreStatus("Not Submitted");
			} else if(score >= passingScore) {
				studentHomeworkDto.setScoreStatus("Passed");
			} else {
				studentHomeworkDto.setScoreStatus("Failed");
			}
			
			studentHomeworkService.save(studentHomeworkDto);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		redirect.addFlashAttribute("uxmessage",	new UXMessage("SUCCESS", ""));
		//model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));		
		//return "teacher_homework_individual_details";
		
		return "redirect:/teachers/homeworkindividualdetails/"+studentHomeworkDto.getStudentHomeworkId();
	}
	
	@PostMapping("/saveAll")
	public String saveAll(@Valid @ModelAttribute("studentHomeworkform") StudentHomeworkForm studentHomeworkForm, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		for (StudentHomeworkDto sh : studentHomeworkForm.getStudentHomeworkList()) {
			sh.setSubmissionDate(studentHomeworkForm.getSubmissionDate());
		}
		
		System.out.println("studentHomeworkForm.getStudentHomeworkId(): " + studentHomeworkForm.getStudentHomeworkId());
		StudentHomeworkDto studentSectionHomework = studentHomeworkService.findByStudentHomeworkId(studentHomeworkForm.getStudentHomeworkId());
		studentSectionHomework.setSubmissionDate(studentHomeworkForm.getSubmissionDate());
		
		try {
			studentHomeworkService.save(studentSectionHomework);
			studentHomeworkService.saveAll(studentHomeworkForm.getStudentHomeworkList());
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
//		return "redirect:/teachers/homework/assignment/" + actor.getActorId();
		return "redirect:/teachers/homeworksectiondetails/" + studentHomeworkForm.getStudentHomeworkId();
	}
	
	@PostMapping("/assign")
	public String assign(@Valid @ModelAttribute("assignHomeworkform") AssignHomeworkForm assignHomeworkForm, HttpSession session) {

		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolYearId = actor.getActiveSchoolYearId();
		
		UXMessage msg = new UXMessage();
		
		// This will be the object list that will be passed to saveAll()
		List<StudentHomeworkDto> studentHomeworkList = new ArrayList<StudentHomeworkDto>();
		
		// For Section assignment
		for (SectionDto section : assignHomeworkForm.getSectionList()) {
			
			// Get all selected sections from the list of checkboxes in the UI
			if (section.isChecked()) {
				
				// Check if this homework has already been assigned to the section, if YES, skip 
				List<StudentHomeworkDto> shSec = studentHomeworkService.findByHomeworkIdAndSectionIdAndSchoolYearId(
						assignHomeworkForm.getHomeworkId(), section.getSectionId(), schoolYearId);
				if (shSec != null && shSec.size() > 0) {
					continue;
				}
				
				// Create the section dummy object
				StudentHomeworkDto sectionHomework = new StudentHomeworkDto();
				sectionHomework.setStudentId(0L);
				sectionHomework.setHomeworkId(assignHomeworkForm.getHomeworkId());
				sectionHomework.setSchoolYearId(schoolYearId);
				sectionHomework.setSectionId(section.getSectionId());
				sectionHomework.setStatus("Not Submitted");
				sectionHomework.setAssignmentType("S");
				sectionHomework.setSubmissionDate(assignHomeworkForm.getSubmissionDate());
				sectionHomework.setScore(0);
				sectionHomework.setPassingScore(assignHomeworkForm.getPassingScore());
				sectionHomework.setHighestScore(assignHomeworkForm.getHighestScore());
				sectionHomework.setMessageThreadId(0L);
				studentHomeworkList.add(sectionHomework);
				
				// Obtain all the students of that section
				List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
				
				for (StudentSectionDto studentSection : studentSectionList) {
					
					StudentHomeworkDto studentHomework = new StudentHomeworkDto();
					
					// Check if this homework has already been assigned to the specific student, if YES, update the entry and change assignment type to 'S'
					List<StudentHomeworkDto> shStu = studentHomeworkService.findByHomeworkIdAndStudentIdAndSchoolYearId(
							assignHomeworkForm.getHomeworkId(), studentSection.getStudentId(), schoolYearId);
					if (shStu != null && shStu.size() > 0) {
						studentHomework.setStudentHomeworkId(shStu.get(0).getStudentHomeworkId());
					} 
					
					// Populate the student homework data
					studentHomework.setStudentId(studentSection.getStudentId());
					studentHomework.setHomeworkId(assignHomeworkForm.getHomeworkId());
					studentHomework.setSchoolYearId(schoolYearId);
					studentHomework.setSectionId(section.getSectionId());
					studentHomework.setStatus("Not Submitted");
					studentHomework.setAssignmentType("S");
					studentHomework.setSubmissionDate(assignHomeworkForm.getSubmissionDate());
					studentHomework.setScore(0);
					studentHomework.setPassingScore(assignHomeworkForm.getPassingScore());
					studentHomework.setHighestScore(assignHomeworkForm.getHighestScore());
					studentHomework.setScoreStatus("Not Submitted");
					studentHomework.setMessageThreadId(0L);
					studentHomeworkList.add(studentHomework);
				}
			}
		}
		
		// For individual student assignment
		for (StudentDto student : assignHomeworkForm.getStudentList()) {
			
			// Get all selected students from the list of checkboxes in the UI
			if (student.isChecked()) {
				
				StudentHomeworkDto studentHomework = new StudentHomeworkDto();
				
				// Check if this homework has already been assigned to the student, if YES, skip 
				List<StudentHomeworkDto> shStu = studentHomeworkService.findByHomeworkIdAndStudentIdAndSchoolYearId(
						assignHomeworkForm.getHomeworkId(), student.getStudentId(), schoolYearId);
				if (shStu != null && shStu.size() > 0) {
					continue;
				}
				
				StudentSectionDto studentSection = studentSectionService.findByStudentIdAndSchoolYearId(student.getStudentId(), schoolYearId);
				
				// Populate the student homework data
				studentHomework.setStudentId(student.getStudentId());
				studentHomework.setHomeworkId(assignHomeworkForm.getHomeworkId());
				studentHomework.setSchoolYearId(schoolYearId);
				studentHomework.setSectionId(studentSection.getSectionId());
				studentHomework.setStatus("Not Submitted");
				studentHomework.setAssignmentType("I");
				studentHomework.setSubmissionDate(assignHomeworkForm.getSubmissionDate());
				studentHomework.setScore(0);
				studentHomework.setPassingScore(assignHomeworkForm.getPassingScore());
				studentHomework.setHighestScore(assignHomeworkForm.getHighestScore());
				studentHomework.setScoreStatus("Not Submitted");
				studentHomework.setMessageThreadId(0L);
				studentHomeworkList.add(studentHomework);
			}
		}
		
		/* TODO:
		 * 1. Fetch all section ids
		 * 2. Fetch all studentIds per section
		 * 3. Loop through each section then inside, loop through each student
		 * 4. Check if the homework has already been assigned to the student, no need to assign
		 */
		
		try {
			studentHomeworkService.saveAll(studentHomeworkList);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/homework/";
	}
	
	@GetMapping("/findbystudentid/{studentId}")
	public @ResponseBody ResponseEntity<List<StudentHomeworkDto>> findByStudentId(@PathVariable long studentId) {
		return ResponseEntity.ok(studentHomeworkService.findByStudentId(studentId));
	}
	
	@GetMapping("/selectbystudentid/{studentId}")
	public @ResponseBody ResponseEntity<List<Object[]>> selectByStudentId(@PathVariable long studentId) {
		return ResponseEntity.ok(studentHomeworkService.selectHomeworksByStudentId(studentId));
	}
}
