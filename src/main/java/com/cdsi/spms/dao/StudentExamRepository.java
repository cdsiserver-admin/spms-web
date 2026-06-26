package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentExam;
import com.cdsi.spms.model.StudentProject;

@RepositoryRestResource(exported = false)
public interface StudentExamRepository extends JpaRepository<StudentExam, Long> {

	List<StudentExam> findAllByStudentId(long studentId);
	StudentExam findByStudentExamId(long studentExamId);
	
	@Query(nativeQuery = true, value = "select se.studentExamId,se.schoolYearId,se.score,se.sectionId,se.status, e.examId,e.description,e.examType,e.schoolId,e.subjectId,e.teacherId,e.title from studentexam se, exam e where se.studentId = :studentId and se.examId = e.examId;")
	List<Object[]> selectAllByStudentId(long studentId);
	List<StudentExam> findByExamIdAndSchoolYearId(long studentId, long schoolYearId);
	List<StudentExam> findByExamIdAndSectionIdAndSchoolYearId(long examId, long sectionId, long schoolYearId);
	List<StudentExam> findByExamIdAndStudentIdAndSchoolYearId(long examId, long studentId, long schoolYearId);
	
	@Query(nativeQuery = true, value = "SELECT 'E' AS 'type', se.studentId AS 'studentId', SUM( CASE WHEN se.status = 'Taken' THEN 1 ELSE 0 END ) AS 'totalCompleted', " + 
			"COUNT( se.status ) AS 'totalCount' FROM studentexam se WHERE se.schoolYearId = :schoolYearId AND se.studentId IN ( :studentIds ) GROUP BY se.studentId;")
	public List<StudentEHPSummaryProjection> getStudentExamSummary(long schoolYearId, List<Long> studentIds);
	
	@Query(nativeQuery = true, value = "SELECT 'H' AS 'type', se.studentId AS 'studentId', SUM( CASE WHEN se.status = 'Taken' THEN 1 ELSE 0 END) AS 'totalCompleted', " + 
			"COUNT( se.status ) AS 'totalCount' FROM studentexam as se, exam as e WHERE se.examId = e.examId AND "
			+ "se.schoolYearId = :schoolYearId AND se.studentId = :studentId AND e.subjectId = :subjectId ;")
	public StudentEHPSummaryProjection getStudentExamSummaryBySubject(long schoolYearId, long studentId, long subjectId);

	@Query(nativeQuery = true, value = "SELECT 'E' as type, se.examId as id, se.studentId as studentId, se.examDate as startDateRange "
			+ "FROM studentexam se WHERE se.schoolYearId = :schoolYearId AND se.studentId IN ( :studentIds ) AND "
			+ "se.examDate BETWEEN :startDateRange AND :endDateRange ;")
	public List<EventDateProjection> getStudentExamEventsForStudentParentRole(long schoolYearId, List<Long> studentIds, String startDateRange, String endDateRange);
	
	@Query(nativeQuery = true, value = "SELECT 'E' as type, se.examId as id, se.studentId as studentId, se.sectionId as sectionId, "
			+ "se.examDate as startDateRange FROM studentexam se WHERE se.schoolYearId = :schoolYearId AND se.sectionId IN ( :sectionIds ) AND "
			+ "( (se.studentId = 0 AND se.assignmentType = 'S') OR se.assignmentType = 'I' ) AND se.examDate BETWEEN :startDateRange AND :endDateRange ;")
	public List<EventDateProjection> getStudentExamEventsForTeacherRole(long schoolYearId, List<Long> sectionIds, String startDateRange, String endDateRange);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studentexam WHERE sectionId = :sectionId AND examId = :examId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId" )
	public void deleteStudentExamAssignment(long sectionId, long examId, String assignmentType, long schoolYearId);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studentexam WHERE sectionId = :sectionId AND examId = :examId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId AND studentId = :studentId" )
	public void deleteStudentExamAssignmentByStudent(long sectionId, long examId, String assignmentType, long schoolYearId, long studentId);
}
