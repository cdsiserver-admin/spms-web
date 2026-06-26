package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.SectionDto;

public interface SectionService {

	SectionDto save(SectionDto section);
	List<SectionDto> findAllBySchoolId(Long schoolId);
	SectionDto findBySectionId(Long sectionId);

	String getSectionNameBySectionId(long sectionId);

	List<SectionDto> findBySectionIdIn(List<Long> sectionIdList);
}
