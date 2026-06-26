package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.ProjectAttachment;

@RepositoryRestResource(exported = false)
public interface ProjectAttachmentRepository extends JpaRepository<ProjectAttachment, Long> {
	
	public List<ProjectAttachment> findByProjectId(long projectId);
	public ProjectAttachment findByProjectIdAndTeacherFileId(long projectId, long teacherFileId);
}
