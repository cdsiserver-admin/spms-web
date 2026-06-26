package com.cdsi.spms.model;

public interface StudentEHPSummaryProjection {
	
	public Long getStudentId();
	
	// E - Exam, P - Project, H - Homework
	public String getType();
	
	public Integer getTotalCompleted();
	
	public Integer getTotalCount();
	
}
