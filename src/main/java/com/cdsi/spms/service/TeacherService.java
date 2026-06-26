package com.cdsi.spms.service;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.cdsi.spms.dto.TeacherDto;

import javassist.NotFoundException;

public interface TeacherService {

	TeacherDto save(TeacherDto teacherDto) throws DataAccessException;
	List<TeacherDto> findAllBySchoolId(long schoolId);
	List<TeacherDto> findBySchoolIdAndTeacherIdNotInTeacherSubject(long schoolId, long sectionId);
	List<TeacherDto> findBySchoolIdAndTeacherIdNotInSection(long schoolId);
	TeacherDto findByUsername(long schoolId, String username) throws NotFoundException;
	TeacherDto findByTeacherId(long teacherId) throws NotFoundException;
}
