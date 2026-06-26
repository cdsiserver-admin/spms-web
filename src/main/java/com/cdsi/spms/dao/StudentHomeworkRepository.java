package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentHomework;

@RepositoryRestResource(exported = false)
public interface StudentHomeworkRepository extends JpaRepository<StudentHomework, Long> {

	StudentHomework findByStudentHomeworkId(long studentHomeworkId);
	
	List<StudentHomework> findByStudentId(long studentId);
	
	List<StudentHomework> findByHomeworkIdAndSchoolYearId(long homeworkId, long schoolYearId);
	
	List<StudentHomework> findByHomeworkIdAndSectionIdAndSchoolYearId(long homeworkId, long sectionId, long schoolYearId);
	
	List<StudentHomework> findByHomeworkIdAndStudentIdAndSchoolYearId(long homeworkId, long studentId, long schoolYearId);
	
	@Query(nativeQuery = true, value = "SELECT sa.studentHomeworkId,"
			+ " a.homeworkId, a.homeworkTitle, a.homeworkDescription, a.schoolId, a.subjectId, a.teacherId"
			+ " FROM studenthomework sa, homework a"
			+ " WHERE sa.studentId = :studentId AND sa.homeworkId = a.homeworkId;")
	List<Object[]> selectHomeworksByStudentId(long studentId);
	
	
	@Query(nativeQuery = true, value = "SELECT 'H' AS 'type', sh.studentId AS 'studentId', SUM( CASE WHEN sh.status = 'Submitted' THEN 1 ELSE 0 END) AS 'totalCompleted', " + 
			"COUNT( sh.status ) AS 'totalCount' FROM studenthomework sh WHERE sh.schoolYearId = :schoolYearId AND sh.studentId IN ( :studentIds ) GROUP BY sh.studentId;")
	public List<StudentEHPSummaryProjection> getStudentHomeworkSummary(Long schoolYearId, List<Long> studentIds);
	
	@Query(nativeQuery = true, value = "SELECT 'H' AS 'type', sh.studentId AS 'studentId', SUM( CASE WHEN sh.status = 'Submitted' THEN 1 ELSE 0 END) AS 'totalCompleted', " + 
			"COUNT( sh.status ) AS 'totalCount' FROM studenthomework as sh, homework as h WHERE sh.homeworkId = h.homeworkId AND "
			+ "sh.schoolYearId = :schoolYearId AND sh.studentId = :studentId AND h.subjectId = :subjectId ;")
	public StudentEHPSummaryProjection getStudentHomeworkSummaryBySubject(Long schoolYearId, Long studentId, Long subjectId);
	
	@Query(nativeQuery = true, value = "SELECT 'H' as type, sh.homeworkId as id, sh.studentId as studentId, sh.submissionDate as startDateRange "
			+ "FROM studenthomework sh WHERE sh.schoolYearId = :schoolYearId AND sh.studentId IN ( :studentIds ) AND "
			+ "sh.submissionDate BETWEEN :startDateRange AND :endDateRange ;")
	public List<EventDateProjection> getStudentHomeworkEventsForStudentParentRole(long schoolYearId, List<Long> studentIds, String startDateRange, String endDateRange);
	
	@Query(nativeQuery = true, value = "SELECT 'H' as type, sh.homeworkId as id, sh.studentId as studentId, sh.sectionId as sectionId, "
			+ "sh.submissionDate as startDateRange FROM studenthomework sh WHERE sh.schoolYearId = :schoolYearId AND sh.sectionId IN ( :sectionIds ) AND "
			+ "( (sh.studentId = 0 AND sh.assignmentType = 'S') OR sh.assignmentType = 'I' ) AND sh.submissionDate BETWEEN :startDateRange AND :endDateRange ;")
	public List<EventDateProjection> getStudentHomeworkEventsForTeacherRole(long schoolYearId, List<Long> sectionIds, String startDateRange, String endDateRange);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studenthomework WHERE sectionId = :sectionId AND homeworkId = :homeworkId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId" )
	public void deleteStudentHomeWorkAssignment(long sectionId, long homeworkId, String assignmentType, long schoolYearId);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studenthomework WHERE sectionId = :sectionId AND homeworkId = :homeworkId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId AND studentId = :studentId" )
	public void deleteStudentHomeWorkAssignmentByStudent(long sectionId, long homeworkId, String assignmentType, long schoolYearId, long studentId);
	
}
    