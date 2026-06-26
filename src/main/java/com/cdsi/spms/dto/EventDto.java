package com.cdsi.spms.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;

@Data
public class EventDto {

	private long eventId;
	private long schoolId;
	private long schoolYearId;
	private String eventType;
	private long classId;
	private String sectionName;
	private long createdBy;
	@NotBlank(message = "Event Name is required.")
	private String eventName;
	@Size(max = 300, message = "Landline max value is 300 characters")
	private String eventDescription;
	@NotBlank(message = "Fee Indicator is required.")
	@Size(max = 1)
	private String withFee;
	@Digits(integer = 5, fraction = 2)
	private BigDecimal feeAmount;
	private String paidStatus;

	@NotNull(message = "Event Start Date is required.")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private String eventDateFrom;

	@NotNull(message = "Event End Date is required.")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private String eventDateTo;

}
