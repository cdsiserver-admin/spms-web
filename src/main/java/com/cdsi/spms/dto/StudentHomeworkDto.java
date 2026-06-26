package com.cdsi.spms.dto;

import java.util.List;

import lombok.Data;

@Data
public class StudentHomeworkDto {

	private Long studentHomeworkId;
	private Long homeworkId;
	private Long studentId;
	private Long schoolYearId;
	private Long sectionId;
	private String assignmentType;
	private String status;
	private String submissionDate;
	private Integer score;
	private Integer passingScore;
	private Integer highestScore;
	private String scoreStatus;
	private Long messageThreadId;
	
	private String assignmentTypeName;
	private String homeworkTitle;
	private String subjectName;
	private String sectionName;
	private String assignedTo;
	private boolean checked;
	private boolean hasAttachments;
	
	
	private List<String> initialPreview;
	private List<InitialPreviewConfig> initialPreviewConfig;
}
