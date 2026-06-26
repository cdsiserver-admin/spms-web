package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.SubjectDto;

import javassist.NotFoundException;

public interface SubjectService {

	SubjectDto save(SubjectDto subjectDto) throws Exception;
	List<SubjectDto> findAllBySchoolId(long schoolId) throws NotFoundException;
	List<SubjectDto> findAllBySchoolIdAndSubjectIdNotInTeacherSubject(long schoolId, long sectionId);
	SubjectDto findBySubjectName(String subjectName) throws NotFoundException;
	SubjectDto findBySubjectId(Long subjectId) throws NotFoundException;
}
