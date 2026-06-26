package com.cdsi.spms.model;

public interface EventDateProjection {

	public Long getId(); // examId/ homeworkId/ projectId/ eventId
	public Long getStudentId();
	public Long getSectionId();
	
	// E - Exam, P - Project, H - Homework, SE - Section Wide, SC - School Wide
	public String getType();
	public String getTitle();
	
	public String getStartDateRange();
	public String getEndDateRange();
	
}
