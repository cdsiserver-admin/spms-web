package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.Exam;

@RepositoryRestResource(exported = false)
public interface ExamRepository extends JpaRepository<Exam, Long> {
	
	List<Exam> findAllBySchoolIdAndTeacherId(long schoolId, long teacherId);
	
	@Query( nativeQuery = true, value = "SELECT examTitle FROM exam WHERE examId = :examId" )
	public String getExamTitle(long examId);
}
