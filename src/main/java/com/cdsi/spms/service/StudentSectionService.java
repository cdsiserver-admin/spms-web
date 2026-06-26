package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.StudentSectionDto;

public interface StudentSectionService {

	StudentSectionDto save(StudentSectionDto studentSectionDto);
	StudentSectionDto findByStudentIdAndSchoolYearId(long studentId, long schoolYearId);
	List<StudentSectionDto> findByStudentId(Long studentId);
	List<StudentSectionDto> findBySectionId(Long sectionId);
	List<StudentSectionDto> findAllBySchoolYearIdAndSectionId(long schoolYearId, long sectionId);
	List<Long> getSectionIdsByStudentIds(long schoolYearId, List<Long> studentIds);
	void delete(long studentSectionId);
}
