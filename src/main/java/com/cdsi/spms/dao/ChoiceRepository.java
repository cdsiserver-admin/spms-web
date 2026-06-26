package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.Choice;

import javassist.NotFoundException;

@RepositoryRestResource(exported = false)
public interface ChoiceRepository extends JpaRepository<Choice, Long> {
	
	List<Choice> findAllByQuestionnaireId(long questionnaireId) throws NotFoundException;
}
