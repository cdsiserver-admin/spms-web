package com.cdsi.spms.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Transient;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Entity
@Data
public class MessageThread {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long messageThreadId;
	private String category;
	private String subject;
	@JsonFormat(pattern="EEEE, MMM d, yyyy HH:mm a")
	private Timestamp lastUpdated;
	private long schoolId;
	private long schoolYearId;
	
	@Transient private boolean readStatus;

}
