package com.cdsi.spms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.ProjectRepository;
import com.cdsi.spms.dto.ExamDto;
import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.model.Homework;
import com.cdsi.spms.model.Project;

import javassist.NotFoundException;

@Service
public class ProjectServiceImpl implements ProjectService {

	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private ProjectRepository projectRepository;
	
	@Override
	public ProjectDto save(ProjectDto projectDto) throws Exception {
		Project project = modelMapper.map(projectDto, Project.class);
		Project projectResult = projectRepository.save(project);
		ProjectDto resultDto = modelMapper.map(projectResult, ProjectDto.class);
		
		return resultDto;
	}
	
	@Override
	public List<ProjectDto> findBySchoolIdAndTeacherId(long schoolId, long teacherId) {
		List<Project> projects = projectRepository.findBySchoolIdAndTeacherId(schoolId, teacherId);
		List<ProjectDto> projectDtos = projects.stream()
				.map(project -> modelMapper.map(project, ProjectDto.class))
				.collect(Collectors.toList());
		return projectDtos;
	}

	@Override
	public ProjectDto findByProjectId(long projectId) throws NotFoundException {
		Project entity = projectRepository.findById(projectId).orElseThrow(() -> {return new NotFoundException(null);}); 
		ProjectDto dto = modelMapper.map(entity, ProjectDto.class);
		return dto;
	}

	@Override
	public String getProjectTitle(long projectId) {
		return projectRepository.getProjectTitle(projectId);
	}
}
