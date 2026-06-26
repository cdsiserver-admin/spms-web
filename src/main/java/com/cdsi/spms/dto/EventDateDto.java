package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class EventDateDto {
	
	private long id;
	private long studentId;
	private long sectionId;
	
	private String type;
	private String title;
	
	private String startDateRange;
	private String endDateRange;

}
