package com.cdsi.spms.dao;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.EventDateProjection;
import com.cdsi.spms.model.StudentEHPSummaryProjection;
import com.cdsi.spms.model.StudentProject;

@RepositoryRestResource(exported = false)
public interface StudentProjectRepository extends JpaRepository<StudentProject, Long> {

	List<StudentProject> findByStudentId(long studentId);
	StudentProject findByStudentProjectId(long studentProjectId);
	List<StudentProject> findByProjectIdAndSchoolYearId(long studentId, long schoolYearId);
	List<StudentProject> findByProjectIdAndSectionIdAndSchoolYearId(long projectId, long sectionId, long schoolYearId);
	List<StudentProject> findByProjectIdAndStudentIdAndSchoolYearId(long projectId, long studentId, long schoolYearId);
	
	@Query(nativeQuery = true, value = "SELECT sp.studentProjectId as 'studentProjectId', sp.status as 'status', sp.score,"
			+ " p.projectId, p.projectTitle, p.projectDescription, p.schoolId, p.subjectId, p.teacherId, p.submissionDate"
			+ " FROM studentproject sp, project p"
			+ " WHERE sp.studentId = :studentId AND sp.projectId = p.projectId;")
	List<Object[]> selectProjectsByStudentId(long studentId);
	
	
	@Query(nativeQuery = true, value = "SELECT 'P' AS 'type', sp.studentId AS 'studentId', SUM( CASE WHEN sp.status = 'Submitted' THEN 1 ELSE 0 END ) AS 'totalCompleted', " + 
			"COUNT( sp.status ) AS 'totalCount' FROM studentproject sp WHERE sp.schoolYearId = :schoolYearId AND sp.studentId IN ( :studentIds ) GROUP BY sp.studentId;")
	List<StudentEHPSummaryProjection> getStudentProjectSummary(Long schoolYearId, List<Long> studentIds);
	
	@Query(nativeQuery = true, value = "SELECT 'H' AS 'type', sp.studentId AS 'studentId', SUM( CASE WHEN sp.status = 'Submitted' THEN 1 ELSE 0 END) AS 'totalCompleted', " + 
			"COUNT( sp.status ) AS 'totalCount' FROM studentproject as sp, project as p WHERE sp.projectId = p.projectId AND "
			+ "sp.schoolYearId = :schoolYearId AND sp.studentId = :studentId AND p.subjectId = :subjectId ;")
	StudentEHPSummaryProjection getStudentProjectSummaryBySubject(Long schoolYearId, Long studentId, Long subjectId);
	
	@Query(nativeQuery = true, value = "SELECT 'P' as type, sp.projectId as id, sp.studentId as studentId, sp.submissionDate as startDateRange "
			+ "FROM studentproject sp WHERE sp.schoolYearId = :schoolYearId AND sp.studentId IN ( :studentIds ) AND "
			+ "sp.submissionDate BETWEEN :startDateRange AND :endDateRange ;")
	List<EventDateProjection> getStudentProjectEventsForStudentParentRole(long schoolYearId, List<Long> studentIds, String startDateRange, String endDateRange);
	
	@Query(nativeQuery = true, value = "SELECT 'P' as type, sp.projectId as id, sp.studentId as studentId, sp.sectionId as sectionId, "
			+ "sp.submissionDate as startDateRange FROM studentproject sp WHERE sp.schoolYearId = :schoolYearId AND sp.sectionId IN ( :sectionIds ) AND "
			+ "( (sp.studentId = 0 AND sp.assignmentType = 'S') OR sp.assignmentType = 'I' ) AND sp.submissionDate BETWEEN :startDateRange AND :endDateRange ;")
	List<EventDateProjection> getStudentProjectEventsForTeacherRole(long schoolYearId, List<Long> sectionIds, String startDateRange, String endDateRange);
	
	@Modifying @Transactional
	@Query(nativeQuery = true, value = "DELETE FROM studentproject WHERE sectionId = :sectionId AND projectId = :projectId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId")
	void deleteStudentProjectAssignment(long sectionId, long projectId, String assignmentType, long schoolYearId);
	
	@Modifying @Transactional
	@Query(nativeQuery = true, value = "DELETE FROM studentproject WHERE sectionId = :sectionId AND projectId = :projectId AND assignmentType = :assignmentType AND schoolYearId = :schoolYearId AND studentId = :studentId")
	void deleteStudentProjectAssignmentByStudent(long sectionId, long projectId, String assignmentType,
			long schoolYearId, long studentId);
}
    