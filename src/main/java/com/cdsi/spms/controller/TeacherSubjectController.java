package com.cdsi.spms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.dto.TeacherSubjectDto;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.TeacherSubjectService;
import com.cdsi.spms.util.ResponseConstants;

import javassist.NotFoundException;

@Controller
@RequestMapping(value = "/teachersubjects")
public class TeacherSubjectController {

	@Autowired
	private TeacherSubjectService teacherSubjectService;
	
	@PostMapping("/save")
	public ResponseEntity<UXMessage> save(@RequestBody TeacherSubjectDto teacherSubjectDto) {
		
		UXMessage msg = new UXMessage();
		
		try {
			teacherSubjectService.save(teacherSubjectDto);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
	}
	
	@GetMapping("/findbysectionid/{sectionId}")
	public @ResponseBody ResponseEntity<List<TeacherSubjectDto>> findBySectionId(@PathVariable long sectionId) throws NotFoundException {
		return ResponseEntity.ok(teacherSubjectService.findBySectionId(sectionId));
	}
	
}
