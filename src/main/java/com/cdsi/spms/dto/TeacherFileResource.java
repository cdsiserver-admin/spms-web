package com.cdsi.spms.dto;

import org.springframework.core.io.Resource;
import com.cdsi.spms.model.TeacherFile;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeacherFileResource {

	private TeacherFile teacherFile;
	private Resource resource;
}
