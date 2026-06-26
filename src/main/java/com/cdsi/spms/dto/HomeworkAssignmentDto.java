package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class HomeworkAssignmentDto {

	private TeacherDto teacherDto;
    private List<StudentHomeworkDto> homeworkAssignmentList;
    
}
