package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.Questionnaire;

import javassist.NotFoundException;

@RepositoryRestResource(exported = false)
public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {
	
	List<Questionnaire> findAllByExamId(long examId);
}
