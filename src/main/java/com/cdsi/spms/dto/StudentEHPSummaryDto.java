package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class StudentEHPSummaryDto implements Comparable<StudentEHPSummaryDto> {

	private long studentId;
	private String type;
	
	private int totalCompleted;
	private int totalCount;
	
	private String summaryDesc;
	private String percentComplete;
	
	
	@Override
	public int compareTo(StudentEHPSummaryDto studentSummary) {
		
		if(studentSummary == null) {
			return -1;
		}
		
		
		if(this.studentId == studentSummary.getStudentId()) {
			return 0;
		} else if(this.studentId > studentSummary.getStudentId()) {
			return 1;
		} else {
			return -1;
		}
	}
	
}
