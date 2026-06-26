package com.cdsi.spms.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cdsi.spms.dao.SchoolRepository;
import com.cdsi.spms.model.School;

@Service
public class SchoolServiceImpl implements SchoolService {

	@Autowired
	private SchoolRepository schoolRepository;
	
	public void setSchoolDao(SchoolRepository schoolRepository) {
		this.schoolRepository = schoolRepository;
	}
	
	@Override
	public School save(School school) {
		return schoolRepository.save(school);
	}

	@Override
	public List<School> findAll() {
		return schoolRepository.findAll();
	}

}
