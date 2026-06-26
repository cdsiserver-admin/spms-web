package com.cdsi.spms.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProjectFileUploadDto {

    private MultipartFile[] projectFile;
    private long schoolId;
    private long actorId;
    private long projectId;
    private long studentProjectId;
}
