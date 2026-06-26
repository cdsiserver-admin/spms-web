package com.cdsi.spms.controller;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import com.cdsi.spms.dto.ExamFileUploadDto;
import com.cdsi.spms.dto.FileUploadDto;
import com.cdsi.spms.dto.HomeworkFileUploadDto;
import com.cdsi.spms.dto.ImageFileResource;
import com.cdsi.spms.dto.ProjectFileUploadDto;
import com.cdsi.spms.dto.TeacherFileResource;
import com.cdsi.spms.dto.TeacherFileUploadDto;
import com.cdsi.spms.exceptions.StorageFileNotFoundException;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.StorageService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping(value = "/files")
public class FileUploadController {

	private final Path rootLocation;
	private final StorageService storageService;

	@Autowired
	public FileUploadController(StorageService storageService) {
		this.storageService = storageService;
		this.rootLocation = this.storageService.getRootLocation();
	}

    @GetMapping("/{schoolId}/{actorType}/{actorId}")
    public ResponseEntity<Resource> serveFile(@PathVariable long schoolId, @PathVariable String actorType,
            @PathVariable long actorId) {
        Resource file = storageService.loadAsResource(schoolId, actorType.toLowerCase(), actorId);
        return ResponseEntity.ok().body(file);
    }
    

    @GetMapping("/{schoolId}/student/{actorId}/project/{projectId}/test")
    public String serveAllProjectFiles(Model model,
    		@PathVariable long schoolId,
    		@PathVariable long actorId,
    		@PathVariable long projectId,
    		@PathVariable long studentProjectId) {
    	ProjectFileUploadDto projectFileUploadDto = new ProjectFileUploadDto(null,
    			schoolId, actorId, projectId, studentProjectId);
    	model.addAttribute("files", storageService.loadAllProjectFiles(projectFileUploadDto)
    			.map(imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
    					"serveProjectFile", schoolId, actorId, projectId, 
    					imageFile.getOriginalFilename(),
    					this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
    					.build().toUri().toString())
    			.collect(Collectors.toList()));
    	return "files";
    }	
    
    
    @GetMapping("/{schoolId}/student/{actorId}/homework/{homeworkId}/test")
    public String serveAllHomeworkFiles(Model model,
    		@PathVariable long schoolId,
    		@PathVariable long actorId,
    		@PathVariable long homeworkId,
    		@PathVariable long studentHomeworkId) {
    	HomeworkFileUploadDto homeworkFileUploadDto = new HomeworkFileUploadDto(null,
    			schoolId, actorId, homeworkId, studentHomeworkId);
    	model.addAttribute("files", storageService.loadAllHomeworkFiles(homeworkFileUploadDto)
    			.map(imageFile -> MvcUriComponentsBuilder.fromMethodName(FileUploadController.class,
    					"serveHomeworkFile", schoolId, actorId, homeworkId,  
    					this.rootLocation.resolve(imageFile.getFilename()).getFileName().toString())
    					.build().toUri().toString())
    			.collect(Collectors.toList()));
    	return "files";
    }
    
    @GetMapping("/{schoolId}/student/{actorId}/project/{projectId}/{originalFilename:.+}")
    public ResponseEntity<Resource> serveProjectFile(@PathVariable long schoolId,
            @PathVariable long actorId, @PathVariable long projectId,
            @PathVariable String originalFilename, String filename) {
        ImageFileResource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
        		.header("Content-Type", file.getImageFile().getFileFormat())
        		.header("Content-Disposition", "inline;filename="+originalFilename)
        		.body(file.getResource());
    }
    
    @GetMapping("/{schoolId}/student/{actorId}/homework/{homeworkId}/{originalFilename:.+}")
    public ResponseEntity<Resource> serveHomeworkFile(@PathVariable long schoolId,
            @PathVariable long actorId, @PathVariable long homeworkId,
            @PathVariable String originalFilename, String filename) {
    	ImageFileResource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
        		.header("Content-Type", file.getImageFile().getFileFormat())
        		.header("Content-Disposition", "inline;filename="+originalFilename)
        		.body(file.getResource());
    }
    
