package com.cdsi.spms.dto;

import java.util.List;
import lombok.Data;

@Data
public class StudentDashboardDto {
        
    private List<TeacherSubjectDto> sectionSubjectList;
    private List<NeedsAttentionDto> needsAttentionList;
    
}
