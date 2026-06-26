package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.stereotype.Repository;

import com.cdsi.spms.model.TeacherSubject;

import javassist.NotFoundException;

@RepositoryRestResource(exported = false)
@Repository
public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, Long> {

	TeacherSubject findBySectionIdAndTeacherSubjectId(long sectionId, long teacherSubjectId);
	List<TeacherSubject> findBySectionId(long sectionId) throws NotFoundException;
	List<TeacherSubject> findByTeacherId(long teacherId) throws NotFoundException;
	List<TeacherSubject> findBySubjectId(long subjectId) throws NotFoundException;
	TeacherSubject findBySubjectIdAndSectionId(long subjectId, long sectionId) throws NotFoundException;

	@Query(nativeQuery = true, value = "SELECT DISTINCT(sectionId) FROM teachersubject WHERE status = 'A' AND " +
			"teacherId = :teacherId ")
	List<Long> getSectionIdsByTeacherId(long teacherId);
}
