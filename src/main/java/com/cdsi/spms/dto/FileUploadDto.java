package com.cdsi.spms.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class FileUploadDto {

    private MultipartFile profilePhoto;
    private long schoolId;
    private String actorType;
    private long actorId;
}
