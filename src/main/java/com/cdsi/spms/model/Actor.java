package com.cdsi.spms.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Actor {
	
	private long actorId;
	private long schoolId;
	private String actorName; //First name and Last name
	private String actorRole;	
	private long activeSchoolYearId;
}
