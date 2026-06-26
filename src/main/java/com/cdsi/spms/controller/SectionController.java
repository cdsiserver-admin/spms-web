package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.dto.TeacherSubjectDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.SectionService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.service.StudentService;
import com.cdsi.spms.service.SubjectService;
import com.cdsi.spms.service.TeacherService;
import com.cdsi.spms.service.TeacherSubjectService;
import com.cdsi.spms.util.ResponseConstants;

import javassist.NotFoundException;

@Controller
public class SectionController {

	private SectionService sectionService;
    private TeacherService teacherService;
    private SubjectService subjectService;
    private TeacherSubjectService teacherSubjectService;
    private StudentService studentService;
    private StudentSectionService studentSectionService;
    
	@Autowired
	public void setSectionService(SectionService sectionService,
	        TeacherService teacherService,
	        SubjectService subjectService,
	        TeacherSubjectService teacherSubjectService,
	        StudentService studentService,
	        StudentSectionService studentSectionService) {
		this.sectionService = sectionService;
		this.teacherService = teacherService;
		this.subjectService = subjectService;
		this.teacherSubjectService = teacherSubjectService;
		this.studentService = studentService;
		this.studentSectionService = studentSectionService;
	}
	
    /* Request Mapping for /admin */
    
    @GetMapping("/admin/section_assign_student/{sectionId}")
    public String assignStudent(@PathVariable long sectionId, Model model, HttpSession session) {
        Actor actor = (Actor) session.getAttribute("actorObj");
        long schoolId = actor.getSchoolId();
        long schoolYearId = actor.getActiveSchoolYearId();
        SectionDto sectionDto = this.sectionService.findBySectionId(sectionId);
        List<StudentDto> students = this.studentService.findBySchoolIdAndNotIn(schoolId);
        
        try {
            TeacherDto adviser = this.teacherService.findByTeacherId(sectionDto.getTeacherId());
            List<StudentSectionDto> studentSections = this.studentSectionService.findAllBySchoolYearIdAndSectionId(schoolYearId, sectionId);
            for (StudentSectionDto dto : studentSections) {
                dto.setStudent(this.studentService.findByStudentId(dto.getStudentId()));
                dto.setSection(this.sectionService.findBySectionId(dto.getSectionId()));
            }
            model.addAttribute("adviser", adviser);
            model.addAttribute("studentSections", studentSections);
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
        model.addAttribute("sectionDto", sectionDto);
        model.addAttribute("schoolStudents", students);
        return "admin_section_assign_student";
    }
    
    @PostMapping("/admin/section_assign_student/{sectionId}/{studentId}")
    public String assignStudentToSection(@PathVariable long sectionId, 
            @PathVariable long studentId,
            Model model, HttpSession session) {
        Actor actor = (Actor) session.getAttribute("actorObj");
        long schoolYearId = actor.getActiveSchoolYearId();
        StudentSectionDto dto = new StudentSectionDto();
        dto.setSchoolYearId(schoolYearId);
        dto.setSectionId(sectionId);
        dto.setStudentId(studentId);
        this.studentSectionService.save(dto);
        return "redirect:/admin/section_assign_student/"+sectionId;
    }
    
    @GetMapping("/admin/section_delete_student/{sectionId}/{studentSectionId}")
    public String deleteStudentFromSection(@PathVariable long studentSectionId
    		, @PathVariable long sectionId) {
    	studentSectionService.delete(studentSectionId);
    	return "redirect:/admin/section_assign_student/"+sectionId;
    }
    
    @GetMapping("/admin/section_assign_subject/{sectionId}")
    public String assignSubjectList(@PathVariable long sectionId, Model model, HttpSession session) {
        Actor actor = (Actor) session.getAttribute("actorObj");
        long schoolId = actor.getSchoolId();
        
        SectionDto sectionDto = this.sectionService.findBySectionId(sectionId);
        model.addAttribute("sectionDto", sectionDto);
        try {
            List<TeacherSubjectDto> teacherSubjects = this.teacherSubjectService.findBySectionId(sectionId);
            List<TeacherDto> schoolTeachers = this.teacherService.findAllBySchoolId(schoolId);
            List<SubjectDto> schoolSubjects = this.subjectService.findAllBySchoolIdAndSubjectIdNotInTeacherSubject(schoolId, sectionId);

            model.addAttribute("teacherSubjects", teacherSubjects);
            model.addAttribute("schoolTeachers", schoolTeachers);
            model.addAttribute("schoolSubjects", schoolSubjects);
        } catch (NotFoundException e) {
        	model.addAttribute("teacherSubjects", new ArrayList<TeacherSubjectDto>());
            model.addAttribute("schoolTeachers", new ArrayList<TeacherDto>());
            model.addAttribute("schoolSubjects", new ArrayList<SubjectDto>());
            e.printStackTrace();
        }
        
        return "admin_section_assign_subject";
    }
    
    @GetMapping("/admin/section_assign_subject/{sectionId}/add")
    public String assignSubjectForm(@PathVariable long sectionId, Model model, HttpSession session) {
        Actor actor = (Actor) session.getAttribute("actorObj");
        long schoolId = actor.getSchoolId();
        
        SectionDto sectionDto = this.sectionService.findBySectionId(sectionId);
        model.addAttribute("sectionDto", sectionDto);
        model.addAttribute("teacherSubjectDto", new TeacherSubjectDto());
        try {
        	List<TeacherSubjectDto> teacherSubjects = this.teacherSubjectService.findBySectionId(sectionId);
        	List<TeacherDto> schoolTeachers = this.teacherService.findAllBySchoolId(schoolId);
        	List<SubjectDto> schoolSubjects = this.subjectService.findAllBySchoolIdAndSubjectIdNotInTeacherSubject(schoolId, sectionId);
        	
        	model.addAttribute("teacherSubjects", teacherSubjects);
        	model.addAttribute("schoolTeachers", schoolTeachers);
        	model.addAttribute("schoolSubjects", schoolSubjects);
        } catch (NotFoundException e) {
        	model.addAttribute("teacherSubjects", new ArrayList<TeacherSubjectDto>());
        	model.addAttribute("schoolTeachers", new ArrayList<TeacherDto>());
        	model.addAttribute("schoolSubjects", new ArrayList<SubjectDto>());
        	e.printStackTrace();
        }
        
        return "admin_section_assign_subject_add";
    }
    
    @GetMapping("/admin/section_assign_subject/{sectionId}/{teacherSubjectId}/edit")
    public String assignSubjectForm(@PathVariable long sectionId, 
    		@PathVariable long teacherSubjectId,
    		Model model, HttpSession session) {
    	Actor actor = (Actor) session.getAttribute("actorObj");
    	long schoolId = actor.getSchoolId();
    	
    	SectionDto sectionDto = this.sectionService.findBySectionId(sectionId);
        TeacherSubjectDto teacherSubjectDto = this.teacherSubjectService.findBySectionIdAndTeacherSubjectId(sectionId, teacherSubjectId);
        model.addAttribute("sectionDto", sectionDto);
        model.addAttribute("teacherSubjectDto", teacherSubjectDto);
        try {
        	SubjectDto subjectDto = this.subjectService.findBySubjectId(teacherSubjectDto.getSubjectId());
        	teacherSubjectDto.setSubjectDto(subjectDto);
        	
            List<TeacherSubjectDto> teacherSubjects = this.teacherSubjectService.findBySectionId(sectionId);
            List<TeacherDto> schoolTeachers = this.teacherService.findAllBySchoolId(schoolId);
            List<SubjectDto> schoolSubjects = this.subjectService.findAllBySchoolIdAndSubjectIdNotInTeacherSubject(schoolId, sectionId);
            schoolSubjects.add(subjectDto);
            
            model.addAttribute("teacherSubjects", teacherSubjects);
			model.addAttribute("schoolTeachers", schoolTeachers);
            model.addAttribute("schoolSubjects", schoolSubjects);
        } catch (NotFoundException e) {
        	model.addAttribute("teacherSubjects", new ArrayList<TeacherSubjectDto>());
            model.addAttribute("schoolTeachers", new ArrayList<TeacherDto>());
            model.addAttribute("schoolSubjects", new ArrayList<SubjectDto>());
            e.printStackTrace();
        }
        
        return "admin_section_assign_subject_add";
    }
    
    @PostMapping("/admin/section_assign_subject/{sectionId}")
    public String assignSubjectToSection(@PathVariable long sectionId, 
            @ModelAttribute TeacherSubjectDto teacherSubjectDto, 
            Errors errors, Model model) {
        if (errors.hasErrors()) {
            SectionDto sectionDto = this.sectionService.findBySectionId(sectionId);
            model.addAttribute("sectionDto", sectionDto);
            return "admin_section_assign_subject_add";
        } else {
            this.teacherSubjectService.save(teacherSubjectDto);
        }
        return "redirect:/admin/section_assign_subject/" + sectionId;
    }

    /* End Request Mapping for /admin */
    
	
	@PostMapping("/save")
	public @ResponseBody ResponseEntity<UXMessage> saveSection(@RequestBody SectionDto section) {
		UXMessage msg = new UXMessage();
		try {
			sectionService.save(section);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return ResponseEntity.ok(msg);
	}
	
	@GetMapping("/findbyschoolid/{schooldId}")
	public @ResponseBody ResponseEntity<List<SectionDto>> findAllBySchoolId(long schoolId) {
		return ResponseEntity.ok(sectionService.findAllBySchoolId(schoolId));
	}
}
