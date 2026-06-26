package com.cdsi.spms.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.cdsi.spms.dto.ParentStudentDto;

public interface ParentStudentService {
	// Parent-Student Relationship
	List<ParentStudentDto> findAll(Pageable pageable) throws Exception;
	ParentStudentDto save(ParentStudentDto parentStudentDto) throws Exception;
	List<ParentStudentDto> findByParentId(long parentId) throws Exception;
	List<Long> getChildrenStudentIdByParentId(long parentId);
	List<ParentStudentDto> findAllBySchoolIdAndStudentId(long schoolId, long studentId);
}
