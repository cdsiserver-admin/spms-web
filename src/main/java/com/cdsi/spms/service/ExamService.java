package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.ProjectDto;

import javassist.NotFoundException;

public interface ExamService {

	ExamDto save(ExamDto exam);
	List<ExamDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
	ExamDto findByExamId(long examId) throws NotFoundException;

	String getExamTitle(long examId);
}
