package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class ExamManagementDto {

	private TeacherDto teacherDto;
    private List<ExamDto> examList;
    
}
