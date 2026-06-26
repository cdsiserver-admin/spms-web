package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class NeedsAttentionDto {

	private long sectionId;
	private long subjectId;
	private long schoolYearId;
	private long studentId;
	private long teacherId;
	
	private String subjectName;
	private String subjectIconLabel;
	
	private String sectionName;
	private String sectionIconLabel;
	
	private String studentName;
	private String studentIconLabel;
	
	private String teacherName;
	private String teacherIconLabel;
	
	private String itemType;
	private String itemDate;
	private String itemStatus;
	private String itemTitle;
	private long itemId;
}
