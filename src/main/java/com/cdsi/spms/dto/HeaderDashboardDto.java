package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class HeaderDashboardDto {

	private String pageHeaderTitle;
	private int totalProjects;
	private int totalExams;
	private int totalHomeworks;
	private int totalProjectsSubmitted;
	private int totalExamsSubmitted;
	private int totalHomeworksSubmitted;
}
