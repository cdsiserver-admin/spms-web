package com.cdsi.spms.service;

import java.util.List;

import org.springframework.dao.DataAccessException;

import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.dto.SimplifyStudentDto;
import com.cdsi.spms.dto.StudentDto;

import javassist.NotFoundException;

public interface StudentService {

	StudentDto save(StudentDto studentDto) throws DataAccessException;
	List<StudentDto> findAllBySchoolId(long schoolId);
	List<StudentDto> findBySchoolIdAndNotIn(long schoolId);
	StudentDto findByLrnId(long schoolId, String lrnId) throws NotFoundException;
	StudentDto findByUsername(long schoolId, String username) throws NotFoundException;
	
	public StudentDto findByStudentId(long studentId) throws NotFoundException;
	
	public FullNameDto getFullNameByStudentId(long studentId);
	
	public List<SimplifyStudentDto> getStudentListBySchoolId(long schoolId);
}