    @GetMapping("/{schoolId}/student/{actorId}/exam/{examId}/{originalFilename:.+}")
    public ResponseEntity<Resource> serveExamFile(@PathVariable long schoolId,
            @PathVariable long actorId, @PathVariable long examId,
            @PathVariable String originalFilename, String filename) {
    	ImageFileResource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()        		
        		.header("Content-Type", file.getImageFile().getFileFormat())
        		.header("Content-Disposition", "inline;filename="+originalFilename)
        		.body(file.getResource());
    }
    
    @GetMapping("/{schoolId}/teacher/{teacherId}/teacherfile/{originalFilename:.+}")
    public ResponseEntity<Resource> serveTeacherFile(@PathVariable long schoolId,
            @PathVariable long teacherId,
            @PathVariable String originalFilename, String filename) {
    	TeacherFileResource file = storageService.loadTeacherFileAsResource(filename);
        return ResponseEntity.ok()
        		.header("Content-Type", file.getTeacherFile().getFileFormat())
        		.header("Content-Disposition", "inline;filename="+originalFilename)
        		.body(file.getResource());
    }
    
    @PostMapping("/upload")
	public @ResponseBody UXMessage handleImageFileUpload(FileUploadDto fileUploadDto) {
	    log.debug(String.format("Content-type: %s", new String(fileUploadDto.getProfilePhoto().getContentType())));
	    log.debug(String.format("Filename: %s", new String(fileUploadDto.getProfilePhoto().getOriginalFilename())));
	    storageService.store(fileUploadDto);
	    return new UXMessage("SUCCESS", "Successfully uploaded the file");
	}

	@ExceptionHandler(StorageFileNotFoundException.class)
	public ResponseEntity<?> handleStorageFileNotFound(StorageFileNotFoundException exc) {
		return ResponseEntity.notFound().build();
	}
	
	@PostMapping("/students/homework/upload")
	public @ResponseBody UXMessage handleHomeworkUpload(HomeworkFileUploadDto fileUploadDto) {
		Arrays.asList(fileUploadDto.getHomeworkFile()).forEach(file -> 
		    log.debug(String.format("Content-type: %s", new String(file.getContentType())))
		);
        storageService.store(fileUploadDto);
	    return new UXMessage("SUCCESS", "Successfully uploaded the homework file");
	}
	
	@PostMapping("/students/project/upload")
    public @ResponseBody UXMessage handleProjectUpload(ProjectFileUploadDto fileUploadDto) {
		Arrays.asList(fileUploadDto.getProjectFile()).forEach(file -> 
	        log.debug(String.format("Content-type: %s", new String(file.getContentType())))
	    );
        storageService.store(fileUploadDto);
        return new UXMessage("SUCCESS", "Successfully uploaded the project file");
    }
	
	@PostMapping("/students/exam/upload")
    public @ResponseBody UXMessage handleExamUpload(ExamFileUploadDto fileUploadDto) {
		Arrays.asList(fileUploadDto.getExamFile()).forEach(file -> 
	        log.debug(String.format("Content-type: %s", new String(file.getContentType())))
	    );
        storageService.store(fileUploadDto);
        return new UXMessage("SUCCESS", "Successfully uploaded the exam file");
    }
	
	@PostMapping("/teachers/files/upload")
    public @ResponseBody UXMessage handleTeacherFileUpload(TeacherFileUploadDto fileUploadDto) {
		Arrays.asList(fileUploadDto.getTeacherFile()).forEach(file -> 
	        log.debug(String.format("Content-type: %s", new String(file.getContentType())))
	    );
        storageService.store(fileUploadDto);
        return new UXMessage("SUCCESS", "Successfully uploaded the project file");
    }

}
