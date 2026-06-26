package com.cdsi.spms.controller;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.FullNameProjection;
import com.cdsi.spms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CalendarController {

	@Autowired private StudentExamService studentExamService;
	@Autowired private StudentHomeworkService studentHomeworkService;
	@Autowired private StudentProjectService studentProjectService;

	@Autowired private ExamService examService;
	@Autowired private HomeworkService homeworkService;
	@Autowired private ProjectService projectService;

	@Autowired private TeacherSubjectService teacherSubjectService;
	@Autowired private ParentStudentService parentStudentService;
	@Autowired private StudentSectionService studentSectionService;

	@Autowired private StudentService studentService;
	@Autowired private SectionService sectionService;
	@Autowired private EventService eventService;

	
	@GetMapping( "/admin/calendar" )
	public String getAdminCalendar( HttpSession session ) {
		return "parent_calendar";
	}

	@GetMapping( "/teachers/calendar" )
	public String getTeacherCalendar( HttpSession session ) {
		return "teacher_calendar";
	}

	@GetMapping( "/students/calendar" )
	public String getStudentCalendar( HttpSession session ) {
		return "student_calendar";
	}

	@GetMapping( "/parents/calendar" )
	public String getParentCalendar( HttpSession session ) {
		return "parent_calendar";
	}

	@GetMapping( path = {"/admin/calendar/data", "/teachers/calendar/data", "/students/calendar/data",
			"/parents/calendar/data"}, produces = MediaType.APPLICATION_JSON_VALUE )
	public @ResponseBody ResponseEntity<List<EventDateDto>> getParentEventList( HttpSession session ){

		Actor actor = (Actor) session.getAttribute("actorObj");
		long schoolYearId = actor.getActiveSchoolYearId();
		long schoolId = actor.getSchoolId();
		List<EventDateDto> eventDateList = null;

		try {
			eventDateList = new ArrayList<>();
			List<Long> sectionIdList = null;
			List<Long> studentIdList = null;

			if (!actor.getActorRole().equalsIgnoreCase("Admin")) {

				if (actor.getActorRole().equalsIgnoreCase("Teacher")) {
					sectionIdList = teacherSubjectService.getSectionIdsByTeacherId(actor.getActorId());

					// Get events from exam, homework and projects by SECTION ID list
					eventDateList.addAll(
							studentExamService.getStudentExamEventsForTeacherRole(schoolYearId, sectionIdList));
					eventDateList.addAll(
							studentHomeworkService.getStudentHomeworkEventsForTeacherRole(schoolYearId, sectionIdList));
					eventDateList.addAll(
							studentProjectService.getStudentProjectEventsForTeacherRole(schoolYearId, sectionIdList));

				} else {
					if (actor.getActorRole().equalsIgnoreCase("Student")) {
						studentIdList = new ArrayList<>();
						studentIdList.add( actor.getActorId() );

					} else if (actor.getActorRole().equalsIgnoreCase("Parent")) {
						studentIdList = parentStudentService.getChildrenStudentIdByParentId( actor.getActorId() );

					}
					// Note: studentIdList should have value
					sectionIdList = studentSectionService.getSectionIdsByStudentIds(schoolYearId, studentIdList );

					// Get events from exam, homework and projects by STUDENT ID list
					eventDateList.addAll(
							studentExamService.getStudentExamEventsForStudentParentRole(schoolYearId, studentIdList) );
					eventDateList.addAll(
							studentHomeworkService.getStudentHomeworkEventsForStudentParentRole(schoolYearId,
									studentIdList));
					eventDateList.addAll(
							studentProjectService.getStudentProjectEventsForStudentParentRole(schoolYearId,
									studentIdList));

				}
				// Get section wide events
				eventDateList.addAll( eventService.getSectionWideEvents(schoolId, schoolYearId, sectionIdList) );
			}
			// Get school wide events
			eventDateList.addAll( eventService.getSchoolWideEvents(schoolId, schoolYearId) );

			// Generate title of the events
			for (EventDateDto event : eventDateList) {
				generateEventTitle(event, actor.getActorRole());
			}

		} catch(Exception e) {
			e.printStackTrace();
		}
		return ResponseEntity.ok(eventDateList);
	}

	private void generateEventTitle(EventDateDto eventDateDto, String actorRole){
		StringBuilder title = new StringBuilder();

		if( !actorRole.equalsIgnoreCase("Admin") && eventDateDto.getSectionId() != 0  &&
				(eventDateDto.getStudentId() == 0 || eventDateDto.getType().equalsIgnoreCase("SE")) ){
			// This is for Teacher, Student and Parent role only
			title.append( sectionService.getSectionNameBySectionId(eventDateDto.getSectionId()) + " - " );

		} else if ( eventDateDto.getStudentId() != 0 &&
				(actorRole.equalsIgnoreCase("Teacher") || actorRole.equalsIgnoreCase("Parent"))) {
			// This is for Teacher and Parent role only
			FullNameDto name = studentService.getFullNameByStudentId(eventDateDto.getStudentId());
			title.append( name.getFirstName() + " " );
			title.append( name.getLastName() + " - " );

		}

		// This is for exam, homework and project event type
		if(eventDateDto.getTitle() == null || eventDateDto.getTitle() == ""){
			switch( eventDateDto.getType() ){
				case "E":
					title.append( examService.getExamTitle(eventDateDto.getId()) );
					break;
				case "H":
					title.append( homeworkService.getHomewokTitle(eventDateDto.getId()) );
					break;
				case "P":
					title.append( projectService.getProjectTitle(eventDateDto.getId()) );
					break;
			}

		} else {
			title.append(eventDateDto.getTitle());
			//Note: For Student role and not Section wide, and for School Wide type, the title is as is
		}

		eventDateDto.setTitle(title.toString());
	}
}
