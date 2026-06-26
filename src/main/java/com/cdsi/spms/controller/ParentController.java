package com.cdsi.spms.controller;

import static java.util.stream.Collectors.toList;

import java.nio.file.Path;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdsi.spms.ParameterException;
import com.cdsi.spms.dao.ExamAttachmentRepository;
import com.cdsi.spms.dao.HomeworkAttachmentRepository;
import com.cdsi.spms.dao.ProjectAttachmentRepository;
import com.cdsi.spms.dao.TeacherFileRepository;
import com.cdsi.spms.dto.AdminUserDto;
import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.ExamFileUploadDto;
import com.cdsi.spms.dto.FlexDatalistResult;
import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.HomeworkFileUploadDto;
import com.cdsi.spms.dto.InitialPreviewConfig;
import com.cdsi.spms.dto.NeedsAttentionDto;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.dto.ParentProfileDto;
import com.cdsi.spms.dto.ParentStudentDto;
import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.dto.ProjectFileUploadDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.dto.SchoolYearDto;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentAnswerDto;
import com.cdsi.spms.dto.StudentDashboardDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.dto.TeacherSubjectDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.ExamAttachment;
import com.cdsi.spms.model.HomeworkAttachment;
import com.cdsi.spms.model.ImageFile;
import com.cdsi.spms.model.Parent;
import com.cdsi.spms.model.ProjectAttachment;
import com.cdsi.spms.model.TeacherFile;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.AdminUserService;
import com.cdsi.spms.service.ChoiceService;
import com.cdsi.spms.service.ExamService;
import com.cdsi.spms.service.HomeworkService;
import com.cdsi.spms.service.ParentService;
import com.cdsi.spms.service.ParentStudentService;
import com.cdsi.spms.service.ProjectService;
import com.cdsi.spms.service.QuestionnaireService;
import com.cdsi.spms.service.SchoolYearService;
import com.cdsi.spms.service.SectionService;
import com.cdsi.spms.service.StorageService;
import com.cdsi.spms.service.StudentAnswerService;
import com.cdsi.spms.service.StudentExamService;
import com.cdsi.spms.service.StudentHomeworkService;
import com.cdsi.spms.service.StudentProjectService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.service.StudentService;
import com.cdsi.spms.service.SubjectService;
import com.cdsi.spms.service.TeacherService;
import com.cdsi.spms.service.TeacherSubjectService;
import com.cdsi.spms.util.ResponseConstants;
import com.cdsi.spms.util.SchoolUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping(value = "/parents")
public class ParentController {

	private final Path rootLocation;
	private final StorageService storageService;
	@Autowired private ObjectMapper mapper;
	
	@Autowired private ParentService parentService;
	@Autowired private StudentService studentService;
	@Autowired private ParentStudentService parentStudentService;

	@Autowired private StudentSectionService studentSectionService;
	@Autowired private AdminUserService adminUserService;
	@Autowired private SchoolYearService schoolYearService;
	@Autowired private SectionService sectionService;

	@Autowired private StudentExamService studentExamService;
	@Autowired private StudentHomeworkService studentHomeworkService;
	@Autowired private StudentProjectService studentProjectService;
	
	@Autowired private QuestionnaireService questionnaireService;
	@Autowired private StudentAnswerService studentAnswerService;
	@Autowired private ChoiceService choiceService;

	@Autowired private ExamService examService;
	@Autowired private HomeworkService homeworkService;
	@Autowired private ProjectService projectService;
	@Autowired private SubjectService subjectService;
	@Autowired private TeacherSubjectService teacherSubjectService;
	@Autowired private TeacherService teacherService;
	
	@Autowired HomeworkAttachmentRepository homeworkAttachmentRepository;
	@Autowired ProjectAttachmentRepository projectAttachmentRepository;
	@Autowired ExamAttachmentRepository examAttachmentRepository;
	@Autowired TeacherFileRepository teacherFileRepository;
	
	public ParentController(StorageService storageService) {
		this.storageService = storageService;
		this.rootLocation = this.storageService.getRootLocation();
	}
		
		
	@GetMapping("/dashboard")
	public String parentDashboard(Model model, HttpSession session, Authentication auth,
            RedirectAttributes redirect) {
	    Object obj = session.getAttribute("actorObj");
        if (null == obj) {
            Parent parent = (Parent) auth.getPrincipal();
            Actor actor = new Actor();
            actor.setActorId(parent.getParentId());
            actor.setSchoolId(parent.getSchoolId());
            actor.setActorName(String.join(" ", parent.getFirstName(), parent.getLastName()));
            actor.setActorRole("Parent");
            SchoolYearDto sy = this.schoolYearService.findByStatusAndSchoolId("ACTIVE", parent.getSchoolId());
            if (sy != null) {
                actor.setActiveSchoolYearId(sy.getSchoolYearId());
                session.setAttribute("actorObj", actor);
            } else {
                session.setAttribute("actorObj", actor);
                redirect.addFlashAttribute("uxmessage",
                        new UXMessage("ERROR", "No active school year found. Please create one."));
                return "parent_dashboard";
            }
        }
        
        Actor actor = (Actor) session.getAttribute("actorObj");
		
		try {
			List<ParentStudentDto> parentStudentList = parentStudentService.findByParentId(actor.getActorId());
			
			for(ParentStudentDto parentStudent : nullSafe(parentStudentList)) {
				FullNameDto name = studentService.getFullNameByStudentId(parentStudent.getStudentId());
				parentStudent.setStudentFirstName( name.getFirstName() );
				parentStudent.setStudentLastName( name.getLastName() );
				
				List<StudentSectionDto> studentSectionList = studentSectionService.findByStudentId(parentStudent.getStudentId());
				
				for(StudentSectionDto studentSection : nullSafe(studentSectionList) ) {
					
					if( studentSection.getSchoolYearId() == actor.getActiveSchoolYearId() ) {
						SectionDto section = sectionService.findBySectionId(studentSection.getSectionId());
						parentStudent.setStudentSection( section.getSectionName() );
//						parentStudent.setStudentGradeLevel(Integer.parseInt(Character.toString(section.getSectionName().charAt(0))));
						
					}
				}
				
				
			}
			
			session.setAttribute("parentStudentList", parentStudentList);
			
		} catch(Exception e) {
			model.addAttribute("error", "An Error Occured");
			e.printStackTrace();
		}
		
		return "parent_dashboard";
	}
	
