package com.cdsi.spms.dto;

import org.springframework.web.multipart.MultipartFile;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeacherFileUploadDto {

    private MultipartFile[] teacherFile;
    private long schoolId;
    private long teacherId;
    private long subjectId;
        
}
