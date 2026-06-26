package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class TeacherFileDto {
    
	private long teacherfileId;
    private long schoolId;
    private long teacherId;
    private long subjectId;
    
    private String subjectName;   
    private String fileFormat;    
    private String filename;    
    private String originalFilename;    
    private String type;
    
    private String jsonObj;
    
    public TeacherFileDto() {
    	super();
    }
    
}