	@GetMapping("/datalist")
	public ResponseEntity<FlexDatalistResult> flexDatalistForParent(HttpSession session) {
	    Actor parentActor = (Actor) session.getAttribute("actorObj");
        //long actorId = parentActor.getActorId();
        long schoolId = parentActor.getSchoolId();
        //long schoolYearId = parentActor.getActiveSchoolYearId();
        List<Actor> actorsResult = new ArrayList<>();
        List<AdminUserDto> admins = adminUserService.findAllBySchoolId(schoolId);
        List<Actor> adminActors = admins.stream()
                .map(p -> new Actor(p.getAdminUserId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Admin", 
                        parentActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(adminActors);
        List<TeacherDto> teachers = teacherService.findAllBySchoolId(schoolId);
        List<Actor> teacherActors = teachers.stream()
                .map(p -> new Actor(p.getTeacherId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Teacher", 
                        parentActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(teacherActors);
        List<StudentDto> students = studentService.findAllBySchoolId(schoolId);
        List<Actor> studentActors = students.stream()
                .map(p -> new Actor(p.getStudentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Student", 
                        parentActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(studentActors);
        List<ParentDto> parents = parentService.findAllBySchoolId(schoolId);
        List<Actor> parentActors = parents.stream()
                .map(p -> new Actor(p.getParentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Parent", 
                        parentActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(parentActors);
        return ResponseEntity.ok().body(new FlexDatalistResult(actorsResult));
	}
	
	@GetMapping("/profile")
	public String parentProfile(HttpSession session, Model model) {
        try {
            Actor studentActor = (Actor) session.getAttribute("actorObj");
            long parentId = studentActor.getActorId();
            ParentProfileDto parentProfileDto = toParentProfileDto(parentService.findByParentId(parentId));
            model.addAttribute("parentProfileDto", parentProfileDto);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
	    return "parent_profile";
	}
	
	@PostMapping(value = {"/profile"})
    public String saveParentProfile(@Valid ParentProfileDto parentProfileDto, Errors errors, HttpSession session) {
        Actor parentActor = (Actor) session.getAttribute("actorObj");
        long studentId = parentActor.getActorId();
        if (errors.hasErrors()) {
            log.debug(String.format("Validation errors: %s", errors));
            return "parent_profile";
        }
        
        try {
            ParentDto fetchParentDto = parentService.findByParentId(studentId);
            fetchParentDto.setAddress(parentProfileDto.getAddress());
            fetchParentDto.setMobile(parentProfileDto.getMobile());
            fetchParentDto.setLandline(parentProfileDto.getLandline());
            fetchParentDto.setEmail(parentProfileDto.getEmail());
            
            // TODO Are these two really editable?
            fetchParentDto.setBirthDate(parentProfileDto.getBirthDate());
            fetchParentDto.setGender(parentProfileDto.getGender());
            
            parentService.save(fetchParentDto);
            
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return "redirect:/parents/profile";
    }
    
	private ParentProfileDto toParentProfileDto(ParentDto parentDto) {
		return new ParentProfileDto(
				parentDto.getParentId(),
				parentDto.getSchoolId(),
				parentDto.getFirstName(),
				parentDto.getLastName(),
				parentDto.getUsername(),
				parentDto.getAddress(),
				parentDto.getMobile(),
				parentDto.getLandline(),
				parentDto.getEmail(),
				parentDto.getGender(),
				parentDto.getBirthDate()
				);
	}


	@GetMapping(path = "/dashboard/children/ehpsummary" , produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<List<StudentEHPSummaryDto>> childrenEHPSummary(HttpSession session){
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		List<Long> studentIdList = null;
		
		List<StudentEHPSummaryDto> studentsSummaryList = null;
		
		try {
			
			studentsSummaryList = new ArrayList<>();
			
			// retrieve children student id by parent id
			studentIdList = parentStudentService.getChildrenStudentIdByParentId(actor.getActorId());
			
			
			if( (studentIdList != null && studentIdList.size() > 0) ) {
				// retrieve parent's children's exam summary
				studentsSummaryList.addAll( studentExamService.getStudentExamSummary( actor.getActiveSchoolYearId() , studentIdList ) );
				
				// retrieve parent's children's project summary
				studentsSummaryList.addAll( studentProjectService.getStudentProjectSummary( actor.getActiveSchoolYearId() , studentIdList ) );
				
				// retrieve parent's children's homework summary
				studentsSummaryList.addAll( studentHomeworkService.getStudentHomeworkSummary( actor.getActiveSchoolYearId() , studentIdList ) );
			}
			
			
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		if(studentsSummaryList != null && studentsSummaryList.size() > 0) {
			Collections.sort(studentsSummaryList);
		}
		
		return ResponseEntity.ok(studentsSummaryList);
	}
    
    @GetMapping("/subject_dashboard/{studentId}/{subjectId}")
	public String subjectDashboard(Model model, @PathVariable long studentId, @PathVariable long subjectId, HttpSession session) throws NotFoundException {
		
    	Actor actor = (Actor) session.getAttribute("actorObj");
        
        long schoolYearId = actor.getActiveSchoolYearId(); // To be obtined from the Actor
        SubjectDto subject = subjectService.findBySubjectId(subjectId);
        
        StringBuffer sb = new StringBuffer();
        sb.append("Subject - "); 
        sb.append(subject.getSubjectName()); 
		
		// Build the Project List
		List<StudentProjectDto> studentProjectList = studentProjectService.findByStudentId(studentId);
		List<StudentProjectDto> finalProjectList = new ArrayList<StudentProjectDto>();
		for (StudentProjectDto sp : studentProjectList) {
			ProjectDto project = projectService.findByProjectId(sp.getProjectId());
			if (project.getSubjectId() == subjectId) {
				sp.setProjectTitle(project.getProjectTitle());
				
				if (sp.getScore() == null) {
					sp.setScore(0);
				}
				finalProjectList.add(sp);
			}
		}
		
		// Build the Homework List
		List<StudentHomeworkDto> studentHomeworkList = studentHomeworkService.findByStudentId(studentId);
		List<StudentHomeworkDto> finalHomeworkList = new ArrayList<StudentHomeworkDto>();
		for (StudentHomeworkDto sh : studentHomeworkList) {
			HomeworkDto homework = homeworkService.findByHomeworkId(sh.getHomeworkId());
			if (homework.getSubjectId() == subjectId) {
				sh.setHomeworkTitle(homework.getHomeworkTitle());
				
				if (sh.getScore() == null) {
					sh.setScore(0);
				}
				
				finalHomeworkList.add(sh);
			}
		}
		
		// Build the Exam List
		List<StudentExamDto> studentExamList = studentExamService.findAllByStudentId(studentId);
		List<StudentExamDto> finalExamList = new ArrayList<StudentExamDto>();
		for (StudentExamDto se : studentExamList) {
			ExamDto exam = examService.findByExamId(se.getExamId());
			if (exam.getSubjectId() == subjectId) {
				se.setExamTitle(exam.getExamTitle());
				
				if (se.getScore() == null) {
					se.setScore(0);
				}
				
				if (se.getStatus().equalsIgnoreCase("Not Taken")) {
					se.setTaken("No");
					se.setScoreStatus("Not Taken");
					
				} else {
					se.setTaken("Yes");
				}
				
				finalExamList.add(se);
			}
		}
		
		
		// Fetch submitted/taken count vs totals and percentages
		StudentEHPSummaryDto studentHomeworkSummary = studentHomeworkService.getStudentHomeworkSummaryBySubject(schoolYearId, studentId, subjectId);

		studentHomeworkSummary.setSummaryDesc("Submitted " + (studentHomeworkSummary.getTotalCompleted())
		+ " out of " + studentHomeworkSummary.getTotalCount());
		
		studentHomeworkSummary.setPercentComplete( (studentHomeworkSummary.getTotalCount() > 0) ?
				(new DecimalFormat("#").format((new Double(studentHomeworkSummary.getTotalCompleted())
						/ new Double(studentHomeworkSummary.getTotalCount())) * 100)) : "0");
		
		StudentEHPSummaryDto studentProjectSummary = studentProjectService.getStudentProjectSummaryBySubject(schoolYearId, studentId, subjectId);

		studentProjectSummary.setSummaryDesc("Submitted " + (studentProjectSummary.getTotalCompleted())
		+ " out of " + studentProjectSummary.getTotalCount());
		
		
		studentProjectSummary.setPercentComplete((studentProjectSummary.getTotalCount() > 0) ?
				(new DecimalFormat("#").format((new Double(studentProjectSummary.getTotalCompleted())
						/ new Double(studentProjectSummary.getTotalCount())) * 100)) : "0" );
		
		StudentEHPSummaryDto studentExamSummary = studentExamService.getStudentExamSummaryBySubject(schoolYearId, studentId, subjectId);

		studentExamSummary.setSummaryDesc("Submitted " + (studentExamSummary.getTotalCompleted())
		+ " out of " + studentExamSummary.getTotalCount());
		
		studentExamSummary.setPercentComplete( (studentExamSummary.getTotalCount() > 0) ?
				(new DecimalFormat("#").format((new Double(studentExamSummary.getTotalCompleted())
						/ new Double(studentExamSummary.getTotalCount())) * 100)) : "0");
		
		model.addAttribute("homeworkSummary", studentHomeworkSummary);
		model.addAttribute("projectSummary", studentProjectSummary);
		model.addAttribute("examSummary", studentExamSummary);
        model.addAttribute("projectList", finalProjectList);
        model.addAttribute("homeworkList", finalHomeworkList);
        model.addAttribute("examList", finalExamList);
        model.addAttribute("headerText", sb.toString());
		
		return "parent_student_subject_dashboard";
	}
    
    @GetMapping(value = {"/dashboardDto/{studentId}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody StudentDashboardDto allMessageThreadByActorId(HttpSession session, @PathVariable long studentId) throws NotFoundException, ParseException {
    	StudentDashboardDto dashboardDto = new StudentDashboardDto();
    	
    	Actor actor = (Actor) session.getAttribute("actorObj");
    	long schoolYearId = actor.getActiveSchoolYearId(); // To be obtined from the Actor
        
        StudentDto student = studentService.findByStudentId(studentId);
    	StudentSectionDto studentSection = studentSectionService.findByStudentIdAndSchoolYearId(studentId, schoolYearId);
    	List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findBySectionId(studentSection.getSectionId());
    	List<NeedsAttentionDto> needsAttentionList = new ArrayList<>();
    	SectionDto section = sectionService.findBySectionId(studentSection.getSectionId());
    	
    	List<StudentExamDto> studentExamList = studentExamService.findAllByStudentId(studentSection.getStudentId());
		List<StudentProjectDto> studentProjectList = studentProjectService.findByStudentId(studentSection.getStudentId());
		List<StudentHomeworkDto> studentHomeworkList = studentHomeworkService.findByStudentId(studentSection.getStudentId());
		Date today = Calendar.getInstance().getTime();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
    	
    	for (TeacherSubjectDto teacherSubject : teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(teacherSubject.getSubjectId());
			teacherSubject.setSubjectName(subject.getSubjectName());
			teacherSubject.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
			
			teacherSubject.setSectionName(section.getSectionName());
			teacherSubject.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
			
//			TeacherSubjectDto teacherSubject = teacherSubjectService.findBySubjectIdAndSectionId(sb.getSubjectId(), sb.getSectionId());
			TeacherDto teacher = teacherService.findByTeacherId(teacherSubject.getTeacherId());
			teacherSubject.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
			teacherSubject.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName() + " " + teacher.getLastName()));
			
			List<StudentHomeworkDto> tempStudentHomeworkList = new ArrayList<StudentHomeworkDto>();
			int homeworkSubmittedCount = 0;
			for (StudentHomeworkDto sh : studentHomeworkList) {
				HomeworkDto homework = homeworkService.findByHomeworkId(sh.getHomeworkId());
				if (homework.getSubjectId() == subject.getSubjectId()) {
					tempStudentHomeworkList.add(sh);
					if (sh.getStatus().equalsIgnoreCase("Submitted")) {
						homeworkSubmittedCount++;
					}
				}
			}
			
			List<StudentProjectDto> tempStudentProjectList = new ArrayList<StudentProjectDto>();
			int projectSubmittedCount = 0;
			for (StudentProjectDto sp : studentProjectList) {
				ProjectDto project = projectService.findByProjectId(sp.getProjectId());
				if (project.getSubjectId() == subject.getSubjectId()) {
					tempStudentProjectList.add(sp);
					if (sp.getStatus().equalsIgnoreCase("Submitted")) {
						projectSubmittedCount++;
					}
				}
			}
			
			List<StudentExamDto> tempStudentExamList = new ArrayList<StudentExamDto>();
			int examTakenCount = 0;
			for (StudentExamDto se : studentExamList) {
				ExamDto exam = examService.findByExamId(se.getExamId());
				if (exam.getSubjectId() == subject.getSubjectId()) {
					tempStudentExamList.add(se);
					if (se.getStatus().equalsIgnoreCase("Taken")) {
						examTakenCount++;
					}
				}
			}
			
			teacherSubject.setHomeworkCount(homeworkSubmittedCount+"/"+tempStudentHomeworkList.size());
			teacherSubject.setProjectCount(projectSubmittedCount+"/"+tempStudentProjectList.size());
			teacherSubject.setExamCount(examTakenCount+"/"+tempStudentExamList.size());
		}
    	
		// Build Needs Attention List - Homework
		for (StudentHomeworkDto studentHomework : studentHomeworkList) {
			
			Date submissionDate = df.parse(studentHomework.getSubmissionDate());
			
			if (studentHomework.getStatus().equalsIgnoreCase("Not Submitted") && today.after(submissionDate)) {
				HomeworkDto homework = homeworkService.findByHomeworkId(studentHomework.getHomeworkId());
				SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(homework.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentHomework.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Homework");
				naItem.setItemDate(studentHomework.getSubmissionDate());
				naItem.setItemTitle(studentHomework.getHomeworkTitle());
				naItem.setItemId(studentHomework.getStudentHomeworkId());
				
				needsAttentionList.add(naItem);
			}
		}
		
		// Build Needs Attention List - Project
		for (StudentProjectDto studentProject : studentProjectList) {
			
			Date submissionDate = df.parse(studentProject.getSubmissionDate());
			
			if (studentProject.getStatus().equalsIgnoreCase("Not Submitted") && today.after(submissionDate)) {
				ProjectDto project = projectService.findByProjectId(studentProject.getProjectId());
				SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(project.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentProject.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setStudentName(student.getFirstName() + " " + student.getLastName());
				naItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", student.getFirstName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Project");
				naItem.setItemDate(studentProject.getSubmissionDate());
				naItem.setItemTitle(studentProject.getProjectTitle());
				naItem.setItemId(studentProject.getStudentProjectId());
				
				needsAttentionList.add(naItem);
			}
		}
		
		// Build Needs Attention List - Exam
		for (StudentExamDto studentExam : studentExamList) {
			
			Date examDate = df.parse(studentExam.getExamDate());
			
			if (studentExam.getStatus().equalsIgnoreCase("Not Taken")  && today.after(examDate)) {
				ExamDto exam = examService.findByExamId(studentExam.getExamId());
				SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(exam.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentExam.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setStudentName(student.getFirstName() + " " + student.getLastName());
				naItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", student.getFirstName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Exam");
				naItem.setItemDate(studentExam.getExamDate());
				naItem.setItemTitle(studentExam.getTitle());
				naItem.setItemId(studentExam.getStudentExamId());
				
				needsAttentionList.add(naItem);
			}
		}
    	
    	dashboardDto.setSectionSubjectList(teacherSubjectList);
		dashboardDto.setNeedsAttentionList(needsAttentionList);
		
		return dashboardDto;	
    }
	
    
    @GetMapping(path = "/child/{studentId}/dashboard")
   	public String getChildDashboard(HttpSession session, Model model, @PathVariable long studentId) throws Exception{
    	 	
    	Actor actor = (Actor) session.getAttribute("actorObj");
        
        long schoolYearId = actor.getActiveSchoolYearId(); // To be obtined from the Actor
        
        StudentDto student = studentService.findByStudentId(studentId);
        
        StringBuffer str = new StringBuffer();
        str.append(student.getFirstName()); 
        str.append(" "); 
        str.append(student.getLastName());
        str.append(" Dashboard");
        		
		
		// Fetch submitted/taken count vs totals and percentages
		List<Long> studentIdList = new ArrayList<Long>();
		studentIdList.add(studentId);
		
		List<StudentEHPSummaryDto> studentProjSummary = studentProjectService.getStudentProjectSummary(schoolYearId, studentIdList);
		
		if(studentProjSummary != null && !studentProjSummary.isEmpty()) {
			studentProjSummary.get(0).setSummaryDesc("Submitted " + studentProjSummary.get(0).getTotalCompleted()
					+ " out of " + studentProjSummary.get(0).getTotalCount());
			studentProjSummary.get(0).setPercentComplete(
					new DecimalFormat("#").format((new Double(studentProjSummary.get(0).getTotalCompleted())
							/ new Double(studentProjSummary.get(0).getTotalCount())) * 100));
		}
		

		List<StudentEHPSummaryDto> studentHomeworkSummary = studentHomeworkService.getStudentHomeworkSummary(schoolYearId, studentIdList);
		
		if(studentHomeworkSummary != null && !studentHomeworkSummary.isEmpty()) {
			studentHomeworkSummary.get(0).setSummaryDesc("Submitted " + studentHomeworkSummary.get(0).getTotalCompleted()
					+ " out of " + studentHomeworkSummary.get(0).getTotalCount());
			studentHomeworkSummary.get(0).setPercentComplete(
					new DecimalFormat("#").format((new Double(studentHomeworkSummary.get(0).getTotalCompleted())
							/ new Double(studentHomeworkSummary.get(0).getTotalCount())) * 100));
		}
		

		List<StudentEHPSummaryDto> studentExamSummary = studentExamService.getStudentExamSummary(schoolYearId, studentIdList);
		
		if(studentExamSummary != null && !studentExamSummary.isEmpty()) {
			studentExamSummary.get(0).setSummaryDesc("Taken " + studentExamSummary.get(0).getTotalCompleted() + " out of "
					+ studentExamSummary.get(0).getTotalCount());
			studentExamSummary.get(0).setPercentComplete(
					new DecimalFormat("#").format((new Double(studentExamSummary.get(0).getTotalCompleted())
							/ new Double(studentExamSummary.get(0).getTotalCount())) * 100));
		}
		
		model.addAttribute("projSummary", (studentProjSummary != null && !studentProjSummary.isEmpty()) ? studentProjSummary.get(0) : new StudentEHPSummaryDto());
		model.addAttribute("homeworkSummary", (studentHomeworkSummary != null && !studentHomeworkSummary.isEmpty()) ? studentHomeworkSummary.get(0) : new StudentEHPSummaryDto());
		model.addAttribute("examSummary", (studentExamSummary != null && !studentExamSummary.isEmpty()) ? studentExamSummary.get(0) : new StudentEHPSummaryDto());
		model.addAttribute("headerText", str.toString());
		model.addAttribute("studentId", studentId);
		
		return "parent_student_dashboard";
    	
    	/** Dianne Old Code to be review later
    	 * 
    	
    	Actor actor = (Actor) session.getAttribute("actorObj");
    	
    	// This is for checking if studentId is under parent
    	// If not then error should be shown
    	@SuppressWarnings("unchecked")
		List<ParentStudentDto> parentStudentList = (List<ParentStudentDto>) session.getAttribute("parentStudentList");
    	boolean isStudentChildOfParent = false;
    	for(ParentStudentDto parentStudent: nullSafe(parentStudentList) ) {
    		if( parentStudent.getStudentId().equals( studentId )) {
    			isStudentChildOfParent = true;
    			break;
    		}
    	}
    	if( !isStudentChildOfParent ) {
    		throw new Exception();
    	}
    	//////
    	
    	StudentDto student = studentService.findByStudentId(studentId);
        
        StringBuffer str = new StringBuffer();
        str.append(student.getFirstName()); 
        str.append(" "); 
        str.append(student.getLastName());
        str.append(" Dashboard");
        
		StudentSectionDto studentSection = studentSectionService.findByStudentIdAndSchoolYearId(studentId, actor.getActiveSchoolYearId());
		List<SectionSubjectDto> sectionSubjectList = sectionSubjectService.findBySectionId(studentSection.getSectionId());
		List<NeedsAttentionDto> needsAttentionList = new ArrayList<>();
		SectionDto section = sectionService.findBySectionId(studentSection.getSectionId());

		// Fetch homeworks, projects and exams
		List<StudentExamDto> studentExamList = studentExamService.findAllByStudentId(studentSection.getStudentId());
		List<StudentProjectDto> studentProjectList = studentProjectService.findByStudentId(studentSection.getStudentId());
		List<StudentHomeworkDto> studentHomeworkList = studentHomeworkService.findByStudentId(studentSection.getStudentId());
		
		// Fetch submitted/taken count vs totals and percentages
		List<Long> studentIdList = new ArrayList<Long>();
		studentIdList.add(studentId);
		List<StudentEHPSummaryDto> studentProjSummary = studentProjectService.getStudentProjectSummary(actor.getActiveSchoolYearId(),
				studentIdList);
		studentProjSummary.get(0).setSummaryDesc("Submitted " + studentProjSummary.get(0).getTotalCompleted()
				+ " out of " + studentProjSummary.get(0).getTotalCount());
		studentProjSummary.get(0).setPercentComplete(
				new DecimalFormat("#").format((new Double(studentProjSummary.get(0).getTotalCompleted())
						/ new Double(studentProjSummary.get(0).getTotalCount())) * 100));

		List<StudentEHPSummaryDto> studentHomeworkSummary = studentHomeworkService
				.getStudentHomeworkSummary(actor.getActiveSchoolYearId(), studentIdList);
		studentHomeworkSummary.get(0).setSummaryDesc("Submitted " + studentHomeworkSummary.get(0).getTotalCompleted()
				+ " out of " + studentHomeworkSummary.get(0).getTotalCount());
		studentHomeworkSummary.get(0).setPercentComplete(
				new DecimalFormat("#").format((new Double(studentHomeworkSummary.get(0).getTotalCompleted())
						/ new Double(studentHomeworkSummary.get(0).getTotalCount())) * 100));

		List<StudentEHPSummaryDto> studentExamSummary = studentExamService.getStudentExamSummary(actor.getActiveSchoolYearId(),
				studentIdList);
		studentExamSummary.get(0).setSummaryDesc("Taken " + studentExamSummary.get(0).getTotalCompleted() + " out of "
				+ studentExamSummary.get(0).getTotalCount());
		studentExamSummary.get(0).setPercentComplete(
				new DecimalFormat("#").format((new Double(studentExamSummary.get(0).getTotalCompleted())
						/ new Double(studentExamSummary.get(0).getTotalCount())) * 100));
		
		for (SectionSubjectDto sb : sectionSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(sb.getSubjectId());
			sb.setSubjectName(subject.getSubjectName());
			sb.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
			
			sb.setSectionName(section.getSectionName());
			sb.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
			
			TeacherSubjectDto teacherSubject = teacherSubjectService.findBySubjectIdAndSectionId(sb.getSubjectId(), sb.getSectionId());
			TeacherDto teacher = teacherService.findByTeacherId(teacherSubject.getTeacherId());
			sb.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
			sb.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName() + " " + teacher.getLastName()));
			
			List<StudentHomeworkDto> tempStudentHomeworkList = new ArrayList<StudentHomeworkDto>();
			int homeworkSubmittedCount = 0;
			for (StudentHomeworkDto sh : studentHomeworkList) {
				HomeworkDto homework = homeworkService.findByHomeworkId(sh.getHomeworkId());
				if (homework.getSubjectId() == subject.getSubjectId()) {
					tempStudentHomeworkList.add(sh);
					if (sh.getStatus().equalsIgnoreCase("Submitted")) {
						homeworkSubmittedCount++;
					}
				}
			}
			
			List<StudentProjectDto> tempStudentProjectList = new ArrayList<StudentProjectDto>();
			int projectSubmittedCount = 0;
			for (StudentProjectDto sp : studentProjectList) {
				ProjectDto project = projectService.findByProjectId(sp.getProjectId());
				if (project.getSubjectId() == subject.getSubjectId()) {
					tempStudentProjectList.add(sp);
					if (sp.getStatus().equalsIgnoreCase("Submitted")) {
						projectSubmittedCount++;
					}
				}
			}
			
			List<StudentExamDto> tempStudentExamList = new ArrayList<StudentExamDto>();
			int examTakenCount = 0;
			for (StudentExamDto se : studentExamList) {
				ExamDto exam = examService.findByExamId(se.getExamId());
				if (exam.getSubjectId() == subject.getSubjectId()) {
					tempStudentExamList.add(se);
					if (se.getStatus().equalsIgnoreCase("Taken")) {
						examTakenCount++;
					}
				}
			}
			
			sb.setHomeworkCount(homeworkSubmittedCount+"/"+tempStudentHomeworkList.size());
			sb.setProjectCount(projectSubmittedCount+"/"+tempStudentProjectList.size());
			sb.setExamCount(examTakenCount+"/"+tempStudentExamList.size());
		}
		
		// Build Needs Attention List - Homework
		for (StudentHomeworkDto studentHomework : studentHomeworkList) {
			if (studentHomework.getStatus().equalsIgnoreCase("Not Submitted")) {
				HomeworkDto homework = homeworkService.findByHomeworkId(studentHomework.getHomeworkId());
				SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(homework.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentHomework.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Homework");
				naItem.setItemDate(studentHomework.getSubmissionDate());
				needsAttentionList.add(naItem);
			}
		}
		
		// Build Needs Attention List - Project
		for (StudentProjectDto studentProject : studentProjectList) {
			if (studentProject.getStatus().equalsIgnoreCase("Not Submitted")) {
				ProjectDto project = projectService.findByProjectId(studentProject.getProjectId());
				SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(project.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentProject.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setStudentName(student.getFirstName() + " " + student.getLastName());
				naItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", student.getFirstName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Project");
				naItem.setItemDate(studentProject.getSubmissionDate());
				needsAttentionList.add(naItem);
			}
		}
		
		// Build Needs Attention List - Exam
		for (StudentExamDto studentExam : studentExamList) {
			if (studentExam.getStatus().equalsIgnoreCase("Missed")) {
				ExamDto exam = examService.findByExamId(studentExam.getExamId());
				SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
				TeacherDto teacher = teacherService.findByTeacherId(exam.getTeacherId());
				NeedsAttentionDto naItem = new NeedsAttentionDto();
				
				naItem.setItemStatus(studentExam.getStatus());
				naItem.setTeacherId(teacher.getTeacherId());
				naItem.setTeacherName(teacher.getFirstName() + " " + teacher.getLastName());
				naItem.setTeacherIconLabel(SchoolUtil.getIconLabel("teacher", teacher.getFirstName()));
				naItem.setSubjectId(subject.getSubjectId());
				naItem.setSubjectName(subject.getSubjectName());
				naItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				naItem.setStudentName(student.getFirstName() + " " + student.getLastName());
				naItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", student.getFirstName()));
				naItem.setSectionName(section.getSectionName());
				naItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
				naItem.setItemType("Exam");
				naItem.setItemDate(studentExam.getExamDate());
				needsAttentionList.add(naItem);
			}
		}
		
		model.addAttribute("projSummary", studentProjSummary.get(0));
		model.addAttribute("homeworkSummary", studentHomeworkSummary.get(0));
		model.addAttribute("examSummary", studentExamSummary.get(0));
		model.addAttribute("subjectList", sectionSubjectList);
		model.addAttribute("needsAttentionList", needsAttentionList);
		model.addAttribute("headerText", str.toString());
		
		return "student_dashboard";
		
		**/
    	
    }
    
    @GetMapping("/project/viewdetails/{studentProjectId}")
	public String studentProjectViewDetails(Model model, @PathVariable Long studentProjectId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		StudentProjectDto studentProject = studentProjectService.findByStudentProjectId(studentProjectId);
		ProjectDto project = projectService.findByProjectId(studentProject.getProjectId());
		SectionDto section = sectionService.findBySectionId(studentProject.getSectionId());
		studentProject.setSectionName(section.getSectionName());
		SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
		studentProject.setSubjectName(subject.getSubjectName());
		StudentDto student = studentService.findByStudentId(studentProject.getStudentId());
		studentProject.setAssignedTo(student.getFirstName() + " " + student.getLastName());
		
		/** START GET TEACHER UPLOADS **/
		List<ProjectAttachment> paList = projectAttachmentRepository.findByProjectId(project.getProjectId());
				
		List<Long> teacherFileIds = new ArrayList<Long>();
		teacherFileIds.add(new Long(0));
		
		for (ProjectAttachment pa : paList) {			
			teacherFileIds.add(pa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", project.getSchoolId(), project.getTeacherId(), teacherFile.getOriginalFilename(),
				this.rootLocation.resolve(teacherFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
				
		Stream<TeacherFile> imgsForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds);
		List<String> initialPreviewForTeachers = imgsForTeachers
    			.map(buildUrlForTeacherFile)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfigForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(project.getSchoolId()),"/teacher/",
								String.valueOf(project.getTeacherId()),"/teacherfile/",
								imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreviewForTeachers", initialPreviewForTeachers.toArray());
		model.addAttribute("initialPreviewConfigForTeachers", mapper.writeValueAsString(initialPreviewConfigForTeachers));
		
		/** END GET TEACHER UPLOADS **/
		
		Function<ImageFile, String> buildUrl = imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveProjectFile", student.getSchoolId(), student.getStudentId(), studentProjectId, 
				imageFile.getOriginalFilename(),
				this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
		
		ProjectFileUploadDto projectFileUploadDto = new ProjectFileUploadDto(null,
				student.getSchoolId(),
				student.getStudentId(),
				studentProject.getProjectId(),
				studentProject.getStudentProjectId());
		Stream<ImageFile> imgs = storageService.loadAllProjectFiles(projectFileUploadDto);
		List<String> initialPreview = imgs
    			.map(buildUrl)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfig = storageService.loadAllProjectFiles(projectFileUploadDto)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(student.getSchoolId()),"/student/",
								String.valueOf(student.getStudentId()),"/project/",
								String.valueOf(studentProject.getProjectId()),
								"/",imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreview", initialPreview.toArray());
		model.addAttribute("initialPreviewConfig", mapper.writeValueAsString(initialPreviewConfig));
		
		model.addAttribute("project", project);
		model.addAttribute("studentProject", studentProject);
		
		return "parent_student_project_view_details";
	}
	
	@GetMapping("/exam/viewdetails/{studentExamId}")
	public String studentExamViewDetails(Model model, @PathVariable Long studentExamId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		StudentExamDto studentExam = studentExamService.findByStudentExamId(studentExamId);
		LocalDate parsedExamDate = LocalDate.parse(studentExam.getExamDate(), 
				DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		// check the date of exam, redirect to previous page if exam date is future
		if (LocalDate.now().compareTo(parsedExamDate) < 0) {
			return "redirect:/parents/subject_dashboard/" + studentExam.getStudentId() +"/"+ studentExam.getSubjectId();
		}
		
		ExamDto exam = examService.findByExamId(studentExam.getExamId());
		SectionDto section = sectionService.findBySectionId(studentExam.getSectionId());
		studentExam.setSectionName(section.getSectionName());
		SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
		studentExam.setSubjectName(subject.getSubjectName());
		StudentDto student = studentService.findByStudentId(studentExam.getStudentId());
		studentExam.setAssignedTo(student.getFirstName() + " " + student.getLastName());
		
		String oldstring = studentExam.getExamDate();
		LocalDateTime datetime = LocalDateTime.parse(oldstring, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		String dateTimeFormatted = datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
		studentExam.setExamDate(dateTimeFormatted);
		
		/** START GET TEACHER UPLOADS **/
		List<ExamAttachment> paList = examAttachmentRepository.findByExamId(exam.getExamId());
				
		List<Long> teacherFileIds = new ArrayList<Long>();
		teacherFileIds.add(new Long(0));
		
		for (ExamAttachment pa : paList) {			
			teacherFileIds.add(pa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", exam.getSchoolId(), exam.getTeacherId(), teacherFile.getOriginalFilename(),
				this.rootLocation.resolve(teacherFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
				
		Stream<TeacherFile> imgsForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds);
		List<String> initialPreviewForTeachers = imgsForTeachers
    			.map(buildUrlForTeacherFile)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfigForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(exam.getSchoolId()),"/teacher/",
								String.valueOf(exam.getTeacherId()),"/teacherfile/",
								imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreviewForTeachers", initialPreviewForTeachers.toArray());
		model.addAttribute("initialPreviewConfigForTeachers", mapper.writeValueAsString(initialPreviewConfigForTeachers));
		
		/** END GET TEACHER UPLOADS **/
		
		Function<ImageFile, String> buildUrl = imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveExamFile", exam.getSchoolId(), student.getStudentId(), studentExam.getStudentExamId(), 
				imageFile.getOriginalFilename(),
				this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
		
		ExamFileUploadDto examFileUploadDto = new ExamFileUploadDto(null,
				student.getSchoolId(),
				student.getStudentId(),
				studentExam.getExamId(),
				studentExam.getStudentExamId());
		Stream<ImageFile> imgs = storageService.loadAllExamFiles(examFileUploadDto);
		List<String> initialPreview = imgs
    			.map(buildUrl)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfig = storageService.loadAllExamFiles(examFileUploadDto)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(student.getSchoolId()),"/student/",
								String.valueOf(student.getStudentId()),"/project/",
								String.valueOf(studentExam.getExamId()),
								"/",imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreview", initialPreview.toArray());
		model.addAttribute("initialPreviewConfig", mapper.writeValueAsString(initialPreviewConfig));
		
		List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
		questionList = questionnaireService.findAllByExamId(exam.getExamId());

		
		for (QuestionnaireDto question : questionList) {
			List<ChoiceDto> choiceList = choiceService.findAllByQuestionnaireId(question.getQuestionnaireId());
			
			StudentAnswerDto studentAnswer = studentAnswerService.findByQuestionnaireIdAndStudentId(question.getQuestionnaireId(), studentExam.getStudentId());
			
			for (ChoiceDto choice : choiceList) {
				if ((studentAnswer.getAnswerValue() != null) && (choice.getChoiceValue().equalsIgnoreCase(studentAnswer.getAnswerValue()))) {
					choice.setChecked("yes");
				}
			}
			
			question.setChoiceList(choiceList);
		}
		
		studentExam.setQuestionList(questionList);
		studentExam.setSubjectId(exam.getSubjectId());
		
		model.addAttribute("exam", exam);
		model.addAttribute("studentExam", studentExam);
		
		return "parent_student_exam_view_details";
	}
	
	@GetMapping("/homework/viewdetails/{studentHomeworkId}")
	public String studentHomeworkViewDetails(Model model, @PathVariable Long studentHomeworkId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		StudentHomeworkDto studentHomework = studentHomeworkService.findByStudentHomeworkId(studentHomeworkId);
		HomeworkDto homework = homeworkService.findByHomeworkId(studentHomework.getHomeworkId());
		SectionDto section = sectionService.findBySectionId(studentHomework.getSectionId());
		studentHomework.setSectionName(section.getSectionName());
		SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
		studentHomework.setSubjectName(subject.getSubjectName());
		StudentDto student = studentService.findByStudentId(studentHomework.getStudentId());
		studentHomework.setAssignedTo(student.getFirstName() + " " + student.getLastName());
		
		/** START GET TEACHER UPLOADS **/
		List<HomeworkAttachment> hwaList = homeworkAttachmentRepository.findByHomeworkId(homework.getHomeworkId());
				
		List<Long> teacherFileIds = new ArrayList<Long>();
		teacherFileIds.add(new Long(0));
		
		for (HomeworkAttachment pa : hwaList) {			
			teacherFileIds.add(pa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", student.getSchoolId(), homework.getTeacherId(), teacherFile.getOriginalFilename(),
				this.rootLocation.resolve(teacherFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
				
		Stream<TeacherFile> imgsForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds);
		List<String> initialPreviewForTeachers = imgsForTeachers
    			.map(buildUrlForTeacherFile)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfigForTeachers = storageService.findAllByTeacherFileIds(teacherFileIds)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(homework.getSchoolId()),"/teacher/",
								String.valueOf(homework.getTeacherId()),"/teacherfile/",
								imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreviewForTeachers", initialPreviewForTeachers.toArray());
		model.addAttribute("initialPreviewConfigForTeachers", mapper.writeValueAsString(initialPreviewConfigForTeachers));
		
		/** END GET TEACHER UPLOADS **/
		
		Function<ImageFile, String> buildUrl = imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveProjectFile", student.getSchoolId(), student.getStudentId(), studentHomeworkId, 
				imageFile.getOriginalFilename(),
				this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
				.build()
				.normalize()
				.toUriString();
		
		HomeworkFileUploadDto homeworkFileUploadDto = new HomeworkFileUploadDto(null,
				student.getSchoolId(),
				student.getStudentId(),
				studentHomework.getHomeworkId(),
				studentHomework.getStudentHomeworkId());
		Stream<ImageFile> imgs = storageService.loadAllHomeworkFiles(homeworkFileUploadDto);
		List<String> initialPreview = imgs
    			.map(buildUrl)
    			.map(str -> str.substring(str.indexOf("/spms")))
    			.map(str -> "https://www.cdsi-spms.com" + str)
    			.peek(log::debug)
    			.collect(Collectors.toList());
		List<InitialPreviewConfig> initialPreviewConfig = storageService.loadAllHomeworkFiles(homeworkFileUploadDto)
				.map(imgf -> new InitialPreviewConfig(
						imgf.getType(),
						imgf.getFileFormat(),
						imgf.getOriginalFilename(),
						String.join("", req.getContextPath(),"/files/",
								String.valueOf(student.getSchoolId()),"/student/",
								String.valueOf(student.getStudentId()),"/homework/",
								String.valueOf(studentHomework.getHomeworkId()),
								"/",imgf.getOriginalFilename(),"?filename=",
								imgf.getFilename()),
						""))
				.collect(Collectors.toList());
		
		model.addAttribute("initialPreview", initialPreview.toArray());
		model.addAttribute("initialPreviewConfig", mapper.writeValueAsString(initialPreviewConfig));
		
		model.addAttribute("homework", homework);
		model.addAttribute("studentHomework", studentHomework);
		
		return "parent_student_homework_view_details";
	}
    
    
    
	@GetMapping("/findAll")
	public @ResponseBody ResponseEntity<List<ParentDto>> findAllParentList(Pageable pageable){
		List<ParentDto> parents = null;
		try {
			parents = parentService.findAll(pageable);
			return ResponseEntity.ok(parents);
		
		}  catch (Exception e) {
			return new ResponseEntity<List<ParentDto>>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

	@GetMapping("/findbyusername/{schoolId}/{username}")
	public ResponseEntity<ParentDto> findByUsername(@PathVariable long schoolId, @PathVariable String username) {
		ParentDto parentDto = null;
		UXMessage msg = new UXMessage();
		try {
			parentDto = parentService.findByUsername(schoolId, username);

			if (parentDto == null) {
				throw new NotFoundException(ResponseConstants.ERROR_PARENT_DOES_NOT_EXIST);
			}

		} catch (NotFoundException nfe) {
			return new ResponseEntity<ParentDto>(HttpStatus.NOT_FOUND);
		
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC_CODE);
			msg.setMessage(ResponseConstants.ERROR_GENERIC);
		}

		return new ResponseEntity<ParentDto>(HttpStatus.NOT_FOUND);
	}

	@PostMapping("/save")
	public @ResponseBody ResponseEntity<UXMessage> save(@RequestBody ParentDto parent) {

		UXMessage msg = new UXMessage();
		// Todo: add null and empty validation for the required fields

		try {

			// If parent id is null or 0 - this means this is Create function
			if (parent.getParentId() == 0) {
				ParentDto parentByUsername = parentService.findByUsername(parent.getSchoolId(), parent.getUsername());

				if (parentByUsername == null) {
					parentService.save(parent);
					msg.setCode(ResponseConstants.SUCCESS_CODE);
					msg.setMessage(ResponseConstants.SUCCESS_SAVED);

				} else {
					throw new ParameterException(ResponseConstants.ERROR_USERNAME_EXIST,
							ResponseConstants.ERROR_USERNAME_EXIST_CODE);
				}

				// Update function
			} else {
				ParentDto parentById = parentService.findByParentId(parent.getParentId());

				if (parentById != null) {
					parentService.save(parent);
					msg.setCode(ResponseConstants.SUCCESS_CODE);
					msg.setMessage(ResponseConstants.SUCCESS_UPDATED);

				} else {
					throw new ParameterException(ResponseConstants.ERROR_PARENT_DOES_NOT_EXIST,
							ResponseConstants.ERROR_PARENT_ID_DOES_NOT_EXIST_CODE);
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
	
	private static <E> List<E> nullSafe(List<E> list) {
		if(list == null) {
			list = Collections.emptyList();
		}
		return list;
	}

}
