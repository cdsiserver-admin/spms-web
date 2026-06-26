package com.cdsi.spms.service;

import java.util.List;
import com.cdsi.spms.model.School;

public interface SchoolService {

	School save(School school);

	List<School> findAll();
}
