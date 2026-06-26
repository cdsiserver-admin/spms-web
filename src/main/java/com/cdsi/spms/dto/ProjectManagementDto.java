package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class ProjectManagementDto {

	private TeacherDto teacherDto;
    private List<ProjectDto> projectList;
    
}
