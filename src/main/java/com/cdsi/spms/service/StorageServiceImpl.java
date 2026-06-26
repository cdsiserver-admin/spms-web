package com.cdsi.spms.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.cdsi.spms.dao.ImageFileRepository;
import com.cdsi.spms.dao.StudentExamRepository;
import com.cdsi.spms.dao.StudentHomeworkRepository;
import com.cdsi.spms.dao.StudentProjectRepository;
import com.cdsi.spms.dao.TeacherFileRepository;
import com.cdsi.spms.dto.ExamFileUploadDto;
import com.cdsi.spms.dto.FileUploadDto;
import com.cdsi.spms.dto.HomeworkFileUploadDto;
import com.cdsi.spms.dto.ImageFileResource;
import com.cdsi.spms.dto.ProjectFileUploadDto;
import com.cdsi.spms.dto.TeacherFileResource;
import com.cdsi.spms.dto.TeacherFileUploadDto;
import com.cdsi.spms.exceptions.StorageException;
import com.cdsi.spms.exceptions.StorageFileNotFoundException;
import com.cdsi.spms.model.ImageFile;
import com.cdsi.spms.model.StudentExam;
import com.cdsi.spms.model.StudentHomework;
import com.cdsi.spms.model.StudentProject;
import com.cdsi.spms.model.TeacherFile;
import com.cdsi.spms.util.StorageProperties;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StorageServiceImpl implements StorageService {
	
	private final Path rootLocation;
	@Override
	public Path getRootLocation() {
		return rootLocation;
	}

	private ImageFileRepository imageFileRepository;
	private TeacherFileRepository teacherFileRepository;
	
	@Autowired
    private StudentProjectRepository studentProjectRepository;
	@Autowired
    private StudentHomeworkRepository studentHomeworkRepository;
	@Autowired
    private StudentExamRepository studentExamRepository;
	
	@Autowired
    public StorageServiceImpl(StorageProperties properties, ImageFileRepository imageFileRepository, TeacherFileRepository teacherFileRepository) {
	    this.imageFileRepository = imageFileRepository;
	    this.teacherFileRepository = teacherFileRepository;
        this.rootLocation = Paths.get(properties.getLocation())
                .toAbsolutePath().normalize();
        try {
            Path uploadDir = Files.createDirectories(this.rootLocation);
            log.debug(uploadDir.toAbsolutePath().toString());
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            throw new StorageException("Could not create the directory where the uploaded files will be stored.", e);
        }
    }
	
	@Override
    public void store(TeacherFileUploadDto teacherFileUploadDto) {
	    MultipartFile[] files = teacherFileUploadDto.getTeacherFile();
	    
	    long count = teacherFileRepository.countByTeacherId(teacherFileUploadDto.getTeacherId());
		
		for (int i = 0; i < files.length; i++) {
			count++;
	    	MultipartFile file = files[i];
	    	String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
	    	String filenameExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
	    	String filename = "";
	    	try {
	    		if (file.isEmpty()) { 
	    			throw new StorageException("Failed to store empty file " + originalFilename);
	    		}
	    		if (originalFilename.contains("..")) {
	    			// This is a security check
	    			throw new StorageException(
	    					"Cannot store file with relative path outside current directory "
	    							+ originalFilename);
	    		}
	    		filename = teacherFileUploadDto.getSchoolId() + "_teacherfile_" + 
	    				teacherFileUploadDto.getTeacherId() + '_' + count + filenameExtension;
	    		log.debug(String.format("Filename: %s", filename));
	    		Path targetLocation = this.rootLocation.resolve(filename);
	    		log.debug(String.format("Absolute path: %s", targetLocation.toAbsolutePath().toString()));
	    		try (InputStream inputStream = file.getInputStream()) {
	    			Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
	    		}
	    		TeacherFile newImage = new TeacherFile(0,
	    				teacherFileUploadDto.getSchoolId(),
	    				teacherFileUploadDto.getTeacherId(),
	    				teacherFileUploadDto.getSubjectId(),
	    				file.getContentType(),
	    				filename,
        				file.getOriginalFilename(),
        				this.getType(file.getContentType()));
	    		teacherFileRepository.save(newImage);
	    	} catch (IOException e) {
	    		throw new StorageException("Failed to store file " + filename, e);
	    	}
	    } //end for
		
		
    }

	@Override
    public void store(ProjectFileUploadDto projectFileUploadDto) {
	    MultipartFile[] files = projectFileUploadDto.getProjectFile();
	    List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndProjectId(
				projectFileUploadDto.getSchoolId(), 
				projectFileUploadDto.getActorId(), 
				"project",
				projectFileUploadDto.getProjectId());
		if (!images.isEmpty()) {
			imageFileRepository.deleteAll(images);
		}
		
		for (int i = 0; i < files.length; i++) {
	    	MultipartFile file = files[i];
	    	String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
	    	String filenameExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
	    	String filename = "";
	    	try {
	    		if (file.isEmpty()) { 
	    			throw new StorageException("Failed to store empty file " + originalFilename);
	    		}
	    		if (originalFilename.contains("..")) {
	    			// This is a security check
	    			throw new StorageException(
	    					"Cannot store file with relative path outside current directory "
	    							+ originalFilename);
	    		}
	    		filename = projectFileUploadDto.getSchoolId() + "_student_" + 
	    				projectFileUploadDto.getActorId() + "_project_" +
	    				projectFileUploadDto.getProjectId() + '_' + i + filenameExtension;
	    		log.debug(String.format("Filename: %s", filename));
	    		Path targetLocation = this.rootLocation.resolve(filename);
	    		log.debug(String.format("Absolute path: %s", targetLocation.toAbsolutePath().toString()));
	    		try (InputStream inputStream = file.getInputStream()) {
	    			Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
	    		}
	    		ImageFile newImage = new ImageFile(0,
	    				projectFileUploadDto.getSchoolId(),
	    				projectFileUploadDto.getActorId(),
	    				"project",
	    				file.getContentType(),
	    				filename,
        				file.getOriginalFilename(),
        				this.getType(file.getContentType()),
	    				projectFileUploadDto.getProjectId(),
	    				0,0);
	    		imageFileRepository.save(newImage);
	    	} catch (IOException e) {
	    		throw new StorageException("Failed to store file " + filename, e);
	    	}
	    } //end for
		
		//Add logic to set studentProject status, scoreStatue to Submitted
		StudentProject studentProject = studentProjectRepository.findByStudentProjectId(projectFileUploadDto.getStudentProjectId());
		
		studentProject.setStatus("Submitted");
		studentProject.setScoreStatus("Submitted");
		
		studentProjectRepository.save(studentProject);
    }
	
	@Override
    public void store(ExamFileUploadDto examFileUploadDto) {
	    MultipartFile[] files = examFileUploadDto.getExamFile();
	    List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndExamId(
	    		examFileUploadDto.getSchoolId(), 
	    		examFileUploadDto.getActorId(), 
				"exam",
				examFileUploadDto.getExamId());
		if (!images.isEmpty()) {
			imageFileRepository.deleteAll(images);
		}
		
		for (int i = 0; i < files.length; i++) {
	    	MultipartFile file = files[i];
	    	String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
	    	String filenameExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
	    	String filename = "";
	    	try {
	    		if (file.isEmpty()) { 
	    			throw new StorageException("Failed to store empty file " + originalFilename);
	    		}
	    		if (originalFilename.contains("..")) {
	    			// This is a security check
	    			throw new StorageException(
	    					"Cannot store file with relative path outside current directory "
	    							+ originalFilename);
	    		}
	    		filename = examFileUploadDto.getSchoolId() + "_student_" + 
	    				examFileUploadDto.getActorId() + "_exam_" +
	    				examFileUploadDto.getExamId() + '_' + i + filenameExtension;
	    		log.debug(String.format("Filename: %s", filename));
	    		Path targetLocation = this.rootLocation.resolve(filename);
	    		log.debug(String.format("Absolute path: %s", targetLocation.toAbsolutePath().toString()));
	    		try (InputStream inputStream = file.getInputStream()) {
	    			Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
	    		}
	    		ImageFile newImage = new ImageFile(0,
	    				examFileUploadDto.getSchoolId(),
	    				examFileUploadDto.getActorId(),
	    				"exam",
	    				file.getContentType(),
	    				filename,
        				file.getOriginalFilename(),
        				this.getType(file.getContentType()),
        				0,
	    				0,examFileUploadDto.getExamId());
	    		imageFileRepository.save(newImage);
	    	} catch (IOException e) {
	    		throw new StorageException("Failed to store file " + filename, e);
	    	}
	    } //end for
		
		//Add logic to set studentProject status, scoreStatue to Submitted
		StudentExam studentExam = studentExamRepository.findByStudentExamId(examFileUploadDto.getStudentExamId());
		
		studentExam.setStatus("Taken");
		studentExam.setScoreStatus("Submitted");
		
		studentExamRepository.save(studentExam);
    }

    @Override
    public void store(HomeworkFileUploadDto homeworkFileUploadDto) {
        MultipartFile[] files = homeworkFileUploadDto.getHomeworkFile();
        List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndHomeworkId(
				homeworkFileUploadDto.getSchoolId(), 
				homeworkFileUploadDto.getActorId(), 
				"homework",
				homeworkFileUploadDto.getHomeworkId());
		if (!images.isEmpty()) {
			imageFileRepository.deleteAll(images);
		}
		
		for (int i =0; i < files.length; i++) {
        	MultipartFile file = files[i];
        	String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        	String filenameExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        	String filename = "";
        	try {
        		if (file.isEmpty()) { 
        			throw new StorageException("Failed to store empty file " + originalFilename);
        		}
        		if (originalFilename.contains("..")) {
        			// This is a security check
        			throw new StorageException(
        					"Cannot store file with relative path outside current directory "
        							+ originalFilename);
        		}
        		filename = homeworkFileUploadDto.getSchoolId() + "_student_" + 
        				homeworkFileUploadDto.getActorId() + "_homework_" +
        				homeworkFileUploadDto.getHomeworkId() + '_' + i + filenameExtension;
        		log.debug(String.format("Filename: %s", filename));
        		Path targetLocation = this.rootLocation.resolve(filename);
        		log.debug(String.format("Absolute path: %s", targetLocation.toAbsolutePath().toString()));
        		try (InputStream inputStream = file.getInputStream()) {
        			Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
        		}
        		ImageFile newImage = new ImageFile(0,
        				homeworkFileUploadDto.getSchoolId(),
        				homeworkFileUploadDto.getActorId(),
        				"homework",
        				file.getContentType(),
        				filename,
        				file.getOriginalFilename(),
        				this.getType(file.getContentType()),
        				0,
        				homeworkFileUploadDto.getHomeworkId(),0);
        		imageFileRepository.save(newImage);
        	} catch (IOException e) {
        		throw new StorageException("Failed to store file " + filename, e);
        	}
        } //end for
		
		//Add logic to set studentProject status, scoreStatue to Submitted
		StudentHomework studentHomework = studentHomeworkRepository.findByStudentHomeworkId(homeworkFileUploadDto.getStudentHomeworkId());
				
		studentHomework.setStatus("Submitted");
		studentHomework.setScoreStatus("Submitted");
				
		studentHomeworkRepository.save(studentHomework);
    }

    @Override
	public void store(FileUploadDto fileUploadDto) {
	    MultipartFile file = fileUploadDto.getProfilePhoto();
	    String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
	    String filenameExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
		String filename = "";
		try {
			if (file.isEmpty()) { 
				throw new StorageException("Failed to store empty file " + originalFilename);
			}
			if (originalFilename.contains("..")) {
				// This is a security check
				throw new StorageException(
						"Cannot store file with relative path outside current directory "
								+ originalFilename);
			}
			filename = fileUploadDto.getSchoolId() + "_" + 
			        fileUploadDto.getActorType().toLowerCase() + "_" + 
			        fileUploadDto.getActorId() + filenameExtension;
			log.debug(String.format("Filename: %s", filename));
			Path targetLocation = this.rootLocation.resolve(filename);
			log.debug(String.format("Absolute path: %s", targetLocation.toAbsolutePath().toString()));
			try (InputStream inputStream = file.getInputStream()) {
				Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
			}
			ImageFile image = imageFileRepository.findBySchoolIdAndUserIdAndUserRole(
			        fileUploadDto.getSchoolId(), 
			        fileUploadDto.getActorId(), 
			        fileUploadDto.getActorType().toLowerCase());
			if (null != image) {
			    image.setFileFormat(file.getContentType());
			    image.setFilename(filename);
			    imageFileRepository.save(image);
			} else {
			    ImageFile newImage = new ImageFile(0,
			            fileUploadDto.getSchoolId(),
			            fileUploadDto.getActorId(),
			            fileUploadDto.getActorType().toLowerCase(),
			            file.getContentType(),
			            filename,
			            file.getOriginalFilename());
			    imageFileRepository.save(newImage);
			}
		} catch (IOException e) {
			throw new StorageException("Failed to store file " + filename, e);
		}
	}
    
    @Override
    public Stream<ImageFile> loadAllProjectFiles(ProjectFileUploadDto projectFileUploadDto) {
    	List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndProjectId(
				projectFileUploadDto.getSchoolId(), 
				projectFileUploadDto.getActorId(), 
				"project",
				projectFileUploadDto.getProjectId());
    	return images.stream();
    }
    
    @Override
    public Stream<ImageFile> loadAllHomeworkFiles(HomeworkFileUploadDto homeworkFileUploadDto) {
    	List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndHomeworkId(
				homeworkFileUploadDto.getSchoolId(), 
				homeworkFileUploadDto.getActorId(), 
				"homework",
				homeworkFileUploadDto.getHomeworkId());
    	return images.stream();
    }
    
    @Override
    public Stream<ImageFile> loadAllExamFiles(ExamFileUploadDto examFileUploadDto) {
    	List<ImageFile> images = imageFileRepository.findBySchoolIdAndUserIdAndUserRoleAndExamId(
    			examFileUploadDto.getSchoolId(), 
    			examFileUploadDto.getActorId(), 
				"exam",
				examFileUploadDto.getExamId());
    	return images.stream();
    }
    
    @Override
    public Stream<TeacherFile> loadAllTeacherFiles(TeacherFileUploadDto teacherFileUploadDto) {
    	List<TeacherFile> images = teacherFileRepository.findBySchoolIdAndTeacherId(
    			teacherFileUploadDto.getSchoolId(), 
    			teacherFileUploadDto.getTeacherId());
    	return images.stream();
    }
    
    @Override
    public Stream<TeacherFile> findAllByTeacherFileIds(List<Long> teacherfileIds) {
    	List<TeacherFile> images = teacherFileRepository.findAllByTeacherFileIds(teacherfileIds);
    	return images.stream();
    }
	
	@Override
	public Path load(String filename) {
		return this.rootLocation.resolve(filename).normalize();
	}

	@Override
	public Resource loadAsResource(long schoolId, String resourceType, long actorId) {
	//    return loadAsResource(schoolId, resourceType, actorId, 0, 0);
    //}
	//
	//@Override
	//public Resource loadAsResource(long schoolId, String resourceType, long actorId, long projectId, long homeworkId) {
	    ImageFile image = imageFileRepository.findBySchoolIdAndUserIdAndUserRole(schoolId, actorId, resourceType);
	    String filename = (image != null) ? image.getFilename() : "FileNotFound";
		try {
			Resource resource = (image != null) 
			        ? new UrlResource(load(image.getFilename()).toUri()) 
			        : new UrlResource(new URI("classpath:/static/images/avatar.png"));
			if (resource.exists() || resource.isReadable()) {
				return resource;
			} else {
				throw new StorageFileNotFoundException("Could not read file: " + filename);
			}
		} catch (MalformedURLException e) {
			throw new StorageFileNotFoundException("Could not read file: " + filename, e);
		} catch (URISyntaxException e) {
            e.printStackTrace();
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
	}

	@Override
	public ImageFileResource loadAsResource(String filename) {
		ImageFile img = imageFileRepository.findByFilename(filename);
		try {
			Path file = load(filename);
			Resource resource = new UrlResource(file.toUri());
			if (resource.exists() || resource.isReadable()) {
				ImageFileResource imgFileResource = new ImageFileResource(img, resource);
				return imgFileResource;
			} else {
				throw new StorageFileNotFoundException(
						"Could not read file: " + filename);
			}
			
		} catch (MalformedURLException e) {
			throw new StorageFileNotFoundException("Could not read file: " + filename, e);
		}
	}
	
	@Override
	public TeacherFileResource loadTeacherFileAsResource(String filename) {
		TeacherFile img = teacherFileRepository.findByFilename(filename);
		try {
			Path file = load(filename);
			Resource resource = new UrlResource(file.toUri());
			if (resource.exists() || resource.isReadable()) {
				TeacherFileResource imgFileResource = new TeacherFileResource(img, resource);
				return imgFileResource;
			} else {
				throw new StorageFileNotFoundException(
						"Could not read file: " + filename);
			}
			
		} catch (MalformedURLException e) {
			throw new StorageFileNotFoundException("Could not read file: " + filename, e);
		}
	}
	
	private String getType(String mimeType) {
		switch(mimeType) {
		case "image/jpg":
		case "image/jpeg":
		case "image/png":
		case "image/gif":
		case "image/bmp":
			return "image";
		case "application/pdf":
			return "pdf";
		case "application/msword":
		case "application/vnd.openxmlformats-officedocument.wordprocessingml.document":
		case "application/vnd.ms-excel":
		case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":
		case "application/vnd.ms-powerpoint":
		case "application/vnd.openxmlformats-officedocument.presentationml.presentation":
			return "office";
		case "audio/mpeg":
			return "audio";
		case "video/mp4":
			return "video";
		case "text/plain":
			return "text";
		case "text/html":
			return "html";
		case "application/zip":
		case "application/x-7z-compressed":
		case "application/vnd.rar":
		case "application/octet-stream":
			return "object";
		default : return "unknown";
		}
		
	}
}
