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
public class TeacherFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long teacherfileId;
    private long schoolId;
    private long teacherId;
    private long subjectId;
    @NotBlank
    private String fileFormat;
    @NotBlank
    private String filename;
    @NotBlank
    private String originalFilename;
    @Size(max = 50)
    private String type;
    
    public TeacherFile(long teacherfileId, long schoolId, long teacherId, long subjectId,
            String fileFormat, String filename, String originalFilename) {
        this.teacherfileId = teacherfileId;
        this.schoolId = schoolId;
        this.teacherId = teacherId;
        this.subjectId = subjectId;
        this.fileFormat = fileFormat;
        this.filename = filename;
        this.originalFilename = originalFilename;
    }
}
