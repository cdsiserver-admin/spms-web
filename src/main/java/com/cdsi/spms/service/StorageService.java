package com.cdsi.spms.service;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.core.io.Resource;

import com.cdsi.spms.dto.ExamFileUploadDto;
import com.cdsi.spms.dto.FileUploadDto;
import com.cdsi.spms.dto.HomeworkFileUploadDto;
import com.cdsi.spms.dto.ImageFileResource;
import com.cdsi.spms.dto.ProjectFileUploadDto;
import com.cdsi.spms.dto.TeacherFileResource;
import com.cdsi.spms.dto.TeacherFileUploadDto;
import com.cdsi.spms.model.ImageFile;
import com.cdsi.spms.model.TeacherFile;

public interface StorageService {

	Path getRootLocation();
	void store(FileUploadDto fileUploadDto);
	void store(ProjectFileUploadDto projectFileUploadDto);
	void store(HomeworkFileUploadDto projectFileUploadDto);
	void store(ExamFileUploadDto projectFileUploadDto);
	void store(TeacherFileUploadDto teacherFileUploadDto);
    Stream<ImageFile> loadAllProjectFiles(ProjectFileUploadDto projectFileUploadDto);
    Stream<ImageFile> loadAllHomeworkFiles(HomeworkFileUploadDto homeworkFileUploadDto);
    Stream<ImageFile> loadAllExamFiles(ExamFileUploadDto examFileUploadDto);
    Stream<TeacherFile> loadAllTeacherFiles(TeacherFileUploadDto teacherFileUploadDto);
    Stream<TeacherFile> findAllByTeacherFileIds(List<Long> teacherfileIds);
	Path load(String filename);
	Resource loadAsResource(long schoolId, String resourceType, long actorId);
	//Resource loadAsResource(long schoolId, String resourceType, long actorId, long projectId, long homeworkId);
	ImageFileResource loadAsResource(String filename);
	TeacherFileResource loadTeacherFileAsResource(String filename);
	
}
