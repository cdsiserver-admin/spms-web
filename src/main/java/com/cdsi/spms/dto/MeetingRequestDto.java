package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class MeetingRequestDto {

	private Long requestId;
	private Long schoolId;
	private Long schooYearId;
	private Long parentId;
	private Long proponentId;
	private String requestType;
	private String dateOfMeeting;
	private String agendaMessage;
	private String status;
	
}
