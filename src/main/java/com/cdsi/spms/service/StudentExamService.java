package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.EventDateDto;
import com.cdsi.spms.dto.StudentEHPSummaryDto;
import com.cdsi.spms.dto.StudentExamDto;
import com.cdsi.spms.dto.StudentProjectDto;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentExam;
import com.cdsi.spms.model.StudentProject;

public interface StudentExamService {

	StudentExamDto save(StudentExamDto studentExam);
	StudentExamDto findByStudentExamId(long studentExamId);
	List<StudentExamDto> saveAll(List<StudentExamDto> studentExamList);
	List<StudentExamDto> findAllByStudentId(long teacherId);
	List<StudentExamDto> findByExamIdAndSchoolYearId(long studentId, long schoolYearId);
	List<StudentExamDto> findByExamIdAndSectionIdAndSchoolYearId(long examId, long sectionId, long schoolYearId);
	List<StudentExamDto> findByExamIdAndStudentIdAndSchoolYearId(long examId, long studentId, long schoolYearId);
	List<StudentEHPSummaryDto> getStudentExamSummary( long schoolYearId, List<Long> studentIds);
	StudentEHPSummaryDto getStudentExamSummaryBySubject(long schoolYearId, long studentId, long subjectId);
	List<EventDateDto> getStudentExamEventsForStudentParentRole(long schoolYearId, List<Long> studentIdList);
	List<EventDateDto> getStudentExamEventsForTeacherRole(long schoolYearId, List<Long> sectionIdList);
	public void deleteStudentExamAssignment(long sectionId, long examId, String assignmentType, long schoolYearId);
	public void deleteStudentExamAssignmentByStudent(long sectionId, long examId, String assignmentType, long schoolYearId, long studentId);
}
