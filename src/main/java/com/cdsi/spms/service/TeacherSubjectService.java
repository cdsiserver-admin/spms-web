package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.TeacherSubjectDto;

import javassist.NotFoundException;

public interface TeacherSubjectService {

	TeacherSubjectDto save(TeacherSubjectDto teacherSubject);
	TeacherSubjectDto findBySectionIdAndTeacherSubjectId(long sectionId, long teacherSubjectId);
	List<TeacherSubjectDto> findBySectionId(long sectionId) throws NotFoundException;
	List<TeacherSubjectDto> findByTeacherId(long teacherId) throws NotFoundException;
	List<TeacherSubjectDto> findBySubjectId(long subjectId) throws NotFoundException;
	TeacherSubjectDto findBySubjectIdAndSectionId(long subjectId, long sectionId) throws NotFoundException;
    List<TeacherSubjectDto> saveAll(List<TeacherSubjectDto> teacherSubjects);

    List<Long> getSectionIdsByTeacherId(long teacherId);
}
