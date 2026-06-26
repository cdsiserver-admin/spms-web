package com.cdsi.spms.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.cdsi.spms.dto.SchoolYearDto;

public interface SchoolYearService {
	
	public List<SchoolYearDto> findAll(Pageable pageable) throws Exception;
	public SchoolYearDto save(SchoolYearDto schoolYear) throws Exception;
	public SchoolYearDto findById(long schoolYearId) throws Exception;
	public SchoolYearDto findByStatusAndSchoolId(String status, long schoolId);
}
