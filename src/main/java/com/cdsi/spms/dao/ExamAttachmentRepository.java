package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.ExamAttachment;

@RepositoryRestResource(exported = false)
public interface ExamAttachmentRepository extends JpaRepository<ExamAttachment, Long> {
	
	public List<ExamAttachment> findByExamId(long examId);
	public ExamAttachment findByExamIdAndTeacherFileId(long examId, long teacherFileId);
}
