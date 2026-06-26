package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.EventDto;
import javassist.NotFoundException;

public interface EventService {

	
	EventDto save(EventDto eventDto);
	List<EventDto> findAllBySchoolId(Long schoolId) throws NotFoundException;
	List<EventDto> findAllEvents(long schoolId, long schoolYearId, String eventType, List<Long> classIds);
	EventDto findByEventId(Long subjectId) throws NotFoundException;
	List<EventDateDto> getSectionWideEvents(long schoolId, long schoolYearId, List<Long> sectionIds);
	List<EventDateDto> getSchoolWideEvents(long schoolId, long schoolYearId);
	void deleteSchoolEvent(long eventId);
}
