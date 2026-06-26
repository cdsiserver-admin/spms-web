package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cdsi.spms.model.Subject;

import javassist.NotFoundException;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

	List<Subject> findAllBySchoolId(long schoolId);
	
	@Query("select s from Subject s where s.schoolId = ?1 and s.subjectId not in (select subjectId from TeacherSubject where sectionId = ?2)")
	List<Subject> findAllBySchoolIdAndSubjectIdNotInTeacherSubject(long schoolId, long sectionId);

	Subject findBySubjectId(Long subjectId) throws NotFoundException;
	Subject findBySubjectName(String subjectName) throws NotFoundException;
}
