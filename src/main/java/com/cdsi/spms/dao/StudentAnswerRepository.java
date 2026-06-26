package com.cdsi.spms.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.transaction.annotation.Transactional;

import com.cdsi.spms.model.StudentAnswer;

@RepositoryRestResource(exported = false)
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
	StudentAnswer findByQuestionnaireIdAndStudentId(long questionId, long studentId);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studentanswer WHERE sectionId = :sectionId AND examId = :examId AND schoolYearId = :schoolYearId AND studentId = :studentId" )
	public void deleteStudentAnswerByStudent(long sectionId, long examId, long schoolYearId, long studentId);
	
	@Modifying
	@Transactional
	@Query( nativeQuery = true, value = "DELETE FROM studentanswer WHERE sectionId = :sectionId AND examId = :examId AND schoolYearId = :schoolYearId" )
	public void deleteStudentAnswerBySection(long sectionId, long examId, long schoolYearId);
}