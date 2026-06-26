package com.cdsi.spms.controller;

import static java.util.stream.Collectors.toList;

import java.nio.file.Path;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdsi.spms.dao.ExamAttachmentRepository;
import com.cdsi.spms.dao.HomeworkAttachmentRepository;
import com.cdsi.spms.dao.ProjectAttachmentRepository;
import com.cdsi.spms.dao.TeacherFileRepository;
import com.cdsi.spms.dto.AdminUserDto;
import com.cdsi.spms.dto.ChoiceDto;
import com.cdsi.spms.dto.ExamAssignmentDto;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.ExamFileUploadDto;
import com.cdsi.spms.dto.ExamManagementDto;
import com.cdsi.spms.dto.FlexDatalistResult;
import com.cdsi.spms.dto.HomeworkAssignmentDto;
import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.HomeworkFileUploadDto;
import com.cdsi.spms.dto.HomeworkManagementDto;
import com.cdsi.spms.dto.InitialPreviewConfig;
import com.cdsi.spms.dto.NeedsAttentionDto;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.dto.ProjectAssignmentDto;
import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.dto.ProjectFileUploadDto;
import com.cdsi.spms.dto.ProjectManagementDto;
import com.cdsi.spms.dto.QuestionnaireDto;
import com.cdsi.spms.dto.SchoolYearDto;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentAnswerDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.StudentSectionDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDashboardDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.dto.TeacherFileDto;
import com.cdsi.spms.dto.TeacherFileSummaryDto;
import com.cdsi.spms.dto.TeacherFileUploadDto;
import com.cdsi.spms.dto.TeacherProfileDto;
import com.cdsi.spms.dto.TeacherSubjectDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.AssignExamForm;
import com.cdsi.spms.model.AssignHomeworkForm;
import com.cdsi.spms.model.AssignProjectForm;
import com.cdsi.spms.model.ExamAttachment;
import com.cdsi.spms.model.HomeworkAttachment;
import com.cdsi.spms.model.ImageFile;
import com.cdsi.spms.model.ProjectAttachment;
import com.cdsi.spms.model.StudentExamForm;
import com.cdsi.spms.model.StudentHomeworkForm;
import com.cdsi.spms.model.StudentProjectForm;
import com.cdsi.spms.model.Teacher;
import com.cdsi.spms.model.TeacherFile;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.AdminUserService;
import com.cdsi.spms.service.ChoiceService;
import com.cdsi.spms.service.ExamService;
import com.cdsi.spms.service.HomeworkService;
import com.cdsi.spms.service.ParentService;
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
@RequestMapping(value = "/teachers")
public class TeacherController {

	private final Path rootLocation;
	private final StorageService storageService;
	@Autowired private ObjectMapper mapper;
	
	@Autowired private TeacherService teacherService;
	@Autowired private StudentService studentService;
	@Autowired private SectionService sectionService;
	@Autowired private SubjectService subjectService;
	@Autowired private ExamService examService;
	@Autowired private ProjectService projectService;
	@Autowired private HomeworkService homeworkService;
	@Autowired private QuestionnaireService questionnaireService;
	@Autowired private StudentAnswerService studentAnswerService;
	@Autowired private ChoiceService choiceService;
	@Autowired private TeacherSubjectService teacherSubjectService;
	@Autowired private StudentSectionService studentSectionService;
	@Autowired private StudentExamService studentExamService;
	@Autowired private StudentHomeworkService studentHomeworkService;
	@Autowired private StudentProjectService studentProjectService;
	@Autowired private AdminUserService adminUserService;
	@Autowired private ParentService parentService;
	@Autowired private SchoolYearService schoolYearService; 
	
	@Autowired private HomeworkAttachmentRepository homeworkAttachmentRepository;
	@Autowired private ProjectAttachmentRepository projectAttachmentRepository;
	@Autowired private ExamAttachmentRepository examAttachmentRepository;
	@Autowired private TeacherFileRepository teacherFileRepository;
	
	public TeacherController(StorageService storageService) {
		this.storageService = storageService;
		this.rootLocation = this.storageService.getRootLocation();
	}
    
	@Value("${img.location.root}")
	private String imgRootLocation;
	
	@GetMapping("/findbyschoolid/{schoolId}")
	public ResponseEntity<List<TeacherDto>> findBySchoolId(@PathVariable long schoolId) {
		return ResponseEntity.ok(teacherService.findAllBySchoolId(schoolId));
	}
	
	@GetMapping("/findbyusername/{schoolId}/{username}")
	public ResponseEntity<TeacherDto> findByUsername(@PathVariable long schoolId, @PathVariable String username) {
		TeacherDto teacherDto = null;
		
		try {
			teacherDto = teacherService.findByUsername(schoolId, username);
			if (teacherDto == null) {
				throw new NotFoundException(ResponseConstants.ERROR_TEACHER_DOES_NOT_EXIST);
			}
		} catch (NotFoundException nfe) {
			return new ResponseEntity<TeacherDto> (HttpStatus.NOT_FOUND);
		}
		
		return ResponseEntity.ok(teacherDto);
	}
	
