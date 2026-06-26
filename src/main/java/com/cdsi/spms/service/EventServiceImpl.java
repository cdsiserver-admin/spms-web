package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import com.cdsi.spms.dao.*;
import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.util.DateUtil;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dto.EventDto;
import com.cdsi.spms.model.Event;

import javassist.NotFoundException;

@Service
public class EventServiceImpl implements EventService {
	
	final private ModelMapper modelMapper;
	final private EventRepository eventRepository;
	final private SectionRepository sectionRepository;

	//Move Student's Exam, Homework and Project Event Calendar Implementation here
	final private StudentExamRepository studentExamRepository;

	//Move Exam, Homework and Project Event Calendar Implementation here
	final private ExamRepository examRepository;
	final private HomeworkRepository homeworkRepository;
	final private ProjectRepository projectRepository;

	public EventServiceImpl(
			final ModelMapper modelMapper,
			final EventRepository eventRepository,
			final SectionRepository sectionRepository,
			final StudentExamRepository studentExamRepository,
			final ExamRepository examRepository,
			final HomeworkRepository homeworkRepository,
			final ProjectRepository projectRepository
	) {
		this.modelMapper = modelMapper;
		this.eventRepository = eventRepository;
		this.sectionRepository = sectionRepository;
		this.studentExamRepository = studentExamRepository;
		this.examRepository = examRepository;
		this.homeworkRepository = homeworkRepository;
		this.projectRepository = projectRepository;
	}

	@Override
	public EventDto save(EventDto eventDto){
		Event event = modelMapper.map(eventDto, Event.class);
		Event eventResult = eventRepository.save(event);
		EventDto resultDto = modelMapper.map(eventResult, EventDto.class);
		
		return resultDto;
	}

	@Override
	public List<EventDto> findAllBySchoolId(Long eventId) {
		List<Event> events = eventRepository.findAllBySchoolId(eventId);
		List<EventDto> eventDtos = events.stream().map(event -> modelMapper.map(event, EventDto.class))
				.collect(Collectors.toList());
		return eventDtos;
	}

	@Override
	public List<EventDto> findAllEvents(long schoolId, long schoolYearId, String eventType, List<Long> classIds){
		List<Event> events = eventRepository.findBySchoolIdAndSchoolYearIdAndEventTypeAndClassIdIn(
				schoolId, schoolYearId, eventType, classIds);
		List<EventDto> eventDtos = events.stream().map(event -> modelMapper.map(event, EventDto.class))
				.collect(Collectors.toList());
		return eventDtos;
	}

	@Override
	public EventDto findByEventId(Long eventId) throws NotFoundException {
		Event event = eventRepository.findByEventId(eventId);
		EventDto eventDto = event != null ? modelMapper.map(event, EventDto.class) : null;
		return eventDto;
	}

	@Override
	public List<EventDateDto> getSectionWideEvents(long schoolId, long schoolYearId, List<Long> sectionIds) {
		List<EventDateProjection> eventDateList = eventRepository.getSectionWideEvents(schoolId, schoolYearId,
				sectionIds, DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> eventDateDtoList = eventDateList.stream()
				.map(event -> modelMapper.map(event, EventDateDto.class))
				.collect(Collectors.toList());
		return eventDateDtoList;
	}

	@Override
	public List<EventDateDto> getSchoolWideEvents(long schoolId, long schoolYearId) {
		List<EventDateProjection> eventDateList = eventRepository.getSchoolWideEvents(schoolId, schoolYearId,
				DateUtil.getCurrentDateMinusMonths( 6 ), DateUtil.getCurrentDatePlusMonths( 6 ));
		List<EventDateDto> eventDateDtoList = eventDateList.stream()
				.map(event -> modelMapper.map(event, EventDateDto.class))
				.collect(Collectors.toList());
		return eventDateDtoList;
	}
	
	@Override
	public void deleteSchoolEvent(long eventId) {
		eventRepository.deleteById(eventId);
	}
}
