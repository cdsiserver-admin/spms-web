package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.SectionSubjectDto;

public interface SectionSubjectService {

	SectionSubjectDto save(SectionSubjectDto sectionSubjectDto);
	List<SectionSubjectDto> findBySectionId(long sectionId);
	List<SectionSubjectDto> findBySubjectId(long subjectId);
	List<SectionSubjectDto> findBySectionIdAndSubjectId(long sectionId, long subjectId);
}
