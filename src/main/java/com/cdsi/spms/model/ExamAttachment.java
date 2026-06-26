package com.cdsi.spms.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Entity
@Data
public class ExamAttachment {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long examAttachmentId;
	
	private Long examId;
	private Long teacherFileId;

	public ExamAttachment() {}
	
	public ExamAttachment(Long examId, Long teacherFileId) {
		super();
		this.examId = examId;
		this.teacherFileId = teacherFileId;
	}
	
}
