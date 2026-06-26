package com.cdsi.spms.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExamFileUploadDto {

    private MultipartFile[] examFile;
    private long schoolId;
    private long actorId;
    private long examId;
    private long studentExamId;
}
