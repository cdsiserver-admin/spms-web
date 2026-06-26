package com.cdsi.spms.controller;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdsi.spms.dto.AdminProfileDto;
import com.cdsi.spms.dto.AdminUserDto;
import com.cdsi.spms.dto.FlexDatalistResult;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.dto.SchoolYearDto;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.AdminUser;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.AdminUserService;
import com.cdsi.spms.service.EventService;
import com.cdsi.spms.service.ParentService;
import com.cdsi.spms.service.ParentStudentService;
import com.cdsi.spms.service.SchoolYearService;
import com.cdsi.spms.service.SectionService;
import com.cdsi.spms.service.StudentSectionService;
import com.cdsi.spms.service.StudentService;
import com.cdsi.spms.service.SubjectService;
import com.cdsi.spms.service.TeacherService;
import com.cdsi.spms.util.ResponseConstants;

import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/admin")
public class AdminUserController {

	@Autowired private AdminUserService adminUserService;
	@Autowired private TeacherService teacherService;
	@Autowired private StudentService studentService;
	@Autowired private ParentService parentService;
	@Autowired private SectionService sectionService;
	@Autowired private SubjectService subjectService;
	@Autowired private SchoolYearService schoolYearService;
	@Autowired private EventService eventService;
	@Autowired private PasswordEncoder passwordEncoder;
	@Autowired private ParentStudentService parentStudentService;
	@Autowired private StudentSectionService studentSectionService;
    
	//@Autowired private StudentDataTablesRepository studentDataTablesRepositoy;
	
	@GetMapping("/dashboard")
	public String adminDashboard(HttpSession session, Authentication auth,
								 RedirectAttributes redirect) {
		Object obj = session.getAttribute("actorObj");
		if (null == obj) {
			AdminUser adminUser = (AdminUser) auth.getPrincipal();
			Actor actor = new Actor();
			actor.setActorId(adminUser.getAdminUserId());
			actor.setSchoolId(adminUser.getSchoolId());
			actor.setActorName(String.join(" ", adminUser.getFirstName(), adminUser.getLastName()));
			actor.setActorRole("Admin");
			SchoolYearDto sy = this.schoolYearService.findByStatusAndSchoolId("ACTIVE", adminUser.getSchoolId());
			if (sy != null) {
				actor.setActiveSchoolYearId(sy.getSchoolYearId());
				session.setAttribute("actorObj", actor);
			} else {
				session.setAttribute("actorObj", actor);
				redirect.addFlashAttribute("uxmessage",
						new UXMessage("ERROR", "No active school year found. Please create one."));
				return "redirect:/admin/create_schoolyr";
			}
		}
		return "admin_dashboard";
	}
	
