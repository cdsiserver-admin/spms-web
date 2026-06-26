package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class ExamAssignmentDto {

	private TeacherDto teacherDto;
    private List<StudentExamDto> examAssignmentList;
    
}
