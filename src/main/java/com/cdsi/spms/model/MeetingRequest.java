package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class MeetingRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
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
