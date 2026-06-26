package com.cdsi.spms.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HomeworkFileUploadDto {

    private MultipartFile[] homeworkFile;
    private long schoolId;
    private long actorId;
    private long homeworkId;
    private long studentHomeworkId;
}
