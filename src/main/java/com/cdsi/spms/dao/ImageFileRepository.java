package com.cdsi.spms.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.cdsi.spms.model.ImageFile;

@RepositoryRestResource(exported = false)
public interface ImageFileRepository extends JpaRepository<ImageFile, Long> {

	ImageFile findByFilename(String filename);
    ImageFile findBySchoolIdAndUserIdAndUserRole(long schoolId, long userId, String userRole);
    List<ImageFile> findBySchoolIdAndUserIdAndUserRoleAndProjectId(long schoolId, long userId, String userRole, long projectId);
    List<ImageFile> findBySchoolIdAndUserIdAndUserRoleAndHomeworkId(long schoolId, long userId, String userRole, long homeworkId);
    List<ImageFile> findBySchoolIdAndUserIdAndUserRoleAndExamId(long schoolId, long userId, String userRole, long examId);
    
}
