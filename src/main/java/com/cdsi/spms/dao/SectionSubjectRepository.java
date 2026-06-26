package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.SectionSubject;

@RepositoryRestResource(exported = false)
public interface SectionSubjectRepository extends JpaRepository<SectionSubject, Long> {

	List<SectionSubject> findAllBySectionId(long sectionId);
	List<SectionSubject> findAllBySubjectId(long subjectId);
	List<SectionSubject> findBySectionIdAndSubjectId(long sectionId, long subjectId);
}