	@PostMapping(value="/save" )
	public String save(@Valid TeacherDto teacherDto, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		System.out.println(String.format("Teacher submitted: %s", teacherDto));
		
		UXMessage msg = new UXMessage();
		boolean isUsernameUnique = true;
		
		try {
			TeacherDto teacherByUsername = teacherService.findByUsername(teacherDto.getSchoolId(), teacherDto.getUsername().substring(1));
			System.out.println(String.format("Teacher fetched: %s", teacherByUsername));
			
			// Check if the username is unique
			if (teacherByUsername != null) {
				if (SchoolUtil.isFetchedTeacherForUpdate(teacherByUsername, teacherDto)) {
					isUsernameUnique = true;
				} else {
					msg.setCode(ResponseConstants.ERROR_USERNAME_EXIST_CODE);
					msg.setMessage(ResponseConstants.ERROR_USERNAME_EXIST);
					isUsernameUnique = false;
				}
			}
			
			// If username is unique, then proceed with save/update
			if (isUsernameUnique) {
				teacherDto.setUsername(teacherDto.getUsername().substring(1));
				teacherService.save(teacherDto);
				msg.setCode("SUCCESS");
				msg.setMessage("Successfully saved.");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		//return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/profile/" + actor.getActorId();
		// Use flashattribute - UXMsg
		// Redirect to teachers/profile
	}
	
	@GetMapping(value = {"/dashboardDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody TeacherDashboardDto allMessageThreadByActorId(HttpSession session) throws NotFoundException, ParseException {
		TeacherDashboardDto dashboardDto = new TeacherDashboardDto();
		
		Actor teacherActor = (Actor) session.getAttribute("actorObj");
		Long teacherId = teacherActor.getActorId();
		
		List<Long> subjectIdList = new ArrayList<Long>();
		
		TeacherDto teacher = teacherService.findByTeacherId(teacherId);

		
		// Lists that will be sent to the UI Datatable
		List<TeacherSubjectDto> classList = new ArrayList<TeacherSubjectDto>();
		List<NeedsAttentionDto> needsAttentionList = new ArrayList<NeedsAttentionDto>();
		List<Long> sectionIdList = new ArrayList<Long>();
		
		List<TeacherSubjectDto> teacherSubjectList = new ArrayList<>();
		
		teacherSubjectList = teacherSubjectService.findByTeacherId(teacherId);
		Date today = Calendar.getInstance().getTime();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			
			if (!subjectIdList.contains(ts.getSubjectId())) {
				subjectIdList.add(ts.getSubjectId());
			}
							
			SectionDto section = sectionService.findBySectionId(ts.getSectionId());
				
			ts.setSectionName(section.getSectionName());
			ts.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
			ts.setSectionClassUrl(section.getSectionClassUrl());
			

			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			ts.setSubjectName(subject.getSubjectName());
			ts.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
				
			List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(ts.getSectionId());
			ts.setNumOfStudents(studentSectionList.size());
				
			classList.add(ts);
				
			if (!sectionIdList.contains(ts.getSectionId())) {
				sectionIdList.add(ts.getSectionId());
					
				for (StudentSectionDto studentSection : studentSectionList) {
					List<StudentExamDto> studentExamList = studentExamService.findAllByStudentId(studentSection.getStudentId());
					List<StudentProjectDto> studentProjectList = studentProjectService.findByStudentId(studentSection.getStudentId());
					List<StudentHomeworkDto> studentHomeworkList = studentHomeworkService.findByStudentId(studentSection.getStudentId());
						
					// Obtain all missed exams of the student
					for (StudentExamDto studentExam : studentExamList) {						
						
						ExamDto exam = examService.findByExamId(studentExam.getExamId());
							
						if (exam.getSubjectId() == ts.getSubjectId()) {
							
							Date examDate = df.parse(studentExam.getExamDate());
							
							if (studentExam.getStatus().equalsIgnoreCase("Not Taken") && today.after(examDate)) {
									
								StudentDto studentItem = studentService.findByStudentId(studentExam.getStudentId());
									
								NeedsAttentionDto needsAttentionItem = new NeedsAttentionDto();
								needsAttentionItem.setItemStatus(studentExam.getStatus());
								needsAttentionItem.setSubjectName(subject.getSubjectName());
								needsAttentionItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
								needsAttentionItem.setStudentName(studentItem.getFirstName() + " " + studentItem.getLastName());
								needsAttentionItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", studentItem.getFirstName()));
								needsAttentionItem.setSectionName(section.getSectionName());
								needsAttentionItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
								needsAttentionItem.setItemType("Exam");
								needsAttentionItem.setItemDate(studentExam.getExamDate());
								needsAttentionItem.setItemTitle(studentExam.getTitle());
								needsAttentionItem.setItemId(studentExam.getStudentExamId());
									
								needsAttentionList.add(needsAttentionItem);
							}
						}
					}
						
					// Obtain all the projects that are not yet submitted by the student and are due already
					for (StudentProjectDto studentProject : studentProjectList) {
							
						ProjectDto project = projectService.findByProjectId(studentProject.getProjectId());
							
						if (project.getSubjectId() == ts.getSubjectId()) {
							
							Date submissionDate = df.parse(studentProject.getSubmissionDate());
							
							if (studentProject.getStatus().equalsIgnoreCase("Not Submitted") && today.after(submissionDate)) {
									
								StudentDto studentItem = studentService.findByStudentId(studentProject.getStudentId());
									
								NeedsAttentionDto needsAttentionItem = new NeedsAttentionDto();
								needsAttentionItem.setItemStatus(studentProject.getStatus());
								needsAttentionItem.setSubjectName(subject.getSubjectName());
								needsAttentionItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
								needsAttentionItem.setStudentName(studentItem.getFirstName() + " " + studentItem.getLastName());
								needsAttentionItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", studentItem.getFirstName()));
								needsAttentionItem.setSectionName(section.getSectionName());
								needsAttentionItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", Character.toString(section.getSectionName().charAt(0))));
								needsAttentionItem.setItemType("Project");
								needsAttentionItem.setItemDate(studentProject.getSubmissionDate());
								needsAttentionItem.setItemTitle(studentProject.getProjectTitle());
								needsAttentionItem.setItemId(studentProject.getStudentProjectId());
									
								needsAttentionList.add(needsAttentionItem);
							}
						}
						
					}
						
					// Obtain all the homeworks that are not yet submitted by the student and are due already
					for (StudentHomeworkDto studentHomework : studentHomeworkList) {
							
						HomeworkDto homework = homeworkService.findByHomeworkId(studentHomework.getHomeworkId());
							
						if (homework.getSubjectId() == ts.getSubjectId()) {
							
							Date submissionDate = df.parse(studentHomework.getSubmissionDate());
							
							if (studentHomework.getStatus().equalsIgnoreCase("Not Submitted") && today.after(submissionDate)) {
									
								StudentDto studentItem = studentService.findByStudentId(studentHomework.getStudentId());
									
								NeedsAttentionDto needsAttentionItem = new NeedsAttentionDto();
								needsAttentionItem.setItemStatus(studentHomework.getStatus());
								needsAttentionItem.setSubjectName(subject.getSubjectName());
								needsAttentionItem.setSubjectIconLabel(SchoolUtil.getIconLabel("subject", subject.getSubjectName()));
								needsAttentionItem.setStudentName(studentItem.getFirstName() + " " + studentItem.getLastName());
								needsAttentionItem.setStudentIconLabel(SchoolUtil.getIconLabel("student", studentItem.getFirstName()));
								needsAttentionItem.setSectionName(section.getSectionName());
								needsAttentionItem.setSectionIconLabel(SchoolUtil.getIconLabel("section", ""+section.getSectionName().charAt(0)));
								needsAttentionItem.setItemType("Homework");
								needsAttentionItem.setItemDate(studentHomework.getSubmissionDate());
								needsAttentionItem.setItemTitle(studentHomework.getHomeworkTitle());
								needsAttentionItem.setItemId(studentHomework.getStudentHomeworkId());
									
								needsAttentionList.add(needsAttentionItem);
							}
						}
					}
				}
			}

		}
		
		
		dashboardDto.setTeacherDto(teacher);
		dashboardDto.setClassList(classList);
		dashboardDto.setNeedsAttentionList(needsAttentionList);
		
		return dashboardDto;
	}

	@GetMapping("/dashboard")
	public String teacherDashboard(Model model, HttpSession session, Authentication auth,
            RedirectAttributes redirect) {	
		Object obj = session.getAttribute("actorObj");
		
		if (null == obj) {
			Teacher teacher = (Teacher) auth.getPrincipal();
			Actor actor = new Actor();
			actor.setActorId(teacher.getTeacherId());
			actor.setSchoolId(teacher.getSchoolId());
			actor.setActorName(String.join(" ", teacher.getFirstName(), teacher.getLastName()));
			actor.setActorRole("Teacher");
//			actor.setActiveSchoolYearId(1L);
//			session.setAttribute("actorObj", actor);
			SchoolYearDto sy = this.schoolYearService.findByStatusAndSchoolId("ACTIVE", teacher.getSchoolId());
			
            if (sy != null) {
                actor.setActiveSchoolYearId(sy.getSchoolYearId());
                session.setAttribute("actorObj", actor);
            } else {
                session.setAttribute("actorObj", actor);
                redirect.addFlashAttribute("uxmessage",
                        new UXMessage("ERROR", "No active school year found. Please create one."));
                return "teacher_dashboard";
            }
		}
		return "teacher_dashboard";
	}
	
	/**
	 * Teacher Class Dashboard
	 * 
	 * @param model
	 * @param sectionId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/classdashboard/{sectionId}/{subjectId}")
	public String teacherClassDashboard(Model model, @PathVariable long sectionId, @PathVariable long subjectId, HttpServletRequest request, HttpSession session) throws NotFoundException {
		
		
		Actor teacherActor = (Actor) session.getAttribute("actorObj");
		Long teacherId = teacherActor.getActorId();
		Long schoolYearId = teacherActor.getActiveSchoolYearId();

		TeacherDto teacher = teacherService.findByTeacherId(teacherId);
				
		List<StudentSectionDto> studentSectionList = new ArrayList<StudentSectionDto>();
		
		// Get the section via the section id
		SectionDto section = sectionService.findBySectionId(sectionId);
				
		// Get the students in the of the given section
		studentSectionList = studentSectionService.findBySectionId(sectionId);
		
		for (StudentSectionDto studentSection : studentSectionList) {
			StudentDto student = studentService.findByStudentId(studentSection.getStudentId()) ;
			
			//List<StudentExamDto> studentExamList = new ArrayList<StudentExamDto>(); 
			//List<StudentHomeworkDto> studentHomeworkList = new ArrayList<StudentHomeworkDto>();
			//List<StudentProjectDto> studentProjectList = new ArrayList<StudentProjectDto>();
			
			// Set profile pic
			//studentSection.setPhoto(SchoolUtil.getProfileImage(this.imgRootLocation, student.getSchoolId(), "student", student.getStudentId()));
			studentSection.setPhoto(request.getContextPath() + "/files/" + student.getSchoolId() + "/Student/" + student.getStudentId());
			
			// Set full name
			studentSection.setFullName(student.getFirstName() + " " + student.getLastName());
			
			// Set section
			studentSection.setSectionName(section.getSectionName());
			
			// Exams
			StudentEHPSummaryDto studentExamSummary = studentExamService.getStudentExamSummaryBySubject(schoolYearId, studentSection.getStudentId(), subjectId);
			// Set total exams
			studentSection.setTotalExams(studentExamSummary.getTotalCount());
			// Set completed exams
			studentSection.setCompletedExams(studentExamSummary.getTotalCompleted());
			
			// Homeworks
			StudentEHPSummaryDto studentHomeworkSummary = studentHomeworkService.getStudentHomeworkSummaryBySubject(schoolYearId, studentSection.getStudentId(), subjectId);
			// Set total homeworks
			studentSection.setTotalHomeworks(studentHomeworkSummary.getTotalCount());
			// Set completetd homeworks
			studentSection.setCompletedHomeworks(studentHomeworkSummary.getTotalCompleted());
			
			// Projects
			StudentEHPSummaryDto studentProjectSummary = studentProjectService.getStudentProjectSummaryBySubject(schoolYearId, studentSection.getStudentId(), subjectId);
			// Set total projects
			studentSection.setTotalProjects(studentProjectSummary.getTotalCount());
			// Set submitted projects
			studentSection.setSubmittedProjects(studentProjectSummary.getTotalCompleted());
		}
		
		
		model.addAttribute("subjectId", subjectId);
		String sectionDisplay = "Grade " + section.getSectionName() + " Class List";
		model.addAttribute("sectionDisplay", sectionDisplay);
		model.addAttribute("classStudents", studentSectionList);
		model.addAttribute("teacher", teacher);
		
		return "teacher_class_dashboard";
	}
	
	@GetMapping("/studentdashboard/{studentId}/{subjectId}")
	public String teacherStudentDashboard(Model model, @PathVariable long studentId, @PathVariable long subjectId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
        
        long schoolYearId = actor.getActiveSchoolYearId();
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
		
		studentProjectSummary.setPercentComplete( (studentProjectSummary.getTotalCount() > 0) ?
				(new DecimalFormat("#").format((new Double(studentProjectSummary.getTotalCompleted())
						/ new Double(studentProjectSummary.getTotalCount())) * 100)) : "0");
		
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
		
		//return "student_subject_dashboard";
		
		return "teacher_student_dashboard";
	}
	
	
	@GetMapping("/project/viewdetails/{studentProjectId}")
	public String studentProjectViewDetails(Model model, @PathVariable Long studentProjectId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
				
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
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
				"serveTeacherFile", student.getSchoolId(), teacherId, teacherFile.getOriginalFilename(),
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
		
		return "teacher_student_project_view_details";
	}
	
	@GetMapping("/exam/viewdetails/{studentExamId}")
	public String studentExamViewDetails(Model model, @PathVariable Long studentExamId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		StudentExamDto studentExam = studentExamService.findByStudentExamId(studentExamId);
		ExamDto exam = examService.findByExamId(studentExam.getExamId());
		SectionDto section = sectionService.findBySectionId(studentExam.getSectionId());
		studentExam.setSectionName(section.getSectionName());
		SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
		studentExam.setSubjectName(subject.getSubjectName());
		StudentDto student = studentService.findByStudentId(studentExam.getStudentId());
		studentExam.setAssignedTo(student.getFirstName() + " " + student.getLastName());
		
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
		
		if (questionList.size() > 0) {
			studentExam.setHasQuestions(true);
		} else {
			studentExam.setHasQuestions(false);
		}
		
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
		
		return "teacher_student_exam_view_details";
	}
	
	@GetMapping("/homework/viewdetails/{studentHomeworkId}")
	public String studentHomeworkViewDetails(Model model, @PathVariable Long studentHomeworkId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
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
				"serveTeacherFile", student.getSchoolId(), teacherId, teacherFile.getOriginalFilename(),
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
		
		return "teacher_student_homework_view_details";
	}

	/**
	 * Fetch Homework Management Data List
	 * 
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/homeworkManagementDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody HomeworkManagementDto fetchHomeworkManagementDatalist(HttpSession session) throws NotFoundException {
		
		HomeworkManagementDto homeworkManagementDto = new HomeworkManagementDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		List<HomeworkDto> homeworkList = new ArrayList<HomeworkDto>();
		homeworkList = homeworkService.findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (HomeworkDto hw : homeworkList) {
			SubjectDto subject = subjectService.findBySubjectId(hw.getSubjectId());
			hw.setSubjectName(subject.getSubjectName());
		}
		
		homeworkManagementDto.setTeacherDto(teacher);
		homeworkManagementDto.setHomeworkList(homeworkList);
		
		return homeworkManagementDto;
	}
	
	/**
	 * Teacher Homework Template Management
	 * 
	 * @param model
	 * @param teacherId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/homework")
	public String teacherHomeworkManagement(Model model, HttpSession session) throws NotFoundException {
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = teacherService.findByTeacherId(teacherId);
		model.addAttribute("teacher", teacher);
		return "teacher_homework_template_management";
	}
	
	/**
	 * Fetch Homework Assignment Data List
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/homeworkAssignmentDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody HomeworkAssignmentDto fetchHomeworkAssignmentDatalist(HttpSession session) throws NotFoundException {
		
		HomeworkAssignmentDto homeworkAssignmentDto = new HomeworkAssignmentDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));

		List<StudentHomeworkDto> homeworkAssignmentList = new ArrayList<StudentHomeworkDto>();
		
		List<HomeworkDto> homeworkList = new ArrayList<HomeworkDto>();
		homeworkList = homeworkService.findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (HomeworkDto hw : homeworkList) {
			List<StudentHomeworkDto> studentHomeworkList = new ArrayList<StudentHomeworkDto>();
			studentHomeworkList = studentHomeworkService.findByHomeworkIdAndSchoolYearId(hw.getHomeworkId(), schoolYearId);
			SubjectDto subject = subjectService.findBySubjectId(hw.getSubjectId());
			
			List<StudentHomeworkDto> tempHomeworkList = new ArrayList<StudentHomeworkDto>();
			
			for (StudentHomeworkDto shw : studentHomeworkList) {
				if (shw.getStudentId().intValue() > 0 && shw.getAssignmentType().equalsIgnoreCase("S")) {
					continue;
				}
				
				SectionDto section = sectionService.findBySectionId(shw.getSectionId());
				shw.setHomeworkTitle(hw.getHomeworkTitle());
				shw.setSubjectName(subject.getSubjectName());
				
				if (shw.getAssignmentType().equalsIgnoreCase("I")) {
					shw.setAssignmentTypeName("Individual");
					StudentDto student = studentService.findByStudentId(shw.getStudentId());
					shw.setAssignedTo(student.getFullName() + " (" + section.getSectionName() + ")");
				} else {
					shw.setAssignmentTypeName("Section");
					shw.setAssignedTo(section.getSectionName());
				}
				tempHomeworkList.add(shw);
			}
			
			homeworkAssignmentList.addAll(tempHomeworkList);
		}
		homeworkAssignmentDto.setTeacherDto(teacher);
		homeworkAssignmentDto.setHomeworkAssignmentList(homeworkAssignmentList);
		return homeworkAssignmentDto;
	}
	
	/**
	 * Teacher Homework Assignment Management
	 * 
	 * @param model
	 * @param teacherId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/homework/assignment")
	public String teacherHomeworkAssignment(Model model, HttpSession session) throws NotFoundException {
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = teacherService.findByTeacherId(teacherId);
		model.addAttribute("teacher", teacher);
		return "teacher_homework_assignment_management";
	}
	
	@RequestMapping(path = "/deleteprojectassignment/{sectionId}/{projectId}/{assignmentType}/{schoolYearId}/{studentId}", method = { RequestMethod.GET, RequestMethod.POST }, 
	        produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UXMessage> deleteProjectAssignment(Model model, 
			@PathVariable long sectionId, 
			@PathVariable long projectId, 
			@PathVariable String assignmentType, 
			@PathVariable long schoolYearId, 
	        @PathVariable long studentId, 
			HttpServletRequest req, HttpSession session) throws JsonProcessingException {
		
		if("S".equalsIgnoreCase(assignmentType)) {
			studentProjectService.deleteStudentProjectAssignment(sectionId, projectId, assignmentType, schoolYearId);
		} else {
			studentProjectService.deleteStudentProjectAssignmentByStudent(sectionId, projectId, assignmentType, schoolYearId, studentId);
		}
		return ResponseEntity.ok(new UXMessage("SUCCESS",""));
	}
	
	@RequestMapping(path = "/deletehomeworkassignment/{sectionId}/{homeworkId}/{assignmentType}/{schoolYearId}/{studentId}", method = { RequestMethod.GET, RequestMethod.POST }, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UXMessage> deleteHomeworkAssignment(Model model, 
			@PathVariable Long sectionId, 
			@PathVariable Long homeworkId, 
			@PathVariable String assignmentType, 
			@PathVariable Long schoolYearId, @PathVariable Long studentId, 
			HttpServletRequest req, HttpSession session) throws JsonProcessingException {	
				
		if("S".equalsIgnoreCase(assignmentType)) {
			studentHomeworkService.deleteStudentHomeWorkAssignment(sectionId, homeworkId, assignmentType, schoolYearId);
		} else {
			studentHomeworkService.deleteStudentHomeWorkAssignmentByStudent(sectionId, homeworkId, assignmentType, schoolYearId, studentId);
		}
		
		
		return ResponseEntity.ok(new UXMessage("SUCCESS",""));
		
	}
	
	
	
	/**
	 * Teacher Create Homework Form
	 * 
	 * @param model
	 * @param teacherId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/createhomework")
	public String createHomeworkForm(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			if (!subjectList.contains(subject)) {
				subjectList.add(subject);
			}
		}
		
		HomeworkDto hwDto = new HomeworkDto();
		
		List<TeacherFileDto> fileDtoList = new ArrayList<TeacherFileDto>();
		
		hwDto.setTeacherFileDtoList(fileDtoList);
		
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("homeworkDto", hwDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_homework";
	}
	
	
	
	/**
	 * Create Homework
	 * 
	 * @param homeworkDto
	 * @param errors
	 * @param session
	 * @param model
	 * @return
	 */
	@PostMapping("/createhomework")
	public String createHomework(@Valid HomeworkDto homeworkDto, Errors errors, HttpSession session, Model model) {
		
		log.debug(String.format("Homework submitted: %s", homeworkDto));
		
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "teacher_create_homework";
		}
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		homeworkDto.setSchoolId(actor.getSchoolId());
		homeworkDto.setTeacherId(actor.getActorId());
		
		List<HomeworkAttachment> existingHmaList =  new ArrayList<HomeworkAttachment>();
				
		if (homeworkDto.getHomeworkId() != null) {
			existingHmaList = homeworkAttachmentRepository.findByHomeworkId(homeworkDto.getHomeworkId());
		}
		List<HomeworkAttachment> hmaList = new ArrayList<HomeworkAttachment>();
		try {
			HomeworkDto hwDto = homeworkService.save(homeworkDto);
			for (TeacherFileDto tfd : homeworkDto.getTeacherFileDtoList()) {
				if (tfd.getTeacherfileId() == 0) {
					continue;
				}
				HomeworkAttachment hma = new HomeworkAttachment(hwDto.getHomeworkId(), tfd.getTeacherfileId());
				HomeworkAttachment hmaFromDb = homeworkAttachmentRepository.findByHomeworkIdAndTeacherFileId(hwDto.getHomeworkId(), tfd.getTeacherfileId());
				if (hmaFromDb != null) {
					hma.setHomeworkAttachmentId(hmaFromDb.getHomeworkAttachmentId());
				}
				hmaList.add(hma);
			}
			existingHmaList.removeAll(hmaList);
			homeworkAttachmentRepository.deleteAll(existingHmaList);
			homeworkAttachmentRepository.saveAll(hmaList);
			model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (Exception e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
		}
		
		return "teacher_create_homework";
	}
	/**
	 * Teacher Edit Homework
	 * 
	 * @param model
	 * @param teacherId
	 * @param homeworkId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/edithomework/{homeworkId}")
	public String editHomework(Model model, @PathVariable Long homeworkId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		HomeworkDto homeworkDto = new HomeworkDto();
		homeworkDto = homeworkService.findByHomeworkId(homeworkId);
		List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
		
		List<HomeworkAttachment> hwaList = homeworkAttachmentRepository.findByHomeworkId(homeworkId);
		for (HomeworkAttachment hwa : hwaList) {
			TeacherFile tf = teacherFileRepository.findByTeacherfileId(hwa.getTeacherFileId());
			System.out.println("Teacher File fetched: " + tf);
			
			TeacherFileDto tfDto = new TeacherFileDto();
			tfDto.setOriginalFilename(tf.getOriginalFilename());
			tfDto.setSchoolId(tf.getSchoolId());
			tfDto.setSubjectId(tf.getSubjectId());
			tfDto.setTeacherfileId(tf.getTeacherfileId());
			tfDto.setType(tf.getType());
			tfDto.setTeacherId(tf.getTeacherId());
			teacherFileDtoList.add(tfDto);
		}
		
		homeworkDto.setTeacherFileDtoList(teacherFileDtoList);
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			subjectList.add(subject);
		}
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("homeworkDto", homeworkDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_homework";
	}
	
	/**
	 * Teacher Assign Homework
	 * 
	 * @param model
	 * @param homeworkId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/assignhomework/{homeworkId}")
	public String teacherAssignHomework(Model model, @PathVariable Long homeworkId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		// long schoolId = actor.getSchoolId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		List<StudentHomeworkDto> studentHomeworkList = new ArrayList<StudentHomeworkDto>();
				
		List<SectionDto> sectionList = new ArrayList<SectionDto>();		
		List<StudentDto> studentList = new ArrayList<StudentDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		Map<Long,SectionDto> sectionMap = new HashMap<Long, SectionDto>();
		Map<Long,StudentDto> studentMap = new HashMap<Long, StudentDto>();
		
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SectionDto section = sectionService.findBySectionId(ts.getSectionId());
			
			if(!sectionMap.containsKey(section.getSectionId())) {
				sectionList.add(section);
				sectionMap.put(section.getSectionId(), section);
				
				List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
				
				for(StudentSectionDto ssDTO : studentSectionList) {
					if(!studentMap.containsKey(ssDTO.getStudentId())) {
						StudentDto student = studentService.findByStudentId(ssDTO.getStudentId());
						studentList.add(student);
					}					
				}
			}
			
			
		}
		
		AssignHomeworkForm ahf = new AssignHomeworkForm();
		ahf.setHomeworkId(homeworkId);
		ahf.setSectionList(sectionList);
		ahf.setStudentList(studentList);
		// TODO: Fetch only the sections that are assigned to the teacher. use TeacherSubject. After Demo.
		
		HomeworkDto hw = homeworkService.findByHomeworkId(homeworkId);
		hw.setSubjectName(subjectService.findBySubjectId(hw.getSubjectId()).getSubjectName());
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("homework", hw);
		model.addAttribute("assignHomeworkForm", ahf);
		model.addAttribute("studentHomeworkList", studentHomeworkList);
		
		return "teacher_assign_homework";
	}
	
	
	
	@GetMapping(value = {"/viewHomeworkAssignmentDto/{homeworkId}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody HomeworkAssignmentDto fetchViewHomeworkAssignmentDatalist(@PathVariable Long homeworkId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		HomeworkAssignmentDto homeworkAssignmentDto = new HomeworkAssignmentDto();
		
		List<StudentHomeworkDto> homeworkList = new ArrayList<StudentHomeworkDto>();
		List<StudentHomeworkDto> finalHomeworkList = new ArrayList<StudentHomeworkDto>();
		homeworkList = studentHomeworkService.findByHomeworkIdAndSchoolYearId(homeworkId, schoolYearId);
		
		for (StudentHomeworkDto shw : homeworkList) {
			if (shw.getStudentId().intValue() > 0 && shw.getAssignmentType().equalsIgnoreCase("S")) {
				continue;
			}
			
			SectionDto section = sectionService.findBySectionId(shw.getSectionId());
			
			if (shw.getAssignmentType().equalsIgnoreCase("I")) {
				shw.setAssignmentTypeName("Individual");
				StudentDto student = studentService.findByStudentId(shw.getStudentId());
				shw.setAssignedTo(student.getFirstName() + " " + student.getLastName() + " (" + section.getSectionName() + ")");
			} else {
				shw.setAssignmentTypeName("Section");
				shw.setAssignedTo(section.getSectionName());
			}
			
			if (shw.getSubmissionDate() == null) {
				shw.setSubmissionDate("Not Yet Submitted");
			}
			
			finalHomeworkList.add(shw);
		}
				
		homeworkAssignmentDto.setHomeworkAssignmentList(finalHomeworkList);
		return homeworkAssignmentDto;
		
	}
	
	
	/**
	 * Teacher View Homework Assignments
	 * 
	 * @param model
	 * @param teacherId
	 * @param homeworkId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/viewhomeworkassignments/{homeworkId}")
	public String teacherViewHomeworkAssignments(Model model, @PathVariable Long homeworkId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		// Where to obtain this?
		// long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		HomeworkDto homework = homeworkService.findByHomeworkId(homeworkId);
		
		SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
		homework.setSubjectName(subject.getSubjectName());
		
		
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("homework", homework);
		model.addAttribute("homeworkId", homeworkId);
//		model.addAttribute("homeworkList", finalHomeworkList);
		
		return "teacher_view_homework_assignment";
	}
	
	/**
	 * Teacher Homework Individual Details
	 * 
	 * @param model
	 * @param teacherId
	 * @param studentHomeworkId
	 * @param session
	 * @return teacher_homework_section_details
	 * @throws NotFoundException
	 */
	@GetMapping("/homeworkindividualdetails/{studentHomeworkId}")
	public String teacherHomeworkIndividualDetails(Model model, @PathVariable Long studentHomeworkId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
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
		
		for (HomeworkAttachment hwa : hwaList) {			
			teacherFileIds.add(hwa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", student.getSchoolId(), teacherId, teacherFile.getOriginalFilename(),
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
		
		model.addAttribute("uxmessage", new UXMessage("", ""));
		model.addAttribute("teacher", teacher);
		model.addAttribute("homework", homework);
		model.addAttribute("studentHomework", studentHomework);
		
		return "teacher_homework_individual_details";
	}
	
	@GetMapping("/homeworksectiondetails/{studentHomeworkId}")
	public String teacherHomeworkSectionDetails(Model model, @PathVariable Long studentHomeworkId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		Function<ImageFile, String> buildUrl = imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveProjectFile", actor.getSchoolId(), actor.getActorId(), studentHomeworkId, 
				imageFile.getOriginalFilename(),
				this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
				.build().normalize().toUriString();
		
		
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		StudentHomeworkDto studentSectionHomework = studentHomeworkService.findByStudentHomeworkId(studentHomeworkId);
		HomeworkDto homework = homeworkService.findByHomeworkId(studentSectionHomework.getHomeworkId());
		
		
		/** START GET TEACHER UPLOADS **/
		List<HomeworkAttachment> hwaList = homeworkAttachmentRepository.findByHomeworkId(homework.getHomeworkId());
				
		List<Long> teacherFileIds = new ArrayList<Long>();
		teacherFileIds.add(new Long(0));
		
		for (HomeworkAttachment hwa : hwaList) {			
			teacherFileIds.add(hwa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", actor.getSchoolId(), actor.getActorId(), teacherFile.getOriginalFilename(),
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
		
		SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
		studentSectionHomework.setSubjectName(subject.getSubjectName());
		
		SectionDto section = sectionService.findBySectionId(studentSectionHomework.getSectionId());
		studentSectionHomework.setSectionName(section.getSectionName());
		
		List<StudentHomeworkDto> studentHomeworkList = studentHomeworkService
				.findByHomeworkIdAndSectionIdAndSchoolYearId(studentSectionHomework.getHomeworkId(),
						studentSectionHomework.getSectionId(), schoolYearId);
		List<StudentHomeworkDto> finalStudentHomeworkList = new ArrayList<StudentHomeworkDto>();
		
		for (StudentHomeworkDto shw : studentHomeworkList) {
			if (shw.getStudentId().intValue() == 0) {
				continue;
			}
			
			HomeworkFileUploadDto homeworkFileUploadDto = new HomeworkFileUploadDto(null,
					actor.getSchoolId(),
					shw.getStudentId(),
					shw.getHomeworkId(),
					shw.getStudentHomeworkId());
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
									String.valueOf(actor.getSchoolId()),"/student/",
									String.valueOf(shw.getStudentId()),"/project/",
									String.valueOf(shw.getHomeworkId()),
									"/",imgf.getOriginalFilename(),"?filename=",
									imgf.getFilename()),
							""))
					.collect(Collectors.toList());
			
			if(initialPreview.isEmpty()) {
				shw.setHasAttachments(false);				
			} else {
				shw.setHasAttachments(true);
			}
			
			shw.setInitialPreview(initialPreview);
			shw.setInitialPreviewConfig(initialPreviewConfig);
			
			
			StudentDto student = studentService.findByStudentId(shw.getStudentId());
			shw.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			finalStudentHomeworkList.add(shw);
		}

		StudentHomeworkForm shf = new StudentHomeworkForm();
		shf.setStudentHomeworkList(finalStudentHomeworkList);
		shf.setStudentHomeworkId(studentHomeworkId);
		shf.setSubmissionDate(studentSectionHomework.getSubmissionDate());
		shf.setStudentHomeworkSectionObject(studentSectionHomework);
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("homework", homework);
		model.addAttribute("studentSectionHomework", studentSectionHomework);
		model.addAttribute("studentHomeworkList", finalStudentHomeworkList);
		model.addAttribute("studentHomeworkForm", shf);
		
		
		
		return "teacher_homework_section_details";
	}
	
	
	/**
	 * Fetch Homework Management Data List
	 * 
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/projectManagementDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ProjectManagementDto fetchProjectManagementDatalist(HttpSession session) throws NotFoundException {
		
		ProjectManagementDto dto = new ProjectManagementDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
				
		List<ProjectDto> projectList = new ArrayList<ProjectDto>();
		projectList = projectService.findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (ProjectDto proj : projectList) {
			SubjectDto subject = subjectService.findBySubjectId(proj.getSubjectId());
			proj.setSubjectName(subject.getSubjectName());
			
		}	
				
		dto.setTeacherDto(teacher);
		dto.setProjectList(projectList);
		
		return dto;
	}
	
	/**
	 * Teacher Project Template Management
	 * 
	 * @param model
	 * @param teacherId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/project")
	public String teacherProjectManagement(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);
		
		return "teacher_project_template_management";
	}
	
	/**
	 * Fetch Project Assignment Data List
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/projectAssignmentDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ProjectAssignmentDto fetchProjectAssignmentDatalist(HttpSession session) throws NotFoundException {
		
		ProjectAssignmentDto projectAssignmentDto = new ProjectAssignmentDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));

		List<StudentProjectDto> projectAssignmentList = new ArrayList<StudentProjectDto>();
		
		List<ProjectDto> projectList = new ArrayList<ProjectDto>();
		
		projectList = projectService.findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (ProjectDto p : projectList) {
			List<StudentProjectDto> studentProjectList = new ArrayList<StudentProjectDto>();
			studentProjectList = studentProjectService.findByProjectIdAndSchoolYearId(p.getProjectId(), schoolYearId);
			SubjectDto subject = subjectService.findBySubjectId(p.getSubjectId());
			
			List<StudentProjectDto> tempProjectList = new ArrayList<StudentProjectDto>();
			
			for (StudentProjectDto sp : studentProjectList) {
				if (sp.getStudentId().intValue() > 0 && sp.getAssignmentType().equalsIgnoreCase("S")) {
					continue;
				}
				
				SectionDto section = sectionService.findBySectionId(sp.getSectionId());
				sp.setProjectTitle(p.getProjectTitle());
				sp.setSubjectName(subject.getSubjectName());
				
				if (sp.getAssignmentType().equalsIgnoreCase("I")) {
					sp.setAssignmentTypeName("Individual");
					StudentDto student = studentService.findByStudentId(sp.getStudentId());
					sp.setAssignedTo(student.getFirstName() + " " + student.getLastName() + " (" + section.getSectionName() + ")");
				} else {
					sp.setAssignmentTypeName("Section");
					sp.setAssignedTo(section.getSectionName());
				}
				tempProjectList.add(sp);
			}
			
			projectAssignmentList.addAll(tempProjectList);
		}
		
		projectAssignmentDto.setTeacherDto(teacher);
		projectAssignmentDto.setProjectAssignmentList(projectAssignmentList);
		return projectAssignmentDto;
	}
	
	/**
	 * Teacher Project Assignment Management
	 * 
	 * @param model
	 * @param teacherId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/project/assignment")
	public String teacherProjectAssignment(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		// long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);		
		
		return "teacher_project_assignment_management";
	}
	
	/**
	 * Create Project
	 * 
	 * @param model
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/createproject")
	public String createProjectForm(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
//		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			if (!subjectList.contains(subject)) {
				subjectList.add(subject);
			}
		}
		
		ProjectDto prDto = new ProjectDto();
		List<TeacherFileDto> fileDtoList = new ArrayList<TeacherFileDto>();
		
		prDto.setTeacherFileDtoList(fileDtoList);
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("projectDto", prDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_project";
	}
	
	/**
	 * Create Project - this will be called upon create project form submission
	 * 
	 * @param projectDto
	 * @param errors
	 * @param session
	 * @param model
	 */
	@PostMapping("/createproject")
	public String createProject(@Valid ProjectDto projectDto, Errors errors, HttpSession session, Model model) {
		
		log.debug(String.format("Project submitted: %s", projectDto));
		
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "teacher_create_project";
		}
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		projectDto.setSchoolId(actor.getSchoolId());
		projectDto.setTeacherId(actor.getActorId());
		
		List<ProjectAttachment> existingProjList =  new ArrayList<ProjectAttachment>();
				
		if (projectDto.getProjectId() != null) {
			existingProjList = projectAttachmentRepository.findByProjectId(projectDto.getProjectId());
		}
		List<ProjectAttachment> projList = new ArrayList<ProjectAttachment>();
		try {
			ProjectDto prDto = projectService.save(projectDto);
			for (TeacherFileDto tfd : projectDto.getTeacherFileDtoList()) {
				if (tfd.getTeacherfileId() == 0) {
					continue;
				}
				ProjectAttachment pra = new ProjectAttachment(prDto.getProjectId(), tfd.getTeacherfileId());
				ProjectAttachment hmaFromDb = projectAttachmentRepository.findByProjectIdAndTeacherFileId(prDto.getProjectId(), tfd.getTeacherfileId());
				if (hmaFromDb != null) {
					pra.setProjectAttachmentId(hmaFromDb.getProjectAttachmentId());
				}
				projList.add(pra);
			}
			existingProjList.removeAll(projList);
			projectAttachmentRepository.deleteAll(existingProjList);
			projectAttachmentRepository.saveAll(projList);
			model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (Exception e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
		}
		
		return "teacher_create_project";
	}
	
	/**
	 * Teacher Assign Project
	 * 
	 * @param model
	 * @param projectId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/assignproject/{projectId}")
	public String teacherAssignProject(Model model, @PathVariable Long projectId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		// long schoolId = actor.getSchoolId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
//		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		List<StudentProjectDto> studentProjectList = new ArrayList<StudentProjectDto>();
		
		List<SectionDto> sectionList = new ArrayList<SectionDto>();
		List<StudentDto> studentList = new ArrayList<StudentDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SectionDto section = sectionService.findBySectionId(ts.getSectionId());
			
			// Check if section has been assigned already to the project
			List<StudentProjectDto> studentProjectsBySectionAll = studentProjectService.findByProjectIdAndSectionIdAndSchoolYearId(projectId, section.getSectionId(), actor.getActiveSchoolYearId());
			List<StudentProjectDto> studentEProjectsBySection = new ArrayList<StudentProjectDto>();
			for (StudentProjectDto spd : studentProjectsBySectionAll) {
				if (spd.getAssignmentType().equalsIgnoreCase("S")) {
					studentEProjectsBySection.add(spd);
				}
			}
				
			if (studentEProjectsBySection != null && studentEProjectsBySection.size() > 0) {
				// Do not add the section
			} else {
				if (!sectionList.contains(section)) {
					sectionList.add(section);
				}
			}
			
			List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
			
			for(StudentSectionDto ssDTO : studentSectionList) {
				
				// Check if the student has been assigned already to the project
				List<StudentProjectDto> studentProjectsByStudent = studentProjectService.findByProjectIdAndStudentIdAndSchoolYearId(projectId, ssDTO.getStudentId(), actor.getActiveSchoolYearId());
				
				if (studentProjectsByStudent != null && studentProjectsByStudent.size() > 0) {
					// Do not add the student
				} else {
					StudentDto student = studentService.findByStudentId(ssDTO.getStudentId());
					
					if (!studentList.contains(student)) {
						studentList.add(student);
					}
				}
			}
			
		}
		
		AssignProjectForm apf = new AssignProjectForm();
		apf.setProjectId(projectId);
		apf.setSectionList(sectionList);
		apf.setStudentList(studentList);
		
		ProjectDto hw = projectService.findByProjectId(projectId);
		hw.setSubjectName(subjectService.findBySubjectId(hw.getSubjectId()).getSubjectName());
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("project", hw);
		model.addAttribute("assignProjectForm", apf);
		model.addAttribute("studentProjectList", studentProjectList);
		
		return "teacher_assign_project";
	}
	
	/**
	 * Teacher Edit Project
	 * 
	 * @param model
	 * @param teacherId
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/editproject/{projectId}")
	public String editProject(Model model, @PathVariable Long projectId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
//		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		ProjectDto projectDto = new ProjectDto();
		projectDto = projectService.findByProjectId(projectId);
		List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
		
		List<ProjectAttachment> hwaList = projectAttachmentRepository.findByProjectId(projectId);
		for (ProjectAttachment hwa : hwaList) {
			TeacherFile tf = teacherFileRepository.findByTeacherfileId(hwa.getTeacherFileId());
			TeacherFileDto tfDto = new TeacherFileDto();
			tfDto.setOriginalFilename(tf.getOriginalFilename());
			tfDto.setSchoolId(tf.getSchoolId());
			tfDto.setSubjectId(tf.getSubjectId());
			tfDto.setTeacherfileId(tf.getTeacherfileId());
			tfDto.setType(tf.getType());
			tfDto.setTeacherId(tf.getTeacherId());
			teacherFileDtoList.add(tfDto);
		}
		
		projectDto.setTeacherFileDtoList(teacherFileDtoList);
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			subjectList.add(subject);
		}
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("projectDto", projectDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_project";
	}
	
	@GetMapping(value = {"/viewProjectAssignmentDto/{projectId}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ProjectAssignmentDto fetchViewProjectAssignmentDatalist(@PathVariable Long projectId, HttpSession session) throws NotFoundException {
				
		ProjectAssignmentDto projectAssignmentDto = new ProjectAssignmentDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long schoolYearId = actor.getActiveSchoolYearId();
				
		ProjectDto project = projectService.findByProjectId(projectId);
		SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
		
		List<StudentProjectDto> projectList = new ArrayList<StudentProjectDto>();
		List<StudentProjectDto> finalProjectList = new ArrayList<StudentProjectDto>();
		projectList = studentProjectService.findByProjectIdAndSchoolYearId(projectId, schoolYearId);
		
		for (StudentProjectDto sp : projectList) {
			if (sp.getStudentId().intValue() > 0 && sp.getAssignmentType().equalsIgnoreCase("S")) {
				continue;
			}
			
			SectionDto section = sectionService.findBySectionId(sp.getSectionId());
			sp.setSubjectName(subject.getSubjectName());
			sp.setProjectTitle(project.getProjectTitle());
			
			if (sp.getAssignmentType().equalsIgnoreCase("I")) {
				sp.setAssignmentTypeName("Individual");
				StudentDto student = studentService.findByStudentId(sp.getStudentId());
				sp.setAssignedTo(student.getFirstName() + " " + student.getLastName() + " (" + section.getSectionName() + ")");
			} else {
				sp.setAssignmentTypeName("Section");
				sp.setAssignedTo(section.getSectionName());
			}
			
			if (sp.getSubmissionDate() == null) {
				sp.setSubmissionDate(" ");
			}
			
			finalProjectList.add(sp);
		}
				
		projectAssignmentDto.setProjectAssignmentList(finalProjectList);
		return projectAssignmentDto;
		
	}
	
	/**
	 * Teacher View Project Assignments
	 * 
	 * @param model
	 * @param teacherId
	 * @param projectId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/viewprojectassignments/{projectId}")
	public String teacherViewProjectAssignments(Model model, @PathVariable Long projectId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		// long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		ProjectDto project = projectService.findByProjectId(projectId);		
		SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
		project.setSubjectName(subject.getSubjectName());
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("project", project);		
		model.addAttribute("projectId", projectId);
		
		return "teacher_view_project_assignment";
	}
	
	/**
	 * Teacher Project Individual Details
	 * 
	 * @param model
	 * @param studentProjectId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/projectindividualdetails/{studentProjectId}")
	public String teacherProjectIndividualDetails(Model model, @PathVariable Long studentProjectId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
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
				"serveTeacherFile", student.getSchoolId(), teacherId, teacherFile.getOriginalFilename(),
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
		
		model.addAttribute("uxmessage", new UXMessage("", ""));
		model.addAttribute("teacher", teacher);
		model.addAttribute("project", project);
		model.addAttribute("studentProject", studentProject);
		
		return "teacher_project_individual_details";
	}
	
	/**
	 * Teacher Project Section Details
	 * 
	 * @param model
	 * @param studentProjectId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/projectsectiondetails/{studentProjectId}")
	public String teacherProjectSectionDetails(Model model, @PathVariable Long studentProjectId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		Function<ImageFile, String> buildUrl = imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveProjectFile", actor.getSchoolId(), actor.getActorId(), studentProjectId, 
				imageFile.getOriginalFilename(),
				this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
				.build().normalize().toUriString();
		
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		StudentProjectDto studentSectionProject = studentProjectService.findByStudentProjectId(studentProjectId);
		ProjectDto project = projectService.findByProjectId(studentSectionProject.getProjectId());
		
		/** START GET TEACHER UPLOADS **/
		List<ProjectAttachment> paList = projectAttachmentRepository.findByProjectId(project.getProjectId());
				
		List<Long> teacherFileIds = new ArrayList<Long>();
		teacherFileIds.add(new Long(0));
		
		for (ProjectAttachment pa : paList) {			
			teacherFileIds.add(pa.getTeacherFileId());
		}
		
		Function<TeacherFile, String> buildUrlForTeacherFile = teacherFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
				"serveTeacherFile", actor.getSchoolId(), actor.getActorId(), teacherFile.getOriginalFilename(),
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
		
		
		
		SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
		studentSectionProject.setSubjectName(subject.getSubjectName());
		
		SectionDto section = sectionService.findBySectionId(studentSectionProject.getSectionId());
		studentSectionProject.setSectionName(section.getSectionName());
		
		List<StudentProjectDto> studentProjectList = studentProjectService
				.findByProjectIdAndSectionIdAndSchoolYearId(studentSectionProject.getProjectId(),
						studentSectionProject.getSectionId(), schoolYearId);
		List<StudentProjectDto> finalStudentProjectList = new ArrayList<StudentProjectDto>();
		
		for (StudentProjectDto shw : studentProjectList) {
			if (shw.getStudentId().intValue() == 0) {
				continue;
			}
			
			ProjectFileUploadDto projectFileUploadDto = new ProjectFileUploadDto(null,
					actor.getSchoolId(),
					shw.getStudentId(),
					shw.getProjectId(),
					shw.getStudentProjectId());
			Stream<ImageFile> imgs = storageService.loadAllProjectFiles(projectFileUploadDto);
			List<String> initialPreview = imgs
	    			.map(buildUrl)
	    			.map(str -> str.substring(str.indexOf("/spms")))
	    			.peek(log::debug)
	    			.collect(Collectors.toList());
			List<InitialPreviewConfig> initialPreviewConfig = storageService.loadAllProjectFiles(projectFileUploadDto)
					.map(imgf -> new InitialPreviewConfig(
							imgf.getType(),
							imgf.getFileFormat(),
							imgf.getOriginalFilename(),
							String.join("", req.getContextPath(),"/files/",
									String.valueOf(actor.getSchoolId()),"/student/",
									String.valueOf(shw.getStudentId()),"/project/",
									String.valueOf(shw.getProjectId()),
									"/",imgf.getOriginalFilename(),"?filename=",
									imgf.getFilename()),
							""))
					.collect(Collectors.toList());
			
			if(initialPreview.isEmpty()) {
				shw.setHasAttachments(false);				
			} else {
				shw.setHasAttachments(true);
			}
			
			shw.setInitialPreview(initialPreview);
			shw.setInitialPreviewConfig(initialPreviewConfig);
			
			StudentDto student = studentService.findByStudentId(shw.getStudentId());
			shw.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			finalStudentProjectList.add(shw);
		}

		StudentProjectForm spf = new StudentProjectForm();
		spf.setStudentProjectList(finalStudentProjectList);
		spf.setStudentProjectId(studentProjectId);
		spf.setSubmissionDate(studentSectionProject.getSubmissionDate());
		spf.setStudentProjectSectionObject(studentSectionProject);
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("project", project);
		model.addAttribute("studentSectionProject", studentSectionProject);
		model.addAttribute("studentProjectList", finalStudentProjectList);
		model.addAttribute("studentProjectForm", spf);
		
		return "teacher_project_section_details";
	}
	
	/**
	 * Fetch Exam Management Data List
	 * 
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/examManagementDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ExamManagementDto fetchExamManagementDatalist(HttpSession session) throws NotFoundException {
		
		ExamManagementDto dto = new ExamManagementDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
				
		List<ExamDto> examList = new ArrayList<ExamDto>();
		examList = examService. findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (ExamDto exam : examList) {
			SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
			exam.setSubjectName(subject.getSubjectName());
			
		}	
				
		dto.setTeacherDto(teacher);
		dto.setExamList(examList);
		
		return dto;
	}
	
	/**
	 * Teacher Exam Template Management
	 * 
	 * @param model
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/exam")
	public String teacherExamManagement(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);		
		
		return "teacher_exam_template_management";
	}
	
	/**
	 * Fetch Exam Assignment Data List
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping(value = {"/examAssignmentDto"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ExamAssignmentDto fetchExamAssignmentDatalist(HttpSession session) throws NotFoundException {
		
		ExamAssignmentDto examAssignmentDto = new ExamAssignmentDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));

		List<StudentExamDto> examAssignmentList = new ArrayList<StudentExamDto>();
		
		List<ExamDto> examList = new ArrayList<ExamDto>();
		
		examList = examService.findBySchoolIdAndTeacherId(teacher.getSchoolId(), teacherId);
		
		for (ExamDto e : examList) {
			List<StudentExamDto> studentExamList = new ArrayList<StudentExamDto>();
			studentExamList = studentExamService.findByExamIdAndSchoolYearId(e.getExamId(), schoolYearId);
			SubjectDto subject = subjectService.findBySubjectId(e.getSubjectId());
			
			List<StudentExamDto> tempExamList = new ArrayList<StudentExamDto>();
			
			for (StudentExamDto se : studentExamList) {
				if (se.getStudentId().intValue() > 0 && se.getAssignmentType().equalsIgnoreCase("S")) {
					continue;
				}
				
				SectionDto section = sectionService.findBySectionId(se.getSectionId());
				se.setExamTitle(e.getExamTitle());
				se.setSubjectName(subject.getSubjectName());
				
				if (se.getAssignmentType().equalsIgnoreCase("I")) {
					se.setAssignmentTypeName("Individual");
					StudentDto student = studentService.findByStudentId(se.getStudentId());
					se.setAssignedTo(student.getFirstName() + " " + student.getLastName() + " (" + section.getSectionName() + ")");
				} else {
					se.setAssignmentTypeName("Section");
					se.setAssignedTo(section.getSectionName());
				}
				tempExamList.add(se);
			}
			
			examAssignmentList.addAll(tempExamList);
		}
		
		examAssignmentDto.setTeacherDto(teacher);
		examAssignmentDto.setExamAssignmentList(examAssignmentList);
		return examAssignmentDto;
	}
	
	/**
	 * Teacher Exam Assignment Management
	 * 
	 * @param model
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/exam/assignment")
	public String teacherExamAssignment(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);
				
		return "teacher_exam_assignment_management";
	}
	
	@RequestMapping(path = "/deleteexamassignment/{sectionId}/{examId}/{assignmentType}/{schoolYearId}/{studentId}", method = { RequestMethod.GET, RequestMethod.POST }, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UXMessage> deleteExamAssignment(Model model, 
			@PathVariable Long sectionId, 
			@PathVariable Long examId, 
			@PathVariable String assignmentType, 
			@PathVariable Long schoolYearId, @PathVariable Long studentId, 
			HttpServletRequest req, HttpSession session) throws JsonProcessingException {
		
		
		UXMessage message = new UXMessage();
		
		message.setCode("SUCCESS");
		message.setMessage("ERROR");
		
		//place code to delete
		if("S".equalsIgnoreCase(assignmentType)) {
			studentExamService.deleteStudentExamAssignment(sectionId, examId, assignmentType, schoolYearId);
			studentAnswerService.deleteStudentAnswerBySection(sectionId, examId,  schoolYearId);
		} else {
			studentExamService.deleteStudentExamAssignmentByStudent(sectionId, examId, assignmentType, schoolYearId, studentId);
			studentAnswerService.deleteStudentAnswerByStudent(sectionId, examId,  schoolYearId, studentId);
		}
		return ResponseEntity.ok(message);
	}
	
	/**
	 * Create Exam
	 * 
	 * @param model
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/createexam")
	public String createExamForm(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
		ExamDto examDto = new ExamDto();
		List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			if (!subjectList.contains(subject)) {
				subjectList.add(subject);
			}
		}

		examDto.setQuestionList(questionList);
		
		List<TeacherFileDto> fileDtoList = new ArrayList<TeacherFileDto>();
		examDto.setTeacherFileDtoList(fileDtoList);
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("examDto", examDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_exam";
	}
	
	/**
	 * Create Exam - this will be called upon create exam form submission
	 * 
	 * @param examDto
	 * @param errors
	 * @param session
	 * @param model
	 */
	@PostMapping("/createexam")
	public String createExam(@Valid ExamDto examDto, Errors errors, HttpSession session, Model model) {
		
		log.debug(String.format("Exam submitted: %s", examDto));
		
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "teacher_create_exam";
		}
		
		// Temp - needs UI field
		examDto.setExamType("Exam");
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		examDto.setSchoolId(actor.getSchoolId());
		examDto.setTeacherId(actor.getActorId());
		
		List<ExamAttachment> existingProjList =  new ArrayList<ExamAttachment>();
				
		if (examDto.getExamId() != null) {
			existingProjList = examAttachmentRepository.findByExamId(examDto.getExamId());
		}
		List<ExamAttachment> examList = new ArrayList<ExamAttachment>();
		try {
			// Save exam data
			ExamDto exDto = examService.save(examDto);
			
			// Save exam attachments
			for (TeacherFileDto tfd : examDto.getTeacherFileDtoList()) {
				if (tfd.getTeacherfileId() == 0) {
					continue;
				}
				ExamAttachment exa = new ExamAttachment(exDto.getExamId(), tfd.getTeacherfileId());
				ExamAttachment examFromDb = examAttachmentRepository.findByExamIdAndTeacherFileId(exDto.getExamId(), tfd.getTeacherfileId());
				if (examFromDb != null) {
					exa.setExamAttachmentId(examFromDb.getExamAttachmentId());
				}
				examList.add(exa);
			}
			existingProjList.removeAll(examList);
			examAttachmentRepository.deleteAll(existingProjList);
			examAttachmentRepository.saveAll(examList);
			
			// Save exam questions and choices
			List<QuestionnaireDto> questionList = examDto.getQuestionList();
			List<ChoiceDto> choiceListAll = new ArrayList<ChoiceDto>();
			
			for (QuestionnaireDto questionDto : questionList) {
				questionDto.setExamId(exDto.getExamId());
				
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
			
			model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (Exception e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
		}
		
		return "teacher_create_exam";
	}
	
	/**
	 * Teacher Create/Edit Exam
	 * 
	 * @param model
	 * @param examId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/editexam/{examId}")
	public String editExam(Model model, @PathVariable Long examId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
//		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		ExamDto examDto = new ExamDto();
		examDto = examService.findByExamId(examId);
		List<TeacherFileDto> teacherFileDtoList = new ArrayList<TeacherFileDto>();
		
		List<ExamAttachment> exaList = examAttachmentRepository.findByExamId(examId);
		for (ExamAttachment hwa : exaList) {
			TeacherFile tf = teacherFileRepository.findByTeacherfileId(hwa.getTeacherFileId());
			TeacherFileDto tfDto = new TeacherFileDto();
			tfDto.setOriginalFilename(tf.getOriginalFilename());
			tfDto.setSchoolId(tf.getSchoolId());
			tfDto.setSubjectId(tf.getSubjectId());
			tfDto.setTeacherfileId(tf.getTeacherfileId());
			tfDto.setType(tf.getType());
			tfDto.setTeacherId(tf.getTeacherId());
			teacherFileDtoList.add(tfDto);
		}
		
		examDto.setTeacherFileDtoList(teacherFileDtoList);
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			subjectList.add(subject);
		}
		
		List<QuestionnaireDto> questionList = questionnaireService.findAllByExamId(examId);
		
		for (QuestionnaireDto question : questionList) {
			List<ChoiceDto> choiceList = choiceService.findAllByQuestionnaireId(question.getQuestionnaireId());
			String answer = question.getAnswer();
			
			for (ChoiceDto choice: choiceList) {
				if (choice.getChoiceValue().equalsIgnoreCase(answer)) {
					choice.setChecked("yes");
				} else {
					choice.setChecked("no");
				}
			}
			
			question.setChoiceList(choiceList);
		}
		
		examDto.setQuestionList(questionList);
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("examDto", examDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_exam";
	}
	
	/**
	 * Teacher Assign Exam
	 * 
	 * @param model
	 * @param examId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/assignexam/{examId}")
	public String assignExam(Model model, @PathVariable Long examId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		long teacherId = actor.getActorId();
		// long schoolId = actor.getSchoolId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		List<SectionDto> sectionList = new ArrayList<SectionDto>();
		List<StudentDto> studentList = new ArrayList<StudentDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SectionDto section = sectionService.findBySectionId(ts.getSectionId());
			
			// Check if section has been assigned already to the exam
			List<StudentExamDto> studentExamsBySectionAll = studentExamService.findByExamIdAndSectionIdAndSchoolYearId(examId, section.getSectionId(), actor.getActiveSchoolYearId());
			List<StudentExamDto> studentExamsBySection = new ArrayList<StudentExamDto>();
			for (StudentExamDto sed : studentExamsBySectionAll) {
				if (sed.getAssignmentType().equalsIgnoreCase("S")) {
					studentExamsBySection.add(sed);
				}
			}
				
			if (studentExamsBySection != null && studentExamsBySection.size() > 0) {
				// Do not add the student
			} else {
				if (!sectionList.contains(section)) {
					sectionList.add(section);
				}
			}
			
			List<StudentSectionDto> studentSectionList = studentSectionService.findBySectionId(section.getSectionId());
			
			for(StudentSectionDto ssDTO : studentSectionList) {
				
				// Check if the student has been assigned already to the exam
				List<StudentExamDto> studentExamsByStudent = studentExamService.findByExamIdAndStudentIdAndSchoolYearId(examId, ssDTO.getStudentId(), actor.getActiveSchoolYearId());
				
				if (studentExamsByStudent != null && studentExamsByStudent.size() > 0) {
					// Do not add the student
				} else {
					StudentDto student = studentService.findByStudentId(ssDTO.getStudentId());
					
					if (!studentList.contains(student)) {
						studentList.add(student);
					}
				}
				
			}
			
		}
		
		AssignExamForm apf = new AssignExamForm();
		apf.setExamId(examId);
		apf.setSectionList(sectionList);
		apf.setStudentList(studentList);
		
		ExamDto hw = examService.findByExamId(examId);
		hw.setSubjectName(subjectService.findBySubjectId(hw.getSubjectId()).getSubjectName());
		
		List<QuestionnaireDto> questions = questionnaireService.findAllByExamId(examId);
		apf.setHighestScore(questions.size());
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("exam", hw);
		model.addAttribute("assignExamForm", apf);
		
		return "teacher_assign_exam";
	}
	
	@GetMapping(value = {"/viewExamAssignmentDto/{examId}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ExamAssignmentDto fetchViewExamAssignmentDatalist(@PathVariable Long examId, HttpSession session) throws NotFoundException {
				
		ExamAssignmentDto examAssignmentDto = new ExamAssignmentDto();
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long schoolYearId = actor.getActiveSchoolYearId();
				
		ExamDto project = examService.findByExamId(examId);
		SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
		
		List<StudentExamDto> examList = new ArrayList<StudentExamDto>();
		List<StudentExamDto> finalExamList = new ArrayList<StudentExamDto>();
		examList = studentExamService.findByExamIdAndSchoolYearId(examId, schoolYearId);
		
		for (StudentExamDto se : examList) {
			if (se.getStudentId().intValue() > 0 && se.getAssignmentType().equalsIgnoreCase("S")) {
				continue;
			}
			
			SectionDto section = sectionService.findBySectionId(se.getSectionId());
			se.setSubjectName(subject.getSubjectName());
			se.setExamTitle(project.getExamTitle());
			
			if (se.getAssignmentType().equalsIgnoreCase("I")) {
				se.setAssignmentTypeName("Individual");
				StudentDto student = studentService.findByStudentId(se.getStudentId());
				se.setAssignedTo(student.getFirstName() + " " + student.getLastName() + " (" + section.getSectionName() + ")");
			} else {
				se.setAssignmentTypeName("Section");
				se.setAssignedTo(section.getSectionName());
			}
			
			if (se.getExamDate() == null) {
				se.setExamDate(" ");
			}
			
			finalExamList.add(se);
		}
				
		examAssignmentDto.setExamAssignmentList(finalExamList);
		return examAssignmentDto;
		
	}
	
	/**
	 * View Exam Assignments
	 * 
	 * @param model
	 * @param examId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/viewexamassignments/{examId}")
	public String teacherViewExamAssignments(Model model, @PathVariable Long examId, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		// long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		ExamDto exam = examService.findByExamId(examId);
		SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
		exam.setSubjectName(subject.getSubjectName());		
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("exam", exam);		
		model.addAttribute("examId", examId);
		
		return "teacher_view_exam_assignment";
	}
	
	/**
	 * Teacher Exam Individual Details
	 * 
	 * @param model
	 * @param studentExamId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/examindividualdetails/{studentExamId}")
	public String examIndividualDetails(Model model, @PathVariable Long studentExamId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		StudentExamDto studentExam = studentExamService.findByStudentExamId(studentExamId);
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
		System.out.println("QUESTIONNAIRE SIZE: " + questionList.size());
		if (questionList.size() > 0) {
			studentExam.setHasQuestions(true);
		} else {
			studentExam.setHasQuestions(false);
		}
		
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
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("exam", exam);
		model.addAttribute("studentExam", studentExam);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_exam_individual_details";
	}
	
	/**
	 * Teacher Exam Section Details
	 * 
	 * @param model
	 * @param studentExamId
	 * @param session
	 * @return
	 * @throws NotFoundException
	 */
	@GetMapping("/examsectiondetails/{studentExamId}")
	public String examSectionDetails(Model model, @PathVariable Long studentExamId, HttpServletRequest req, HttpSession session) throws NotFoundException, JsonProcessingException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		// long schoolId = actor.getSchoolId();
		long teacherId = actor.getActorId();
		long schoolYearId = actor.getActiveSchoolYearId();
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(teacherId);
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		
		StudentExamDto studentSectionExam = studentExamService.findByStudentExamId(studentExamId);
		ExamDto exam = examService.findByExamId(studentSectionExam.getExamId());
		
		String oldstring = studentSectionExam.getExamDate();
		LocalDateTime datetime = LocalDateTime.parse(oldstring, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		String dateTimeFormatted = datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
		studentSectionExam.setExamDate(dateTimeFormatted);
		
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
		
		SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
		studentSectionExam.setSubjectName(subject.getSubjectName());
		
		SectionDto section = sectionService.findBySectionId(studentSectionExam.getSectionId());
		studentSectionExam.setSectionName(section.getSectionName());
		
		List<StudentExamDto> studentExamList = studentExamService
				.findByExamIdAndSectionIdAndSchoolYearId(studentSectionExam.getExamId(),
						studentSectionExam.getSectionId(), schoolYearId);
		List<StudentExamDto> finalStudentExamList = new ArrayList<StudentExamDto>();
		
		List<QuestionnaireDto> questionList = new ArrayList<QuestionnaireDto>();
		questionList = questionnaireService.findAllByExamId(exam.getExamId());
		
		for (StudentExamDto shw : studentExamList) {
			if (shw.getStudentId().intValue() == 0) {
				continue;
			}
			
			StudentDto student = studentService.findByStudentId(shw.getStudentId());
			shw.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			if (questionList.size() > 0) {
				shw.setHasQuestions(true);
			} else {
				shw.setHasQuestions(false);
			}
			
			finalStudentExamList.add(shw);
		}

		StudentExamForm sef = new StudentExamForm();
		sef.setStudentExamId(studentExamId);
		sef.setStudentExamList(finalStudentExamList);
		sef.setExamDate(studentSectionExam.getExamDate());
		sef.setStudentExamSectionObject(studentSectionExam);
		
		model.addAttribute("teacher", teacher);
		model.addAttribute("exam", exam);
		model.addAttribute("studentSectionExam", studentSectionExam);
		model.addAttribute("studentExamList", finalStudentExamList);
		model.addAttribute("studentExamForm", sef);
		
		return "teacher_exam_section_details";
	}
//	@GetMapping("/changepassword/{teacherId}")
//	public String teacherChangePassword(Model model, @PathVariable Long teacherId) throws NotFoundException {
//		
//		TeacherDto teacher = new TeacherDto();
//		teacher = teacherService.findByTeacherId(teacherId);
//		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
//		model.addAttribute("teacher", teacher);
//		
//		return "teacher_change_password";
//	}
	
	@GetMapping("/datalist")
	public ResponseEntity<FlexDatalistResult> flexDatalistForTeachers(HttpSession session) {
	    Actor teacherActor = (Actor) session.getAttribute("actorObj");
	    // long actorId = teacherActor.getActorId();
	    long schoolId = teacherActor.getSchoolId();
	    List<Actor> actorsResult = new ArrayList<>();
	    List<AdminUserDto> admins = adminUserService.findAllBySchoolId(schoolId);
        List<Actor> adminActors = admins.stream()
                .map(p -> new Actor(p.getAdminUserId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Admin", 
                        teacherActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(adminActors);
        List<TeacherDto> teachers = teacherService.findAllBySchoolId(schoolId);
        List<Actor> teacherActors = teachers.stream()
                .map(p -> new Actor(p.getTeacherId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Teacher", 
                        teacherActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(teacherActors);
        List<StudentDto> students = studentService.findAllBySchoolId(schoolId);
        List<Actor> studentActors = students.stream()
                .map(p -> new Actor(p.getStudentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Student", 
                        teacherActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(studentActors);
        List<ParentDto> parents = parentService.findAllBySchoolId(schoolId);
        List<Actor> parentActors = parents.stream()
                .map(p -> new Actor(p.getParentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Parent", 
                        teacherActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(parentActors);
	    return ResponseEntity.ok().body(new FlexDatalistResult(actorsResult));
	}
	
	@GetMapping(value = {"/teacherFileList"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<TeacherFileDto> allTeacherFileById(HttpSession session) throws NotFoundException, ParseException {
		
		Actor teacherActor = (Actor) session.getAttribute("actorObj");
		Long teacherId = teacherActor.getActorId();
		
		TeacherFileUploadDto dto = new TeacherFileUploadDto(null, teacherActor.getSchoolId(), teacherId, 0);
		Stream<TeacherFile> imgs = storageService.loadAllTeacherFiles(dto);
        
        List<TeacherFile> list = imgs.collect(Collectors.toList());
        List<TeacherFileDto> teacherFileList = new ArrayList<TeacherFileDto>();
        List<SubjectDto> subjectList = subjectService.findAllBySchoolId(teacherActor.getSchoolId());
        Map<Long, SubjectDto> map = new HashMap<Long, SubjectDto>();
        
        for(SubjectDto subject : subjectList) {
        	map.put(subject.getSubjectId(), subject);
        }
        
        for(TeacherFile file : list) {
        	TeacherFileDto tfDto = new TeacherFileDto();
        	
        	tfDto.setTeacherfileId(file.getTeacherfileId());
        	tfDto.setFileFormat(file.getFileFormat());
        	tfDto.setFilename(file.getFilename());
        	tfDto.setOriginalFilename(file.getOriginalFilename());
        	tfDto.setSubjectId(file.getSubjectId());
        	tfDto.setSubjectName(map.get(file.getSubjectId()).getSubjectName());
        	
        	String jsonRsp = "{teacherfileId: \"" + file.getTeacherfileId() 			
			+ "\", subjectId: \"" + file.getSubjectId() 
			+ "\", subjectName: \"" + tfDto.getSubjectName()
			+ "\", fileFormat: \"" + file.getFileFormat() 
			+ "\", filename: \"" + file.getFilename() 
			+ "\", originalFilename: \"" + file.getOriginalFilename()
			+ "\"}";
        	
        	if("image".equals(file.getType())) {
        		tfDto.setType("Image");
        	} else if("pdf".equals(file.getType())) {
        		tfDto.setType("PDF");
        	} else if("application/msword".equals(file.getFileFormat())) {
        		tfDto.setType("MS Word");
        	} else if("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(file.getFileFormat())) {
        		tfDto.setType("MS Excel");
        	} else if("application/vnd.openxmlformats-officedocument.presentationml.presentation".equals(file.getFileFormat())) {
        		tfDto.setType("MS Powerpoint");
        	} else {
        		tfDto.setType("Others");
        	}      	
        	
        	tfDto.setJsonObj(jsonRsp);
        	        	
        	teacherFileList.add(tfDto);
        }
				
		return teacherFileList;
	}
	
	
	@GetMapping("/createTeacherFile")
	public String createTeacherFileForm(Model model, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		TeacherDto teacher = new TeacherDto();
		teacher = teacherService.findByTeacherId(actor.getActorId());
		teacher.setPhotoUrl(SchoolUtil.getProfileImage(this.imgRootLocation, teacher.getSchoolId(), "teacher", teacher.getTeacherId()));
		model.addAttribute("teacher", teacher);
		
		List<SubjectDto> subjectList = new ArrayList<SubjectDto>();
		List<TeacherSubjectDto> teacherSubjectList = teacherSubjectService.findByTeacherId(actor.getActorId());
		
		
		for (TeacherSubjectDto ts: teacherSubjectList) {
			SubjectDto subject = subjectService.findBySubjectId(ts.getSubjectId());
			if (!subjectList.contains(subject)) {
				subjectList.add(subject);
			}
		}
		
		model.addAttribute("initialPreview", new ArrayList<String>());
		model.addAttribute("initialPreviewConfig", "");
		model.addAttribute("subjectList", subjectList);
		model.addAttribute("teacherFileDto", new TeacherFileDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		
		return "teacher_create_teacherfile";
	}
	
	
	@GetMapping(value = {"/library"})
    public String teacherFileLibrary(HttpSession session, Model model) {
		Actor teacherActor = (Actor) session.getAttribute("actorObj");
        long teacherId = teacherActor.getActorId();
        TeacherFileUploadDto dto = new TeacherFileUploadDto(null, teacherActor.getSchoolId(), teacherId, 0);
        
        Stream<TeacherFile> imgs = storageService.loadAllTeacherFiles(dto);
        
        List<TeacherFile> list = imgs.collect(Collectors.toList());
        
        TeacherFileSummaryDto summary = new TeacherFileSummaryDto();
        int pdf = 0;
        int img = 0;
        int word = 0;
        int excel = 0;
        int ppt = 0;
        int video = 0;
        int others = 0;
        
        
        for(TeacherFile tf : list) {
        	if("image".equals(tf.getType())) {
        		img++;
        	} else if("pdf".equals(tf.getType())) {
        		pdf++;
        	} else if("application/msword".equals(tf.getFileFormat())) {
        		word++;
        	} else if("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(tf.getFileFormat())) {
        		excel++;
        	} else if("application/vnd.openxmlformats-officedocument.presentationml.presentation".equals(tf.getFileFormat())) {
        		ppt++;
        	} else {
        		others++;
        	}
        }
        
        summary.setTotalImg(img);
        summary.setTotalPdf(pdf);
        summary.setTotalWord(word);
        summary.setTotalExcel(excel);
        summary.setTotalPowerpoint(ppt);
        summary.setTotalVideo(video);
        summary.setTotalOthers(others);
        summary.setTotalAllFiles(img + pdf + word + excel + ppt + video + others);
        
        model.addAttribute("summary", summary);
        model.addAttribute("teacherFileList", list);
        
        return "teacher_library";
    }
		
	@GetMapping(value = {"/profile"})
    public String teacherProfile(HttpSession session, Model model) {
        try {
            Actor teacherActor = (Actor) session.getAttribute("actorObj");
            long teacherId = teacherActor.getActorId();
            TeacherProfileDto teacherProfileDto = toTeacherProfileDto(teacherService.findByTeacherId(teacherId));
            model.addAttribute("teacherProfileDto", teacherProfileDto);
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return "teacher_profile";
    }
    
    @PostMapping(value = {"/profile"})
    public String saveTeacherProfile(@Valid TeacherProfileDto teacherProfileDto, Errors errors, HttpSession session) {

        Actor teacherActor = (Actor) session.getAttribute("actorObj");
        long teacherId = teacherActor.getActorId();
        if (errors.hasErrors()) {
            log.debug(String.format("Validation errors: %s", errors));
            return "teacher_profile";
        }
        
        try {
            TeacherDto fetchTeacherDto = teacherService.findByTeacherId(teacherId);
            fetchTeacherDto.setAddress(teacherProfileDto.getAddress());
            fetchTeacherDto.setMobile(teacherProfileDto.getMobile());
            fetchTeacherDto.setLandline(teacherProfileDto.getLandline());
            fetchTeacherDto.setEmail(teacherProfileDto.getEmail());            
            
            // TODO Are these two really editable?
            fetchTeacherDto.setBirthDate(teacherProfileDto.getBirthDate());
            fetchTeacherDto.setGender(teacherProfileDto.getGender());
            
            teacherService.save(fetchTeacherDto);
            
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return "redirect:/teachers/profile";
    }
    
    private TeacherProfileDto toTeacherProfileDto(TeacherDto teacherDto) {
    	return new TeacherProfileDto(
    			teacherDto.getTeacherId(),
    			teacherDto.getSchoolId(),
    			teacherDto.getFirstName(),
    			teacherDto.getLastName(),
    			teacherDto.getEmployeeIdNo(),
    			teacherDto.getUsername(),
    			teacherDto.getAddress(),
    			teacherDto.getMobile(),
    			teacherDto.getLandline(),
    			teacherDto.getEmail(),
    			teacherDto.getGender(),
    			teacherDto.getBirthDate()
    			);
    }
    
}
