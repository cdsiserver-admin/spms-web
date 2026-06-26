package com.cdsi.spms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdsi.spms.dao.MessageRepository;
import com.cdsi.spms.dao.MessageThreadRepository;
import com.cdsi.spms.dto.MessageDto;
import com.cdsi.spms.dto.MessageThreadDto;
import com.cdsi.spms.model.Message;
import com.cdsi.spms.model.MessageThread;

@Service
public class MessageServiceImpl implements MessageService {

	private ModelMapper modelMapper;
	private MessageThreadRepository messageThreadRepository;
	private MessageRepository messageRepository;
	@Autowired
	public void setModelMapper(ModelMapper mapper) {
		this.modelMapper = mapper;
	}
	@Autowired
	public void setMessageThreadRepository(MessageThreadRepository repo) {
		this.messageThreadRepository = repo;
	}
	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		this.messageRepository = repo;
	}
	
	@Override
	public MessageThreadDto saveMessageThread(MessageThreadDto messageThreadDto) {
		MessageThread thread = modelMapper.map(messageThreadDto, MessageThread.class);
		MessageThread threadResult = messageThreadRepository.save(thread);
		MessageThreadDto threadResultDto = modelMapper.map(threadResult, MessageThreadDto.class);
		return threadResultDto;
	}

	@Override
	public MessageThreadDto findMessageThreadById(long threadId) {
		MessageThread thread = messageThreadRepository.findById(threadId).orElseGet(MessageThread::new);
		MessageThreadDto threadResultDto = modelMapper.map(thread, MessageThreadDto.class);
		return threadResultDto;
	}

	@Override
	public MessageDto save(MessageDto messageDto) {
		Message entity = modelMapper.map(messageDto, Message.class);
		Message msg = messageRepository.save(entity);
		MessageDto dto = modelMapper.map(msg, MessageDto.class);
		return dto;
	}

	@Override
	public List<MessageDto> findAllByMessageThreadId(long messageThreadId) {
		List<Message> messages = new ArrayList<>();
		List<MessageDto> dtos = messages.stream()
				.map(entity -> modelMapper.map(entity, MessageDto.class))
				.collect(Collectors.toList());
		return dtos;
	}

}
