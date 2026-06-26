package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentProjectDto;

public interface StudentProjectService {

	StudentProjectDto save(StudentProjectDto studentProject);
	StudentProjectDto findByStudentProjectId(long studentProjectId);
	List<StudentProjectDto> saveAll(List<StudentProjectDto> studentProjectList);
	List<StudentProjectDto> findByStudentId(long studentId);
	List<StudentProjectDto> findByProjectIdAndSchoolYearId(long projectId, long schoolYearId);
	List<StudentProjectDto> findByProjectIdAndSectionIdAndSchoolYearId(long projectId, long sectionId, long schoolYearId);
	List<StudentProjectDto> findByProjectIdAndStudentIdAndSchoolYearId(long projectId, long studentId, long schoolYearId);
	List<Object[]> selectProjectsByStudentId(long studentId);
	List<StudentEHPSummaryDto> getStudentProjectSummary( long schoolYearId, List<Long> studentIds);
	StudentEHPSummaryDto getStudentProjectSummaryBySubject(long schoolYearId, long studentId, long subjectId);
	List<EventDateDto> getStudentProjectEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList);
	List<EventDateDto> getStudentProjectEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList);
	void deleteStudentProjectAssignment(long sectionId, long homeworkId, String assignmentType, long schoolYearId);
	void deleteStudentProjectAssignmentByStudent(long sectionId, long homeworkId, String assignmentType, long schoolYearId, long studentId);
}
