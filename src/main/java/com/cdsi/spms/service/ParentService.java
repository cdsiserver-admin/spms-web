package com.cdsi.spms.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;

import com.cdsi.spms.dto.FullNameDto;
import com.cdsi.spms.dto.ParentDto;

public interface ParentService {

	// Parent
	ParentDto save(ParentDto parentDto) throws DataAccessException;
	List<ParentDto> findAll(Pageable pageable) throws Exception;
	ParentDto findByUsername(long schoolId, String username) throws Exception;
	ParentDto findByParentId(long parentId) throws Exception;
	
	FullNameDto getFullNameByParentId(long parentId);
	List<ParentDto> findAllBySchoolId(long schoolId);

	// Parent-Student Relationship
//	ParentStudent saveParentStudent(ParentStudentDto parentStudentDto) throws Exception;
//	List<ParentStudent> findAllParentStudent() throws Exception;
}
