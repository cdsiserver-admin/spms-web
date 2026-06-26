package com.cdsi.spms.dto;

import java.util.List;
import lombok.Data;

@Data
public class TeacherDashboardDto {

    private TeacherDto teacherDto;
    private List<TeacherSubjectDto> classList;
	private List<NeedsAttentionDto> needsAttentionList;
    
}
