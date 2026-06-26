package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class HomeworkManagementDto {

	private TeacherDto teacherDto;
    private List<HomeworkDto> homeworkList;
    
}
