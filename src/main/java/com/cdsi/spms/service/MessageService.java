package com.cdsi.spms.service;

import java.util.List;

import com.cdsi.spms.dto.MessageDto;
import com.cdsi.spms.dto.MessageThreadDto;

public interface MessageService {

	MessageThreadDto saveMessageThread(MessageThreadDto messageThreadDto);
	MessageThreadDto findMessageThreadById(long threadId);
	
	MessageDto save(MessageDto messageDto);
	List<MessageDto> findAllByMessageThreadId(long messageThreadId);
}
