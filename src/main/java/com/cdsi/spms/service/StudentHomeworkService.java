package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentHomeworkDto;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentHomework;

public interface StudentHomeworkService {

	StudentHomeworkDto findByStudentHomeworkId(long studentHomeworkId);
	StudentHomeworkDto save(StudentHomeworkDto studentHomework);
	List<StudentHomeworkDto> saveAll(List<StudentHomeworkDto> studentHomeworkList);
	List<StudentHomeworkDto> findByStudentId(long studentId);
	List<StudentHomeworkDto> findByHomeworkIdAndSchoolYearId(long homeworkId, long schoolYearId);
	List<StudentHomeworkDto> findByHomeworkIdAndSectionIdAndSchoolYearId(long homeworkId, long sectionId, long schoolYearId);
	List<StudentHomeworkDto> findByHomeworkIdAndStudentIdAndSchoolYearId(long homeworkId, long studentId, long schoolYearId);
	List<Object[]> selectHomeworksByStudentId(long studentId);
	List<StudentEHPSummaryDto> getStudentHomeworkSummary( long schoolYearId, List<Long> studentIds);
	StudentEHPSummaryDto getStudentHomeworkSummaryBySubject(long schoolYearId, long studentId, long subjectId);
	List<EventDateDto> getStudentHomeworkEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList);
	List<EventDateDto> getStudentHomeworkEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList);
	public void deleteStudentHomeWorkAssignment(long sectionId, long homeworkId, String assignmentType, long schoolYearId);
	public void deleteStudentHomeWorkAssignmentByStudent(long sectionId, long homeworkId, String assignmentType, long schoolYearId, long studentId);

}
