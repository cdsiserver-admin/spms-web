package com.cdsi.spms.model;

import java.math.BigDecimal;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long eventId;
	private long schoolId;
	private long schoolYearId;
	private String eventType;
	private long classId;
	private long createdBy;
	private String eventName;
	private String eventDescription;
	private String eventDateFrom;
	private String eventDateTo;
	private String withFee;
	private BigDecimal feeAmount;
	private String paidStatus;
	
}
