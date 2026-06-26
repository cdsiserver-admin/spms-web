package com.cdsi.spms.dao;

import java.util.List;

import com.cdsi.spms.model.EventDateProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.cdsi.spms.model.Event;

import javassist.NotFoundException;


@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
	
	List<Event> findAllBySchoolId(long schoolId);
	List<Event> findBySchoolIdAndSchoolYearIdAndEventTypeAndClassIdIn(long schoolId, long schoolYearId, String eventType, List<Long> classIds);
	Event findByEventId(Long eventId) throws NotFoundException;


	@Query(nativeQuery = true, value = "SELECT e.eventType AS type, e.eventId AS id, e.classId AS sectionId, e.eventName AS title, "
			+ "e.eventDateFrom AS startDateRange, e.eventDateTo AS endDateRange "
			+ "FROM event e WHERE e.schoolId = :schoolId AND e.schoolYearId = :schoolYearId AND e.eventType = 'SE' AND "
			+ "e.classId IN ( :sectionIds ) AND e.eventDateFrom BETWEEN :startDateRange AND :endDateRange ;")
	List<EventDateProjection> getSectionWideEvents( long schoolId, long schoolYearId, List<Long> sectionIds,
															   String startDateRange, String endDateRange );

	@Query(nativeQuery = true, value = "SELECT e.eventType AS type, e.eventId AS id, e.eventName AS title, "
			+ "e.eventDateFrom AS startDateRange, e.eventDateTo AS endDateRange "
			+ "FROM event e WHERE e.schoolId = :schoolId AND e.schoolYearId = :schoolYearId AND e.eventType = 'SC' AND "
			+ "e.eventDateFrom BETWEEN :startDateRange AND :endDateRange ;")
	List<EventDateProjection> getSchoolWideEvents( long schoolId, long schoolYearId, String startDateRange, String endDateRange );

}
