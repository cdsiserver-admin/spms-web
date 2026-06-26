package com.cdsi.spms.model;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.rest.core.config.Projection;

@Projection(name = "withAdviser", types = Section.class)
public interface SectionProjection {

	@Value("#{target.sectionId}")
	long getId();
	long getSchoolId();
	String getSectionName();
	String getSectionClassUrl();
	@Value("#{target.getAdviser().getFullName()}")
	String getAdviser();
}
