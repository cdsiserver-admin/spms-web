package com.cdsi.spms.controller;

import java.util.List;

import com.cdsi.spms.dto.*;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.ParameterException;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.util.ResponseConstants;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class ParentStudentController {

	private final ParentService parentService;
	private final StudentService studentService;
	private final ParentStudentService parentStudentService;
	private final StudentSectionService studentSectionService;
	private final SectionService sectionService;

	public ParentStudentController (
			final ParentService parentService,
			final StudentService studentService,
			final ParentStudentService parentStudentService,
			final StudentSectionService studentSectionService,
			final SectionService sectionService
	) {
		this.parentService = parentService;
		this.studentService = studentService;
		this.parentStudentService = parentStudentService;
		this.studentSectionService = studentSectionService;
		this.sectionService = sectionService;
	}

	@GetMapping("/parents/{parentId}/children/findAll")
	public @ResponseBody ResponseEntity<List<ParentStudentDto>> findAllChildren(@PathVariable long parentId) {

		try {
			return ResponseEntity.ok(parentStudentService.findByParentId(parentId));

		} catch (Exception e) {
			return new ResponseEntity<List<ParentStudentDto>>(HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	@Deprecated
	@PostMapping("/admin/parent/{parentId}/assign-student")
	public @ResponseBody ResponseEntity<UXMessage> assignStudentToParent(@PathVariable long parentId,
			@RequestParam long studentId) {
		UXMessage msg = new UXMessage();
		try {
			ParentDto parent = parentService.findByParentId(parentId);
			StudentDto student = studentService.findByStudentId(studentId);

			if (parent == null) {
				throw new ParameterException(ResponseConstants.ERROR_PARENT_DOES_NOT_EXIST,
						ResponseConstants.ERROR_PARENT_ID_DOES_NOT_EXIST_CODE);

			} else if (student == null) {
				throw new ParameterException(ResponseConstants.ERROR_STUDENT_DOES_NOT_EXIST,
						ResponseConstants.ERROR_STUDENT_DOES_NOT_EXIST_CODE);
			} else {

				List<ParentStudentDto> retrievedParentStudentList = parentStudentService.findByParentId(parentId);
				boolean isStudentAlreadyAssign = false;

				for (ParentStudentDto ps : retrievedParentStudentList) {
					if (ps.getStudentId() == studentId) {
						isStudentAlreadyAssign = true;
						break;
					}
				}

				if (isStudentAlreadyAssign) {
					throw new ParameterException(ResponseConstants.ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT,
							ResponseConstants.ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT_CODE);

				} else {
					ParentStudentDto parentStudentDto = new ParentStudentDto();
					parentStudentDto.setParentId(parentId);
					parentStudentDto.setStudentId(studentId);
					parentStudentDto.setSchoolId(student.getSchoolId());

					parentStudentService.save(parentStudentDto);

					msg.setCode(ResponseConstants.SUCCESS_CODE);
					msg.setMessage(ResponseConstants.SUCCESS_ASSIGN_STUDENT);
				}

			}

		} catch (ParameterException pe) {
			msg.setCode(pe.getErrorCode());
			msg.setMessage(pe.getMessage());

		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC_CODE);
			msg.setMessage(ResponseConstants.ERROR_GENERIC);
		}

		return new ResponseEntity<UXMessage>(msg, HttpStatus.OK);
	}


	/* ================================== Moved from AdminController to here * ====================================== */

	@GetMapping("/admin/assign_children/{parentId}")
	public String assignChildren(@PathVariable long parentId, Model model, HttpSession session) {

		Actor actor = (Actor) session.getAttribute("actorObj");

		String parentName = "";

		List<ParentStudentDto> parentStudentList = null;
		ParentDto parentDto = new ParentDto();
		try {
			parentDto = parentService.findByParentId(parentId);
			FullNameDto parentNameDto = parentService.getFullNameByParentId(parentId);
			parentName = parentNameDto.getFirstName() + " " + parentNameDto.getLastName();

			parentStudentList = parentStudentService.findByParentId(parentId);

			for(ParentStudentDto parentStudent : parentStudentList) {
				FullNameDto studentNameDto = studentService.getFullNameByStudentId(parentStudent.getStudentId());
				parentStudent.setStudentFirstName( studentNameDto.getFirstName() );
				parentStudent.setStudentLastName( studentNameDto.getLastName() );

				List<StudentSectionDto> studentSectionList = studentSectionService.findByStudentId(parentStudent.getStudentId());

				for(StudentSectionDto studentSection : studentSectionList) {

					if( studentSection.getSchoolYearId() == actor.getActiveSchoolYearId() ) {
						SectionDto section = sectionService.findBySectionId(studentSection.getSectionId());
						parentStudent.setStudentSection( section.getSectionName() );
//						parentStudent.setStudentGradeLevel(Integer.parseInt(Character.toString(section.getSectionName().charAt(0))));

					}
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		model.addAttribute("parentDto", parentDto);
		model.addAttribute("parentName", parentName);
		model.addAttribute("parentStudentList", parentStudentList);
		return "admin_parent_assign_student";
	}


	@PostMapping( path = "/admin/assign_children/{parentId}")
	public String assignStudentToParent( HttpSession httpSession, Model model,
										 @PathVariable long parentId, @RequestParam long studentId, RedirectAttributes redirect){
		UXMessage msg = new UXMessage();
		try {
			ParentDto parent = parentService.findByParentId(parentId);
			StudentDto student = studentService.findByStudentId(studentId);

			if (parent == null) {
				throw new ParameterException(ResponseConstants.ERROR_PARENT_DOES_NOT_EXIST,
						ResponseConstants.ERROR_PARENT_ID_DOES_NOT_EXIST_CODE);

			} else if (student == null) {
				throw new ParameterException(ResponseConstants.ERROR_STUDENT_DOES_NOT_EXIST,
						ResponseConstants.ERROR_STUDENT_DOES_NOT_EXIST_CODE);
			} else {

				List<ParentStudentDto> retrievedParentStudentList = parentStudentService.findByParentId(parentId);
				boolean isStudentAlreadyAssign = false;

				for (ParentStudentDto ps : retrievedParentStudentList) {
					if (ps.getStudentId() == studentId) {
						isStudentAlreadyAssign = true;
						break;
					}
				}

				if (isStudentAlreadyAssign) {
					throw new ParameterException(ResponseConstants.ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT,
							ResponseConstants.ERROR_STUDENT_ALREADY_ASSIGNED_TO_PARENT_CODE);

				} else {
					ParentStudentDto parentStudentDto = new ParentStudentDto();
					parentStudentDto.setParentId(parentId);
					parentStudentDto.setStudentId(studentId);
					parentStudentDto.setSchoolId(student.getSchoolId());

					parentStudentService.save(parentStudentDto);

					msg.setCode(ResponseConstants.SUCCESS_CODE);
					msg.setMessage(ResponseConstants.SUCCESS_ASSIGN_STUDENT);
				}

			}

		} catch (ParameterException pe) {
			msg.setCode(pe.getErrorCode());
			msg.setMessage(pe.getMessage());

		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC_CODE);
			msg.setMessage(ResponseConstants.ERROR_GENERIC);
		}

		redirect.addFlashAttribute("uxmessage", msg);

		return "redirect:/admin/assign_children/"+parentId;
	}

	@GetMapping( path = "/admin/assign_children/{parentId}/notassign/studentlist" )
	public @ResponseBody ResponseEntity<List<SimplifyStudentDto>> getStudents( HttpSession session, @PathVariable long parentId ){
		Actor actor = (Actor) session.getAttribute("actorObj");

		List<SimplifyStudentDto> studentList = studentService.getStudentListBySchoolId(actor.getSchoolId());

		// Remove the student id that is already assign to parent
		List<Long> studentIdList = parentStudentService.getChildrenStudentIdByParentId(parentId);
		for(long studentId : studentIdList) {
			studentList.removeIf( student -> student.getStudentId() == studentId );
		}

		return ResponseEntity.ok( studentList );
	}

}
