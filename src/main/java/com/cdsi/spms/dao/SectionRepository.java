package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.Section;
import com.cdsi.spms.model.SectionProjection;

@RepositoryRestResource(excerptProjection = SectionProjection.class)
public interface SectionRepository extends JpaRepository<Section, Long> {

	List<Section> findAllBySchoolId(long schoolId);
	Section findBySectionId(long sectionId);
	
	@Query( nativeQuery = true, value = "SELECT sectionName FROM section WHERE sectionId = :sectionId" )
	public String getSectionNameBySectionId(long sectionId);

	List<Section> findBySectionIdIn(List<Long> sectionIds);
}
