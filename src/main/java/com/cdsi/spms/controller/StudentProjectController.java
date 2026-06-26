package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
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
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.AssignProjectForm;
import com.cdsi.spms.model.StudentProjectForm;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.StudentProjectService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.util.ResponseConstants;

@Controller
@RequestMapping(value = "/studentprojects")
public class StudentProjectController {

	@Autowired
	private StudentProjectService studentProjectService;
	
	@Autowired
	private StudentSectionService studentSectionService;
	
	@PostMapping("/save")
	public String save(RedirectAttributes redirect, @Valid StudentProjectDto studentProjectDto, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		try {
			int score = studentProjectDto.getScore() != null ? studentProjectDto.getScore() : 0;
			int passingScore = studentProjectDto.getPassingScore() != null ? studentProjectDto.getPassingScore() : 0;
			
			if(score == 0) {
				studentProjectDto.setScoreStatus("Not Submitted");
			} else if(score >= passingScore) {
				studentProjectDto.setScoreStatus("Passed");
			} else {
				studentProjectDto.setScoreStatus("Failed");
			}
			
			studentProjectService.save(studentProjectDto);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		redirect.addFlashAttribute("uxmessage",	new UXMessage("SUCCESS", ""));
		
//		return "redirect:/teachers/project/assignment";
		return "redirect:/teachers/projectindividualdetails/"+studentProjectDto.getStudentProjectId();
	}
	
	@PostMapping("/saveAll")
	public String saveAll(@Valid @ModelAttribute("studentProjectform") StudentProjectForm studentProjectForm, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		UXMessage msg = new UXMessage();
		
		for (StudentProjectDto sh : studentProjectForm.getStudentProjectList()) {
			sh.setSubmissionDate(studentProjectForm.getSubmissionDate());
		}
		System.out.println("studentProjectForm.getStudentProjectId(): " + studentProjectForm.getStudentProjectId());
		StudentProjectDto studentSectionProject = studentProjectService.findByStudentProjectId(studentProjectForm.getStudentProjectId());
		studentSectionProject.setSubmissionDate(studentProjectForm.getSubmissionDate());
		
		try {
			studentProjectService.save(studentSectionProject);
			studentProjectService.saveAll(studentProjectForm.getStudentProjectList());
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/project/assignment";
	}
	
	@PostMapping("/assign")
	public String assign(@Valid @ModelAttribute("assignProjectform") AssignProjectForm assignProjectForm, HttpSession session) {

		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolYearId = actor.getActiveSchoolYearId();
		
		UXMessage msg = new UXMessage();
		
		// This will be the object list that will be passed to saveAll()
		List<StudentProjectDto> studentProjectList = new ArrayList<StudentProjectDto>();
		
		// For Section assignment
		for (SectionDto section : assignProjectForm.getSectionList()) {
			// Get all selected sections from the list of checkboxes in the UI
			if (section.isChecked()) {
				// Check if this project has already been assigned to the section, if YES, skip 
				List<StudentProjectDto> shSec = studentProjectService.findByProjectIdAndSectionIdAndSchoolYearId(
						assignProjectForm.getProjectId(), section.getSectionId(), schoolYearId);
				if (shSec != null && shSec.size() > 0) {
					continue;
				}
				
				// Create the section dummy object
				StudentProjectDto sectionProject = new StudentProjectDto();
				sectionProject.setStudentId(0L);
				sectionProject.setProjectId(assignProjectForm.getProjectId());
				sectionProject.setSchoolYearId(schoolYearId);
				sectionProject.setSectionId(section.getSectionId());
				sectionProject.setStatus("Not Submitted");
				sectionProject.setAssignmentType("S");
				sectionProject.setSubmissionDate(assignProjectForm.getSubmissionDate());
				sectionProject.setScore(0);
				sectionProject.setPassingScore(assignProjectForm.getPassingScore());
				sectionProject.setHighestScore(assignProjectForm.getHighestScore());
				sectionProject.setMessageThreadId(0L);
				studentProjectList.add(sectionProject);
				
				// Obtain all the students of that section
				List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
				
				for (StudentSectionDto studentSection : studentSectionList) {
					StudentProjectDto studentProject = new StudentProjectDto();
					
					// Check if this project has already been assigned to the specific student, if YES, update the entry and change assignment type to 'S'
					List<StudentProjectDto> shStu = studentProjectService.findByProjectIdAndStudentIdAndSchoolYearId(
							assignProjectForm.getProjectId(), studentSection.getStudentId(), schoolYearId);
					if (shStu != null && shStu.size() > 0) {
						studentProject.setStudentProjectId(shStu.get(0).getStudentProjectId());
					} 
					
					// Populate the student project data
					studentProject.setStudentId(studentSection.getStudentId());
					studentProject.setProjectId(assignProjectForm.getProjectId());
					studentProject.setSchoolYearId(schoolYearId);
					studentProject.setSectionId(section.getSectionId());
					studentProject.setStatus("Not Submitted");
					studentProject.setAssignmentType("S");
					studentProject.setSubmissionDate(assignProjectForm.getSubmissionDate());
					studentProject.setScore(0);
					studentProject.setPassingScore(assignProjectForm.getPassingScore());
					studentProject.setHighestScore(assignProjectForm.getHighestScore());
					studentProject.setScoreStatus("Not Submitted");
					studentProject.setMessageThreadId(0L);
					studentProjectList.add(studentProject);
				}
			}
		}
		
		// For individual student assignment
		for (StudentDto student : assignProjectForm.getStudentList()) {
			System.out.println("Here3");
			// Get all selected students from the list of checkboxes in the UI
			if (student.isChecked()) {
				System.out.println("Here3");
				StudentProjectDto studentProject = new StudentProjectDto();
				
				// Check if this project has already been assigned to the student, if YES, skip 
				List<StudentProjectDto> shStu = studentProjectService.findByProjectIdAndStudentIdAndSchoolYearId(
						assignProjectForm.getProjectId(), student.getStudentId(), schoolYearId);
				if (shStu != null && shStu.size() > 0) {
					continue;
				}
				
				StudentSectionDto studentSection = studentSectionService.findByStudentIdAndSchoolYearId(student.getStudentId(), schoolYearId);
				
				// Populate the student project data
				studentProject.setStudentId(student.getStudentId());
				studentProject.setProjectId(assignProjectForm.getProjectId());
				studentProject.setSchoolYearId(schoolYearId);
				studentProject.setSectionId(studentSection.getSectionId());
				studentProject.setStatus("Not Submitted");
				studentProject.setAssignmentType("I");
				studentProject.setSubmissionDate(assignProjectForm.getSubmissionDate());
				studentProject.setScore(0);
				studentProject.setPassingScore(assignProjectForm.getPassingScore());
				studentProject.setHighestScore(assignProjectForm.getHighestScore());
				studentProject.setScoreStatus("Not Submitted");
				studentProject.setMessageThreadId(0L);
				studentProjectList.add(studentProject);
			}
		}
		
		/* TODO:
		 * 1. Fetch all section ids
		 * 2. Fetch all studentIds per section
		 * 3. Loop through each section then inside, loop through each student
		 * 4. Check if the project has already been assigned to the student, no need to assign
		 */
		
		try {
			studentProjectService.saveAll(studentProjectList);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/project/";
	}
	
	@GetMapping("/findbystudentid/{studentId}")
	public @ResponseBody ResponseEntity<List<StudentProjectDto>> findByStudentId(@PathVariable long studentId) {
		return ResponseEntity.ok(studentProjectService.findByStudentId(studentId));
	}
	
	@GetMapping("/selectbystudentid/{studentId}")
	public @ResponseBody ResponseEntity<List<Object[]>> selectByStudentId(@PathVariable long studentId) {
		return ResponseEntity.ok(studentProjectService.selectProjectsByStudentId(studentId));
	}
}
