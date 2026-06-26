package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class ProjectAssignmentDto {

	private TeacherDto teacherDto;
    private List<StudentProjectDto> projectAssignmentList;
    
}
