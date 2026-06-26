package com.cdsi.spms.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.dao.MessageRepository;
import com.cdsi.spms.dao.MessageThreadParticipantRepository;
import com.cdsi.spms.dao.MessageThreadRepository;
import com.cdsi.spms.dto.AdminUserDto;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.MessageThreadDto;
import com.cdsi.spms.dto.ParentDto;
import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.dto.StudentDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.dto.TeacherDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.Message;
import com.cdsi.spms.model.MessageThread;
import com.cdsi.spms.model.MessageThreadParticipant;
import com.cdsi.spms.service.AdminUserService;
import com.cdsi.spms.service.ExamService;
import com.cdsi.spms.service.HomeworkService;
import com.cdsi.spms.service.ParentService;
import com.cdsi.spms.service.ProjectService;
import com.cdsi.spms.service.SectionService;
import com.cdsi.spms.service.StudentExamService;
import com.cdsi.spms.service.StudentHomeworkService;
import com.cdsi.spms.service.StudentProjectService;
import com.cdsi.spms.service.StudentService;
import com.cdsi.spms.service.SubjectService;
import com.cdsi.spms.service.TeacherService;

import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class MessageController {

	private MessageThreadRepository messageThreadRepository;
	private MessageThreadParticipantRepository messageThreadParticipantRepository;
	private MessageRepository messageRepository;
	
	@Autowired
	StudentService studentService;
	
	@Autowired
	AdminUserService adminUserService;
	
	@Autowired
	ParentService parentService;
	
	@Autowired
	private TeacherService teacherService;
	
	@Autowired
	private StudentProjectService studentProjectService;
	
	@Autowired 
	private ProjectService projectService;
	
	@Autowired 
	private ExamService examService;
	
	@Autowired 
	private HomeworkService homeworkService;
	
	@Autowired
	private SectionService sectionService;
	
	@Autowired 
	private SubjectService subjectService;
	
	@Autowired
	private StudentHomeworkService studentHomeworkService;
	
	@Autowired
	private StudentExamService studentExamService;
	
	@Autowired
	public void setMessageService(
	        MessageThreadRepository messageThreadRepository,
	        MessageThreadParticipantRepository messageThreadParticipantRepository,
	        MessageRepository messageRepository) {
	    this.messageThreadRepository = messageThreadRepository;
	    this.messageThreadParticipantRepository = messageThreadParticipantRepository;
		this.messageRepository = messageRepository;
	}
	
	@GetMapping(value = {"/admin/messages/{messageThreadId}",
	        "/teachers/messages/{messageThreadId}",
	        "/students/messages/{messageThreadId}",
	        "/parents/messages/{messageThreadId}"},
            produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<MessageThreadDto> allMessagesByMessageThreadId(
	        HttpSession session,
	        @PathVariable long messageThreadId) {
	    Actor actor = (Actor) session.getAttribute("actorObj");
	    if (actor != null) {
	        //char actorType = actor.getActorRole().charAt(0);
	        //String msgActorId = String.format("%s%s", actorType, actor.getActorId());
	        
	        MessageThread thread = messageThreadRepository.findById(messageThreadId)
	                .orElse(new MessageThread());
	        MessageThreadDto result = mapToDto(thread);
	        
	        List<MessageThreadParticipant> participants = messageThreadParticipantRepository
	                .findAllByMessageThreadMessageThreadId(thread.getMessageThreadId());
	        result.setParticipants(participants);
	        
	        List<Message> messages = messageRepository
	                .findAllByMessageThreadMessageThreadIdOrderByMsgDateTimeDesc(thread.getMessageThreadId());
	        result.setMessages(messages);
	        
	        return ResponseEntity.ok(result);
	    } else {
	        log.debug("Empty thread.");
	        return ResponseEntity.ok(new MessageThreadDto());
	    }
	}

	@GetMapping(value = {"/admin/messages",
            "/teachers/messages",
            "/students/messages",
            "/parents/messages"},
	        produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<MessageThread> allMessageThreadByActorId(
            HttpSession session) {
        Actor actor = (Actor) session.getAttribute("actorObj");
        if (actor != null) {
            char actorType = actor.getActorRole().charAt(0);
            String msgActorId = String.format("%s%s", actorType, actor.getActorId());
            
            List<MessageThreadParticipant> participants = messageThreadParticipantRepository
                    .findAllByActorId(msgActorId);
            List<Long> threadIds = participants.stream()
                    .map(p -> p.getMessageThread().getMessageThreadId())
                    .collect(Collectors.toList());
            List<MessageThread> threads = messageThreadRepository.findAllByMessageThreadIdInOrderByLastUpdatedDesc(threadIds);
            for (MessageThread t : threads) {
                List<MessageThreadParticipant> pp = messageThreadParticipantRepository
                        .findAllByMessageThreadMessageThreadId(t.getMessageThreadId());
                t.setReadStatus(pp.stream().anyMatch(p -> 
                    p.getActorId().equalsIgnoreCase(msgActorId)
                    && p.isReadStatus()));// match ActorId
            }
            return threads;
        } else {
            log.debug("Empty thread.");
            return new ArrayList<MessageThread>();
        }
    }
	
	@GetMapping(value = {"/admin/chatblank_dashboard/{inquiryType}/{id}",
            "/teachers/chatblank_dashboard/{inquiryType}/{id}",
            "/students/chatblank_dashboard/{inquiryType}/{id}",
            "/parents/chatblank_dashboard/{inquiryType}/{id}"})
	
	public String chatblankDashboard(Model model, @PathVariable String inquiryType, @PathVariable Long id, HttpSession session) throws NotFoundException {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		if("p".equalsIgnoreCase(inquiryType)) {
			StudentProjectDto studentProject = studentProjectService.findByStudentProjectId(id);
			ProjectDto project = projectService.findByProjectId(studentProject.getProjectId());
			SectionDto section = sectionService.findBySectionId(studentProject.getSectionId());
			studentProject.setSectionName(section.getSectionName());
			SubjectDto subject = subjectService.findBySubjectId(project.getSubjectId());
			studentProject.setSubjectName(subject.getSubjectName());
			StudentDto student = studentService.findByStudentId(studentProject.getStudentId());
			studentProject.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			model.addAttribute("category", "Project Inquiry");
			model.addAttribute("subject", "Project Inquiry Regarding - " + project.getProjectTitle() + " - " + subject.getSubjectName());
		} else if("h".equalsIgnoreCase(inquiryType)) {
			StudentHomeworkDto studentHomework = studentHomeworkService.findByStudentHomeworkId(id);
			HomeworkDto homework = homeworkService.findByHomeworkId(studentHomework.getHomeworkId());
			SectionDto section = sectionService.findBySectionId(studentHomework.getSectionId());
			studentHomework.setSectionName(section.getSectionName());
			SubjectDto subject = subjectService.findBySubjectId(homework.getSubjectId());
			studentHomework.setSubjectName(subject.getSubjectName());
			StudentDto student = studentService.findByStudentId(studentHomework.getStudentId());
			studentHomework.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			model.addAttribute("category", "Homework Inquiry");
			model.addAttribute("subject", "Homework Inquiry Regarding - " + homework.getHomeworkTitle() + " - " + subject.getSubjectName());
		} else if("e".equalsIgnoreCase(inquiryType)) {
			StudentExamDto studentExam = studentExamService.findByStudentExamId(id);
			ExamDto exam = examService.findByExamId(studentExam.getExamId());
			SectionDto section = sectionService.findBySectionId(studentExam.getSectionId());
			studentExam.setSectionName(section.getSectionName());
			SubjectDto subject = subjectService.findBySubjectId(exam.getSubjectId());
			studentExam.setSubjectName(subject.getSubjectName());
			StudentDto student = studentService.findByStudentId(studentExam.getStudentId());
			studentExam.setAssignedTo(student.getFirstName() + " " + student.getLastName());
			
			model.addAttribute("category", "Exam Inquiry");
			model.addAttribute("subject", "Exam Inquiry Regarding - " + exam.getExamTitle() + " - " + subject.getSubjectName());
		} else {
			model.addAttribute("category", "General Inquiry");
			model.addAttribute("subject", "General Inquiry Regarding - ");
		}
		
		if("Student".equalsIgnoreCase(actor.getActorRole())) {
			return "student_chatblank_dashboard";
		} else if ("Admin".equalsIgnoreCase(actor.getActorRole())) {
			return "admin_chatblank_dashboard";
		} else if ("Teacher".equalsIgnoreCase(actor.getActorRole())) {
			return "teacher_chatblank_dashboard";
		} else {
			return "parent_chatblank_dashboard";
		}
		
		
	}
	
	@GetMapping(value = {"/admin/displayconversation/{messageThreadId}",
            "/teachers/displayconversation/{messageThreadId}",
            "/students/displayconversation/{messageThreadId}",
            "/parents/displayconversation/{messageThreadId}"})
	public String displayMessageHistory(Model model, @PathVariable long messageThreadId, HttpSession session, HttpServletRequest request) throws NotFoundException, Exception {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		
		if (actor != null) {
	        //char actorType = actor.getActorRole().charAt(0);
	        //String msgActorId = String.format("%s%s", actorType, actor.getActorId());
	        
	        MessageThread thread = messageThreadRepository.findById(messageThreadId)
	                .orElse(new MessageThread());
	        MessageThreadDto result = mapToDto(thread);
	        
	        List<MessageThreadParticipant> participants = messageThreadParticipantRepository
	                .findAllByMessageThreadMessageThreadId(thread.getMessageThreadId());
	        result.setParticipants(participants);
	                
	        MessageThreadParticipant mtp = messageThreadParticipantRepository.findByMessageThreadMessageThreadIdAndActorId(messageThreadId, actor.getActorRole().substring(0, 1) + actor.getActorId());
	        mtp.setReadStatus(true);
	        
	        messageThreadParticipantRepository.save(mtp);
	        
	        String sender = "";
	        String receiver = "";
	        
	        Map<String, String> participantMap = new HashMap<String, String>();
	        
	        for(MessageThreadParticipant participant : participants) {
	        	
	        	
	        	if("SENDER".equalsIgnoreCase(participant.getActorType())) {
	        		if("A".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			AdminUserDto actorModel = adminUserService.findById(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			sender = "(A) " + actorModel.getFirstName() + " " + actorModel.getLastName();	        			
	        		}
	        		if("T".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			TeacherDto actorModel = teacherService.findByTeacherId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			sender = "(T) " + actorModel.getFirstName() + " " + actorModel.getLastName();
	        		}
	        		if("S".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			StudentDto actorModel = studentService.findByStudentId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			sender = "(S) " + actorModel.getFirstName() + " " + actorModel.getLastName();
	        		}
	        		if("P".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			ParentDto actorModel = parentService.findByParentId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			sender = "(P) " + actorModel.getFirstName() + " " + actorModel.getLastName();
	        		}
	        		
	        		participantMap.put(participant.getActorId(), sender);
	        	} else {
	        		//For Receivers
	        		if("A".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			AdminUserDto actorModel = adminUserService.findById(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			receiver = receiver + (receiver.isEmpty() ? "(A) " + actorModel.getFirstName() + " " + actorModel.getLastName() : ", (A) " + actorModel.getFirstName() + " " + actorModel.getLastName());
	        			
	        			participantMap.put(participant.getActorId(), actorModel.getFirstName() + " " + actorModel.getLastName());
	        		}
	        		if("T".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			TeacherDto actorModel = teacherService.findByTeacherId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			receiver = receiver + (receiver.isEmpty() ? "(T) " + actorModel.getFirstName() + " " + actorModel.getLastName() : ", (T) " + actorModel.getFirstName() + " " + actorModel.getLastName());
	        			
	        			participantMap.put(participant.getActorId(), actorModel.getFirstName() + " " + actorModel.getLastName());
	        		}
	        		if("S".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			StudentDto actorModel = studentService.findByStudentId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			receiver = receiver + (receiver.isEmpty() ? "(S) " + actorModel.getFirstName() + " " + actorModel.getLastName() : ", (S) " + actorModel.getFirstName() + " " + actorModel.getLastName());
	        			
	        			participantMap.put(participant.getActorId(), actorModel.getFirstName() + " " + actorModel.getLastName());
	        		}
	        		if("P".equalsIgnoreCase(participant.getActorId().substring(0, 1))) {
	        			ParentDto actorModel = parentService.findByParentId(Long.parseLong(participant.getActorId().substring(1, participant.getActorId().length())));
	        			receiver = receiver + (receiver.isEmpty() ? "(P) " + actorModel.getFirstName() + " " + actorModel.getLastName() : ", (P) " + actorModel.getFirstName() + " " + actorModel.getLastName());
	        			
	        			participantMap.put(participant.getActorId(), actorModel.getFirstName() + " " + actorModel.getLastName());
	        		}
	        		
	        		
	        	}
	        }
	        
	        
	        
	        List<Message> messages = messageRepository.findAllByMessageThreadMessageThreadIdOrderByMsgDateTimeDesc(thread.getMessageThreadId());
	        
	        List<Message> messagesFinal = new ArrayList<Message>();
	        
	        for(Message msg : messages) {
	        	if("A".equalsIgnoreCase(msg.getActorId().substring(0, 1))) {
        			msg.setImgURL(request.getContextPath() + "/files/" + actor.getSchoolId() + "/Admin/" + msg.getActorId().substring(1, msg.getActorId().length()));
        		}
        		if("T".equalsIgnoreCase(msg.getActorId().substring(0, 1))) {
        			msg.setImgURL(request.getContextPath() + "/files/" + actor.getSchoolId() + "/Teacher/" + msg.getActorId().substring(1, msg.getActorId().length()));
        		}
        		if("S".equalsIgnoreCase(msg.getActorId().substring(0, 1))) {
        			msg.setImgURL(request.getContextPath() + "/files/" + actor.getSchoolId() + "/Student/" + msg.getActorId().substring(1, msg.getActorId().length()));
        		}
        		if("P".equalsIgnoreCase(msg.getActorId().substring(0, 1))) {
        			msg.setImgURL(request.getContextPath() + "/files/" + actor.getSchoolId() + "/Parent/" + msg.getActorId().substring(1, msg.getActorId().length()));
        		}        		
        		
	        	msg.setActorId(participantMap.get(msg.getActorId()));
	        	
	        	messagesFinal.add(msg);
	        }
	        
	        result.setMessages(messagesFinal);
	        result.setSenderStr(sender);
	        result.setReceiverStr(receiver);
	        	        
	        model.addAttribute("loginUser", participantMap.get(actor.getActorRole().substring(0, 1) + actor.getActorId()));
	        model.addAttribute("result", result);	        
	        
	    }
		
		if("Student".equalsIgnoreCase(actor.getActorRole())) {
			return "student_chat_dashboard";
		} else if ("Admin".equalsIgnoreCase(actor.getActorRole())) {
			return "admin_chat_dashboard";
		} else if ("Teacher".equalsIgnoreCase(actor.getActorRole())) {
			return "teacher_chat_dashboard";
		} else {
			return "parent_chat_dashboard";
		}
			
		
		
	}

    private MessageThreadDto mapToDto(MessageThread thread) {
        MessageThreadDto result = new MessageThreadDto();
        result.setMessageThreadId(thread.getMessageThreadId());
        result.setCategory(thread.getCategory());
        result.setSubject(thread.getSubject());
        result.setSchoolId(thread.getSchoolId());
        result.setSchoolYearId(thread.getSchoolYearId());
        return result;
    }
    
    @GetMapping("/parents/testmessages")
    public String testMessages() {
        return "messages";
    }
	
    @GetMapping("/parents/testmessagesave")
    public String testSaveMessage() {
        return "messagesave";
    }

}
