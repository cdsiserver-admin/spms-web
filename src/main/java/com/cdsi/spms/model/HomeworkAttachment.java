package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class HomeworkAttachment {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long homeworkAttachmentId;
	
	private Long homeworkId;
	private Long teacherFileId;

	public HomeworkAttachment() {}
	
	public HomeworkAttachment(Long homeworkId, Long teacherFileId) {
		super();
		this.homeworkId = homeworkId;
		this.teacherFileId = teacherFileId;
	}
	
}
