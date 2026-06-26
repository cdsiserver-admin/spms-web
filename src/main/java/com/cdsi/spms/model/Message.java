package com.cdsi.spms.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.springframework.data.annotation.Transient;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Entity
@Data
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long messageId;
	private String content;
	@JsonFormat(pattern="EEEE, MMM d, yyyy HH:mm a")
	@DateTimeFormat(pattern="EEEE, MMM d, yyyy HH:mm a")
	private Timestamp msgDateTime;
	private String actorId; // sender of message
	
	@Transient
	private String imgURL;
	
	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "messageThreadId")
    private MessageThread messageThread;

}
