package com.cdsi.spms.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.cdsi.spms.model.Message;
import com.cdsi.spms.model.MessageThreadParticipant;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.Data;

@Data
public class MessageThreadDto {

	private long messageThreadId;
	private String subject;
	private String category;
	private String senderStr;
	private String receiverStr;
	@JsonFormat(pattern="EEEE, MMM d, yyyy HH:mm a")
	private LocalDateTime lastUpdated;
	private long schoolId;
	private long schoolYearId;
	
	@JsonManagedReference
	private List<MessageThreadParticipant> participants;
	@JsonManagedReference
	private List<Message> messages;
}
