package com.cdsi.spms.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.cdsi.spms.dto.SectionDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.service.SectionService;
import com.cdsi.spms.service.TeacherSubjectService;
import com.cdsi.spms.util.DateUtil;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.cdsi.spms.dto.EventDto;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.EventService;

import javassist.NotFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Slf4j
@Controller
public class EventController {

	private static final String SCHOOL_WIDE = "SC";
	private static final String SECTION_WIDE = "SE";

	private final EventService eventService;
	private final TeacherSubjectService teacherSubjectService;
	private final SectionService sectionService;

	public EventController (
			final EventService eventService,
			final TeacherSubjectService teacherSubjectService,
			final SectionService sectionService
	) {
		this.eventService = eventService;
		this.teacherSubjectService = teacherSubjectService;
		this.sectionService = sectionService;
	}

	@GetMapping("/teachers/event_management")
	public String eventManagement(HttpSession session) {
		Actor actor = (Actor) session.getAttribute("actorObj");
		List<Long> classIds = teacherSubjectService.getSectionIdsByTeacherId(actor.getActorId());
		session.setAttribute("classIds", classIds);
		return "teacher_event_management";
	}

	@GetMapping("/admin/create_event")
	public String adminCreateEvent(Model model, HttpSession session) {
		model.addAttribute("eventDto", new EventDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_save_event";
	}

	@GetMapping("/admin/update_event/{eventId}")
	public String adminUpdateEvent(@PathVariable long eventId, Model model, HttpSession session) throws NotFoundException {
		EventDto eventDto = eventService.findByEventId(eventId);
		eventDto.setEventDateFrom(DateUtil.toDateString(eventDto.getEventDateFrom()));
		eventDto.setEventDateTo(DateUtil.toDateString(eventDto.getEventDateTo()));
		model.addAttribute("eventDto", eventDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		return "admin_save_event";
	}

	@GetMapping("/teachers/create_event")
	public String teacherCreateEvent(Model model, HttpSession session) {
		List<Long> classIds = (List<Long>) session.getAttribute("classIds");
		model.addAttribute("eventDto", new EventDto());
		model.addAttribute("uxmessage", new UXMessage("", ""));
		List<SectionDto> sectionList = sectionService.findBySectionIdIn(classIds);
		model.addAttribute("sectionList", sectionList);
		return "teacher_save_event";
	}

	@GetMapping("/teachers/update_event/{eventId}")
	public String teacherUpdateEvent(@PathVariable long eventId, Model model, HttpSession session) throws NotFoundException {
		List<Long> classIds = (List<Long>) session.getAttribute("classIds");
		EventDto eventDto = eventService.findByEventId(eventId);
		eventDto.setEventDateFrom(DateUtil.toDateString(eventDto.getEventDateFrom()));
		eventDto.setEventDateTo(DateUtil.toDateString(eventDto.getEventDateTo()));
		model.addAttribute("eventDto", eventDto);
		model.addAttribute("uxmessage", new UXMessage("", ""));
		List<SectionDto> sectionList = sectionService.findBySectionIdIn(classIds);
		model.addAttribute("sectionList", sectionList);
		return "teacher_save_event";
	}
	
	@RequestMapping(path = "/teachers/deleteschoolevent/{eventId}", method = { RequestMethod.POST }, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UXMessage> deleteSchoolEvent(Model model, 
			@PathVariable Long eventId,
			HttpServletRequest req, HttpSession session) throws JsonProcessingException {	
				
		eventService.deleteSchoolEvent(eventId);		
		
		return ResponseEntity.ok(new UXMessage("SUCCESS",""));
		
	}
	
	@RequestMapping(path = "/admin/deleteschoolevent/{eventId}", method = { RequestMethod.GET, RequestMethod.POST }, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UXMessage> deleteSchoolEventAdmin(Model model, 
			@PathVariable Long eventId,
			HttpServletRequest req, HttpSession session) throws JsonProcessingException {	
				
		eventService.deleteSchoolEvent(eventId);		
		
		return ResponseEntity.ok(new UXMessage("SUCCESS",""));
		
	}

	@PostMapping( path = {"/admin/save_event", "/teachers/save_event"}, produces = MediaType.APPLICATION_JSON_VALUE )
	public String saveEvent(@Valid EventDto eventDto, Errors errors, HttpSession session, Model model) {
		log.debug(String.format("Event submitted: %s", eventDto));
		UXMessage uxMessage = new UXMessage();

		Actor actor = (Actor) session.getAttribute("actorObj");
		eventDto.setSchoolId(actor.getSchoolId());
		eventDto.setSchoolYearId(actor.getActiveSchoolYearId());
		eventDto.setCreatedBy(actor.getActorId());
		eventDto.setEventDateFrom( DateUtil.toStartDateTimeString(eventDto.getEventDateFrom()) );
		eventDto.setEventDateTo( DateUtil.toEndDateTimeString(eventDto.getEventDateTo()) );

		if (eventDto.getFeeAmount() == null) {
			eventDto.setFeeAmount(new BigDecimal("0.0"));
		}

		try {
			if (actor.getActorRole().equals("Admin")) {
				eventDto.setEventType(SCHOOL_WIDE);
				eventDto.setClassId(0); // 0 since there is this school wide

			} else if (actor.getActorRole().equals("Teacher")) {
				eventDto.setEventType(SECTION_WIDE);
				if (eventDto.getClassId() <= 0) {
					errors.rejectValue("sectionName", "InvalidSection","Invalid Section.");
				}

			} else {
				throw new Exception("Invalid Role");
			}

			// If New Event
			if (eventDto.getEventId() == 0) {
				if ( DateUtil.isDateTimePast(eventDto.getEventDateFrom()) ) {
					errors.rejectValue("eventDateFrom", "EventStarted","Event Start Date must be future date.");

				} else if ( DateUtil.isDateTimeBefore(eventDto.getEventDateTo(), eventDto.getEventDateFrom()) ) {
					errors.rejectValue("eventDateTo", "InvalidEndDate",
							"Event End Date must not before Event Start Date.");
				}

			// If Update Event
			} else {
				EventDto retrievedEvent = eventService.findByEventId(eventDto.getEventId());

				// If event has already ended
				if ( DateUtil.isDateTimePast(eventDto.getEventDateTo()) ) {
					uxMessage.setCode("EVENT_ENDED");
					uxMessage.setMessage("Event has already ended. You cannot update the event.");
					return actor.getActorRole().equals("Admin") ? "/admin/update_event/" + eventDto.getEventId() :
							"/teachers/update_event/" + eventDto.getEventId();

					// If the event has already started and requested event date from is not same as the the retried
				} else if ( !DateUtil.isDateTimeEqual(retrievedEvent.getEventDateFrom(), eventDto.getEventDateFrom()) &&
						DateUtil.isDateTimePast(eventDto.getEventDateFrom())) {
					eventDto.setEventDateFrom(retrievedEvent.getEventDateFrom());
				}
			}

			if (errors.hasErrors()) {
				System.out.println("Errors: "+errors);
				log.debug(String.format("Validation errors: %s", errors));
				return actor.getActorRole().equals("Admin") ? "admin_save_event" : "teacher_save_event";
			}

			eventService.save(eventDto);
			log.debug(String.format("Event submitted to EventService: %s", eventDto));

		} catch (DataIntegrityViolationException e) {
			log.debug(String.format("Error in saving event: %s", e));
		} catch (DataAccessException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return actor.getActorRole().equals("Admin") ? "redirect:/admin/event_management" : "redirect:/teachers/event_management";
	}

	@GetMapping( path = {"/admin/event_schoolwide/findAll", "/teachers/event_sectionwide/findAll"}, produces = MediaType.APPLICATION_JSON_VALUE )
	public ResponseEntity<List<EventDto>> findBySchoolId(HttpSession session, Model model){
		Actor actor = (Actor) session.getAttribute("actorObj");

		if (actor.getActorRole().equals("Admin")) {
			List<EventDto> eventList = eventService.findAllEvents(
					actor.getSchoolId(), actor.getActiveSchoolYearId(), SCHOOL_WIDE, Arrays.asList(0L) );

			return ResponseEntity.ok(eventList);


		} else if (actor.getActorRole().equals("Teacher")) {
			List<Long> classIds = (List<Long>) session.getAttribute("classIds");

			List<EventDto> eventList = eventService.findAllEvents(
					actor.getSchoolId(), actor.getActiveSchoolYearId(), SECTION_WIDE, classIds);

			eventList.stream().forEach(
					event -> {
						event.setSectionName(sectionService.getSectionNameBySectionId(event.getClassId()));
					}
			);

			return ResponseEntity.ok(eventList);

		} else {
			return null;
		}
	}
}
