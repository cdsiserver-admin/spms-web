package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.HomeworkDto;

import javassist.NotFoundException;

public interface HomeworkService {

	HomeworkDto save(HomeworkDto homeworkDto) throws Exception;
	List<HomeworkDto> findBySchoolId(long schoolId);
	List<HomeworkDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
	HomeworkDto findByHomeworkId(long homeworkId) throws NotFoundException;

	String getHomewokTitle(long homeworkId);
}