	@GetMapping("/datalist")
	public ResponseEntity<FlexDatalistResult> flexDatalistForAdmin(HttpSession session) {
	    Actor adminActor = (Actor) session.getAttribute("actorObj");
        long schoolId = adminActor.getSchoolId();
        List<Actor> actorsResult = new ArrayList<>();
        
        List<AdminUserDto> admins = adminUserService.findAllBySchoolId(schoolId);
        List<Actor> adminActors = admins.stream()
                .map(p -> new Actor(p.getAdminUserId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Admin", 
                        adminActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(adminActors);
        List<TeacherDto> teachers = teacherService.findAllBySchoolId(schoolId);
        List<Actor> teacherActors = teachers.stream()
                .map(p -> new Actor(p.getTeacherId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Teacher", 
                        adminActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(teacherActors);
        List<StudentDto> students = studentService.findAllBySchoolId(schoolId);
        List<Actor> studentActors = students.stream()
                .map(p -> new Actor(p.getStudentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Student", 
                        adminActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(studentActors);
        List<ParentDto> parents = parentService.findAllBySchoolId(schoolId);
        List<Actor> parentActors = parents.stream()
                .map(p -> new Actor(p.getParentId(), 
                        p.getSchoolId(), 
                        p.getFullName(), 
                        "Parent", 
                        adminActor.getActiveSchoolYearId()))
                .collect(toList());
        actorsResult.addAll(parentActors);
        return ResponseEntity.ok().body(new FlexDatalistResult(actorsResult));
	}
	
	@GetMapping(value = {"/profile"})
    public String adminProfile(HttpSession session, Model model) {
        Actor adminActor = (Actor) session.getAttribute("actorObj");
        long adminUserId = adminActor.getActorId();
        AdminProfileDto adminProfileDto = toAdminProfileDto(adminUserService.findById(adminUserId));
        model.addAttribute("adminProfileDto", adminProfileDto);
        return "admin_profile";
    }
    
    @PostMapping(value = {"/profile"})
    public String saveStudentProfile(@Valid AdminProfileDto adminProfileDto, Errors errors, HttpSession session) {
        Actor adminUserActor = (Actor) session.getAttribute("actorObj");
        long adminUserId = adminUserActor.getActorId();
        if (errors.hasErrors()) {
            log.debug(String.format("Validation errors: %s", errors));
            return "admin_profile";
        }
        
        AdminUserDto fetchAdminUserDto = adminUserService.findById(adminUserId);
        fetchAdminUserDto.setAddress(adminProfileDto.getAddress());
        fetchAdminUserDto.setMobile(adminProfileDto.getMobile());
        fetchAdminUserDto.setLandline(adminProfileDto.getLandline());
        fetchAdminUserDto.setEmail(adminProfileDto.getEmail());
        
        // TODO Are these two really editable?
        fetchAdminUserDto.setBirthDate(adminProfileDto.getBirthDate());
        fetchAdminUserDto.setGender(adminProfileDto.getGender());
        
        adminUserService.save(fetchAdminUserDto);
        return "redirect:/admin/profile";
    }
    
    private AdminProfileDto toAdminProfileDto(AdminUserDto adminUserDto) {
    	return new AdminProfileDto(
    			adminUserDto.getAdminUserId(),
    			adminUserDto.getSchoolId(),
    			adminUserDto.getFirstName(),
    			adminUserDto.getLastName(),
    			adminUserDto.getEmployeeIdNo(),
    			adminUserDto.getUsername(),
    			adminUserDto.getAddress(),
    			adminUserDto.getMobile(),
    			adminUserDto.getLandline(),
    			adminUserDto.getEmail(),
    			adminUserDto.getGender(),
    			adminUserDto.getBirthDate()
    			);
    }
    
    
	@GetMapping("/create_admin")
	public String createEmployeeForm(Model model) {
		model.addAttribute("adminUserDto", new AdminUserDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_admin";
	}
	
	@GetMapping("/update_admin/{empId}")
	public String updateAdmin(@PathVariable long empId, Model model) {
		AdminUserDto adminUserDto = adminUserService.findById(empId);
		adminUserDto.setPassword("***");
		model.addAttribute("adminUserDto", adminUserDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_admin";
	}
	
	@PostMapping("/create_adminuser")
	public String createEmployee(@Valid AdminUserDto adminUserDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Admin User submitted: %s", adminUserDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_admin";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		adminUserDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Admin User submitted: %s", adminUserDto));
		try {
		    if (adminUserDto.getAdminUserId() == 0) {
		        adminUserDto.setPassword(passwordEncoder.encode(adminUserDto.getPassword()));
		        adminUserService.save(adminUserDto);
		    } else {
		        AdminUserDto fetchAdminUserDto = adminUserService.findById(adminUserDto.getAdminUserId());
		        adminUserDto.setPassword(fetchAdminUserDto.getPassword());
		        adminUserService.save(adminUserDto);
		    }
		    
		    model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		    
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving Admin User: %s", e));
			
			if(e.getMessage().contains("adminuser_unique_employeeId_idx") ) {				
				errors.rejectValue("employeeIdNo", "EmployeeIdNo.exist", "Employee No. already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			} else {				
				errors.rejectValue("username", "Username.exist", "Username already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			}			
			
			return "admin_create_admin";
		} catch (DataAccessException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		}
		
		return "admin_create_admin";
	}
	
	
	@GetMapping("/create_teacher")
    public String createTeacherForm(Model model) {
        model.addAttribute("teacherDto", new TeacherDto());
        model.addAttribute("uxmessage", new UXMessage("", ""));
        return "admin_create_teacher";        
    }
    
    @GetMapping("/update_teacher/{teacherId}")
    public String updateTeacher(@PathVariable long teacherId, Model model) {
        TeacherDto teacherDto = null;
        try {
            teacherDto = teacherService.findByTeacherId(teacherId);
            teacherDto.setPassword("***");
        } catch (NotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        model.addAttribute("teacherDto", teacherDto);
        model.addAttribute("uxmessage", new UXMessage("", ""));
        return "admin_create_teacher";
    }
    
    @PostMapping("/create_teacher")
	public String createTeacher(@Valid TeacherDto teacherDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Teacher submitted: %s", teacherDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_teacher";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		teacherDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Teacher submitted: %s", teacherDto));
		try {
		    if (teacherDto.getTeacherId() == 0) {
		        teacherDto.setPassword(passwordEncoder.encode(teacherDto.getPassword()));
		        teacherService.save(teacherDto);
		    } else {
		        TeacherDto fetchTeacherDto = teacherService.findByTeacherId(teacherDto.getTeacherId());
		        teacherDto.setPassword(fetchTeacherDto.getPassword());
		        teacherService.save(teacherDto);
		    }		    

		    model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving Admin User: %s", e));
			
			if(e.getMessage().contains("teacher_unique_employeeId_idx") ) {				
				errors.rejectValue("employeeIdNo", "EmployeeIdNo.exist", "Employee No. already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			} else {				
				errors.rejectValue("username", "Username.exist", "Username already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			}
			
			model.addAttribute("enteredPassword", teacherDto.getPassword());
			return "admin_create_teacher";
		} catch (DataAccessException e) {
			model.addAttribute("enteredPassword", teacherDto.getPassword());
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		} catch (NotFoundException e) {
            // TODO Auto-generated catch block
			model.addAttribute("enteredPassword", teacherDto.getPassword());
            e.printStackTrace();
            model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
        }
		
		return "admin_create_teacher";
	}
	
	@GetMapping("/create_parent")
	public String createParentForm(Model model) {
		model.addAttribute("parentDto", new ParentDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_parent";
	}
	
	@GetMapping("/update_parent/{parentId}")
	public String updateParent(@PathVariable long parentId, Model model) {
		ParentDto parentDto = null;
		try {
			parentDto = parentService.findByParentId(parentId);
			parentDto.setPassword("***");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		model.addAttribute("parentDto", parentDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_parent";
	}
	
	@PostMapping("/create_parent")
	public String createParent(@Valid ParentDto parentDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Parent submitted: %s", parentDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_parent";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		parentDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Parent submitted: %s", parentDto));
		try {
		    if (parentDto.getParentId() == 0) {
		        parentDto.setPassword(passwordEncoder.encode(parentDto.getPassword()));
		        parentService.save(parentDto);
		    } else {
		        ParentDto fetchParentDto = parentService.findByParentId(parentDto.getParentId());
		        parentDto.setPassword(fetchParentDto.getPassword());
		        parentService.save(parentDto);
		    }
		    
		    model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving parent: %s", e));
			
			errors.rejectValue("username", "Username.exist", "Username already exists.");
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			
			return "admin_create_parent";
		} catch (DataAccessException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		} catch (Exception e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
            e.printStackTrace();
        }
		return "admin_create_parent";
	}
	
	@GetMapping("/create_student")
	public String createStudentForm(Model model) {
		model.addAttribute("studentDto", new StudentDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_student";
	}
	
	@GetMapping("/update_student/{studentId}")
	public String updateStudent(@PathVariable long studentId, Model model) {
		StudentDto studentDto = null;
		try {
			studentDto = studentService.findByStudentId(studentId);
			studentDto.setPassword("***");
		} catch (NotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		model.addAttribute("studentDto", studentDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_student";
	}
	
	@PostMapping("/create_student")
	public String createStudent(@Valid StudentDto studentDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Student submitted: %s", studentDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_student";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		studentDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Student submitted: %s", studentDto));
		try {
		    if (studentDto.getStudentId() == 0) {
		        studentDto.setPassword(passwordEncoder.encode(studentDto.getPassword()));
		        studentService.save(studentDto);
		    } else {
		        StudentDto fetchStudentDto = studentService.findByStudentId(studentDto.getStudentId());
		        studentDto.setPassword(fetchStudentDto.getPassword());
		        studentService.save(studentDto);
		    }
		    model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving student: %s", e));
			
			if(e.getMessage().contains("student_unique_studentNo_idx") ) {				
				errors.rejectValue("studentNo", "StudentNo.exist", "Student ID No. already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Student ID No. already exists."));
			} else if(e.getMessage().contains("student_unique_lrnId_idx") ) {				
				errors.rejectValue("lrnId", "LrnId.exist", "Student LRN No. already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Student LRN No. already exists."));
			} else {				
				errors.rejectValue("username", "Username.exist", "Username already exists.");
				model.addAttribute("uxmessage", new UXMessage("ERROR", "Username already exists."));
			}
			
			return "admin_create_student";
		} catch (DataAccessException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		} catch (NotFoundException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
            e.printStackTrace();
        }
		return "admin_create_student";
	}
	
	@GetMapping("/create_section")
	public String createSectionForm(Model model, HttpSession session) {
		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolId = actor.getSchoolId();
		model.addAttribute("sectionDto", new SectionDto());
		model.addAttribute("adviserList", teacherService.findBySchoolIdAndTeacherIdNotInSection(schoolId));
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_section";
	}
	
	@GetMapping("/update_section/{sectionId}")
	public String updateSection(@PathVariable long sectionId, Model model, HttpSession session) throws NotFoundException {
		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolId = actor.getSchoolId();
		SectionDto sectionDto = sectionService.findBySectionId(sectionId);
		model.addAttribute("sectionDto", sectionDto);
		
		List<TeacherDto> adviserList = teacherService.findBySchoolIdAndTeacherIdNotInSection(schoolId);
		adviserList.add(teacherService.findByTeacherId(sectionDto.getTeacherId()));
		
		model.addAttribute("adviserList", adviserList);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_section";
	}
	
	@PostMapping("/create_section")
	public String createSection(@Valid SectionDto sectionDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Section submitted: %s", sectionDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_section";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		sectionDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Section submitted: %s", sectionDto));
		try {
			sectionService.save(sectionDto);
			model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving section: %s", e));
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));		
		} catch (DataAccessException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		}
		return "admin_create_section";
	}
	
	@GetMapping("/create_subject")
    public String createSubjectForm(Model model) {
        model.addAttribute("subjectDto", new SubjectDto());
        model.addAttribute("uxmessage", new UXMessage("", ""));
        return "admin_create_subject";
    }
    
    @GetMapping("/update_subject/{subjectId}")
    public String updateSubject(@PathVariable long subjectId, Model model) throws NotFoundException {
        SubjectDto subjectDto = subjectService.findBySubjectId(subjectId);
        model.addAttribute("subjectDto", subjectDto);
        model.addAttribute("uxmessage", new UXMessage("", ""));
        return "admin_create_subject";
    }
    
    @PostMapping("/create_subject")
    public String createSubject(@Valid SubjectDto subjectDto, Errors errors, HttpSession session, Model model) {
        log.debug(String.format("Subject submitted: %s", subjectDto));
        if (errors.hasErrors()) {
            log.debug(String.format("Validation errors: %s", errors));
            model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
            return "admin_create_subject";
        }
        Actor actor = (Actor) session.getAttribute("actorObj");
        subjectDto.setSchoolId(actor.getSchoolId());
        log.debug(String.format("Subject submitted: %s", subjectDto));
        try {
            subjectService.save(subjectDto);
            model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
        } catch (DataIntegrityViolationException e) {
            log.debug(String.format("Error in saving subject: %s", e));
            model.addAttribute("uxmessage", new UXMessage("ERROR", "Subject already exists."));
        } catch (DataAccessException e) {
        	model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
            e.printStackTrace();
        } catch (Exception e) {
        	model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
            e.printStackTrace();
        }
        return "admin_create_subject";
    }
    
    @GetMapping("/create_schoolyr")
	public String createSchoolYearForm(Model model, HttpSession session) {
		model.addAttribute("schoolYearDto", new SchoolYearDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_create_schoolyr";
	}
	
	@GetMapping("/update_schoolyr/{schoolyrId}")
	public String updateSchoolYear(@PathVariable long schoolyrId, Model model, HttpSession session) throws NotFoundException {
		SchoolYearDto schoolYearDto = null;
		try {
			schoolYearDto = schoolYearService.findById(schoolyrId);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		model.addAttribute("uxmessage", new UXMessage("", ""));
		model.addAttribute("schoolYearDto", schoolYearDto);
		return "admin_create_schoolyr";
	}
	
	@PostMapping("/create_schoolyr")
	public String createSchoolYear(@Valid SchoolYearDto schoolYearDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Schoolyr submitted: %s", schoolYearDto));
		if (errors.hasErrors()) {
			log.debug(String.format("Validation errors: %s", errors));
			model.addAttribute("uxmessage", new UXMessage("ERROR", "Please check items marked in red."));
			return "admin_create_schoolyr";
		}
		Actor actor = (Actor) session.getAttribute("actorObj");
		schoolYearDto.setSchoolId(actor.getSchoolId());
		log.debug(String.format("Schoolyr submitted: %s", schoolYearDto));
		try {
			schoolYearService.save(schoolYearDto);
			model.addAttribute("uxmessage", new UXMessage("SUCCESS", ""));
		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving schoolyr: %s", e));
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
		} catch (DataAccessException e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		} catch (Exception e) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", e.getMessage()));
			e.printStackTrace();
		}
		return "admin_create_schoolyr";
	}

	// Note: For all event functionality go to EventController
	@GetMapping("/event_management")
	public String eventManagement() {
		return "admin_event_management";
	}
	
	@GetMapping("/admin_management")
	public String adminManagement() {
		return "admin_admin_management";
	}
	
	@GetMapping("/teacher_management")
	public String teacherManagement(Model model) {		
		return "admin_teacher_management";
	}
	
	@GetMapping("/student_management")
	public String studentManagement() {
		return "admin_student_management";
	}
	
	@GetMapping("/parent_management")
	public String parentManagement() {
		return "admin_parent_management";
	}
	
	@GetMapping("/section_management")
	public String sectionManagement() {
		return "admin_section_management";
	}
	
	@GetMapping("/subject_management")
	public String subjectManagement() {
		return "admin_subject_management";
	}
	
	@GetMapping("/schoolyr_management")
	public String schoolyrManagement() {
		return "admin_schoolyr_management";
	}
	
	
	/* The below methods returns a JSON response*/
	
	@PostMapping("/saveadminuser")
	public @ResponseBody ResponseEntity<UXMessage> saveAdminUser(@RequestBody AdminUserDto adminUser) {
		UXMessage msg = new UXMessage();
		try {
			adminUserService.save(adminUser);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return ResponseEntity.ok(msg);
	}
	
	@GetMapping("/findbyid/{adminUserId}")
	public @ResponseBody ResponseEntity<AdminUserDto> findById(@PathVariable long adminUserId) {
		return ResponseEntity.ok(adminUserService.findById(adminUserId));
	}
	
	@GetMapping("/findbyschoolid/{schoolId}")
	public @ResponseBody ResponseEntity<List<AdminUserDto>> findBySchoolId(@PathVariable long schoolId) {
		return ResponseEntity.ok(adminUserService.findAllBySchoolId(schoolId));
	}
	
	@GetMapping("/findbyusername/{schoolId}/{username}")
	public @ResponseBody ResponseEntity<AdminUserDto> findByUsername(@PathVariable long schoolId, @PathVariable String username) {
		return ResponseEntity.ok(adminUserService.findByUsername(schoolId, username));
	}
	
}
