package com.cdsi.spms.dto;

import lombok.Data;

@Data
public class MessageDto {

	private long messageId;
	private long messageThreadId;
	private String content;
	private String actorId;
}
