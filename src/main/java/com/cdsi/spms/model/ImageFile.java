package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ImageFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long imageId;
    private long schoolId;
    private long userId;
    private String userRole;
    @NotBlank
    private String fileFormat;
    @NotBlank
    private String filename;
    @NotBlank
    private String originalFilename;
    @Size(max = 50)
    private String type;
    private long projectId;
    private long homeworkId;
    private long examId;
    
    public ImageFile(long imageId, long schoolId, long userId, String userRole,
            String fileFormat, String filename, String originalFilename) {
        this.imageId = imageId;
        this.schoolId = schoolId;
        this.userId = userId;
        this.userRole = userRole;
        this.fileFormat = fileFormat;
        this.filename = filename;
        this.originalFilename = originalFilename;
    }
}
