package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.HomeworkAttachment;

@RepositoryRestResource(exported = false)
public interface HomeworkAttachmentRepository extends JpaRepository<HomeworkAttachment, Long> {
	
	public List<HomeworkAttachment> findByHomeworkId(long homeworkId);
	public HomeworkAttachment findByHomeworkIdAndTeacherFileId(long homeworkId, long teacherFileId);
}
