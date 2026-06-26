package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class ProjectAttachment {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long projectAttachmentId;
	
	private Long projectId;
	private Long teacherFileId;

	public ProjectAttachment() {}
	
	public ProjectAttachment(Long projectId, Long teacherFileId) {
		super();
		this.projectId = projectId;
		this.teacherFileId = teacherFileId;
	}
	
}
