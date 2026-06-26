package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.ProjectDto;

import javassist.NotFoundException;

public interface ProjectService {

	ProjectDto save(ProjectDto projectDto) throws Exception;
	List<ProjectDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId);
	ProjectDto findByProjectId(long projectId) throws NotFoundException;

	String getProjectTitle(long projectId);
}
