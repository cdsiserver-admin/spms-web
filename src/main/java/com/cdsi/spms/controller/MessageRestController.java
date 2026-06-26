package com.cdsi.spms.controller;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdsi.spms.dao.MessageRepository;
import com.cdsi.spms.dao.MessageThreadParticipantRepository;
import com.cdsi.spms.dao.MessageThreadRepository;
import com.cdsi.spms.dto.MessageDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.Message;
import com.cdsi.spms.model.MessageThread;
import com.cdsi.spms.model.MessageThreadParticipant;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.util.ResponseConstants;

@RestController
public class MessageRestController {

    private MessageThreadRepository messageThreadRepository;
    private MessageThreadParticipantRepository messageThreadParticipantRepository;
    private MessageRepository messageRepository;
    
    @Autowired
    public void setMessageService(
            MessageThreadRepository messageThreadRepository,
            MessageThreadParticipantRepository messageThreadParticipantRepository,
            MessageRepository messageRepository) {
        this.messageThreadRepository = messageThreadRepository;
        this.messageThreadParticipantRepository = messageThreadParticipantRepository;
        this.messageRepository = messageRepository;
    }
    
    @RequestMapping(value = {"/admin/createmessagethread",
            "/teachers/createmessagethread",
            "/students/createmessagethread",
            "/parents/createmessagethread"},
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    // public UXMessage saveNewMessageThread(@RequestBody MessageThreadDto threadDto) {
    public UXMessage saveNewMessageThread(@RequestBody Map<String, Object> threadDto, HttpSession session) {
        UXMessage msg = new UXMessage();
        try {
        	
        	Actor actor = (Actor) session.getAttribute("actorObj");
        	
        	String senderId = actor.getActorRole().substring(0, 1) + actor.getActorId();        	
        	
            MessageThread newThread = new MessageThread();
            newThread.setSchoolId(Long.valueOf((int)threadDto.get("schoolId")));
            newThread.setSchoolYearId(Long.valueOf((int)threadDto.get("schoolYearId")));
            newThread.setCategory((String)threadDto.get("category"));
            newThread.setSubject((String)threadDto.get("subject"));
            newThread.setLastUpdated(Timestamp.valueOf(LocalDateTime.now()));
            MessageThread savedThread = messageThreadRepository.save(newThread);
            
            List<Map<String,Object>> newMessages = (ArrayList<Map<String,Object>>) threadDto.get("messages");
            for (int i = 0; i < newMessages.size(); i++) {
                Message message = new Message();
                message.setActorId(senderId);
                message.setContent((String) newMessages.get(i).get("content"));
                message.setMsgDateTime(Timestamp.valueOf(LocalDateTime.now()));
                message.setMessageThread(savedThread);

                messageRepository.save(message);
            }
            
            List<Map<String,Object>> participants = (ArrayList<Map<String,Object>>) threadDto.get("participants");
            for (int i = 0; i < participants.size(); i++) {
                MessageThreadParticipant p = new MessageThreadParticipant();
                p.setActorId((String) participants.get(i).get("actorId"));
                p.setActorType((String) participants.get(i).get("actorType"));
                if(senderId.equals(p.getActorId())) {
                	p.setReadStatus(true);
                } else {
                	p.setReadStatus(false);
                }
                
                p.setMessageThread(savedThread);
                messageThreadParticipantRepository.save(p);
            }
            
            msg.setCode(ResponseConstants.SUCCESS_CODE);
            msg.setMessage(ResponseConstants.SUCCESS_SAVED);
        } catch (Exception e) {
            msg.setCode(ResponseConstants.ERROR_CODE);
            msg.setMessage(e.getStackTrace().toString());
        }
        // return ResponseEntity.ok(msg);
        return msg;
    }
    
    //@PostMapping("/parents/savemessage")
    @RequestMapping(value = {"/admin/savemessage",
            "/teachers/savemessage",
            "/students/savemessage",
            "/parents/savemessage"},
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UXMessage> saveMessage(@RequestBody MessageDto messageDto, HttpSession session) {
        UXMessage msg = new UXMessage();
        try {
        	
        	Actor actor = (Actor) session.getAttribute("actorObj");
        	
        	String actorId = actor.getActorRole().substring(0, 1) + actor.getActorId();
        	messageDto.setActorId(actorId);
        	
            long messageThreadId = messageDto.getMessageThreadId();
            MessageThread messageThread = messageThreadRepository.findByMessageThreadId(messageThreadId);
            
            Message newMessage = new Message();
            newMessage.setMsgDateTime(Timestamp.valueOf(LocalDateTime.now()));
            newMessage.setContent(messageDto.getContent());
            newMessage.setActorId(messageDto.getActorId());
            newMessage.setMessageThread(messageThread);
            
            messageRepository.save(newMessage);
            
            MessageThreadParticipant participant = messageThreadParticipantRepository
                    .findByMessageThreadMessageThreadIdAndActorId(newMessage.getMessageThread().getMessageThreadId(),
                            messageDto.getActorId());
            participant.setReadStatus(true);
            messageThreadParticipantRepository.save(participant);
            
            List<MessageThreadParticipant> otherParticipants = messageThreadParticipantRepository
                    .findAllByMessageThreadMessageThreadIdAndActorIdNot(newMessage.getMessageThread().getMessageThreadId(),
                            messageDto.getActorId());
            for (int i = 0; i < otherParticipants.size(); i++) {
                otherParticipants.get(i).setReadStatus(false);
                messageThreadParticipantRepository.save(otherParticipants.get(i));
            }
            
            msg.setCode(ResponseConstants.SUCCESS_CODE);
            msg.setMessage(ResponseConstants.SUCCESS_SAVED);
        } catch (Exception e) {
            msg.setCode(ResponseConstants.ERROR_GENERIC);
            msg.setMessage(e.getStackTrace().toString());
        }
        return ResponseEntity.ok(msg);
    }
    
    @ExceptionHandler
    public ResponseEntity<?> handleException(Exception e) {
        return ResponseEntity.badRequest().body(e);
    }
}
