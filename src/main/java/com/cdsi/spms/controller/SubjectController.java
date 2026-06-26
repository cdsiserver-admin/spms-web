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

import com.cdsi.spms.dto.SubjectDto;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.SubjectService;
import com.cdsi.spms.util.ResponseConstants;

import javassist.NotFoundException;

@Controller
@RequestMapping(value = "/subjects")
public class SubjectController {

	@Autowired
	SubjectService subjectService;

	
	@GetMapping("/findall")
	public ResponseEntity<List<SubjectDto>> findBySchoolId(@PathVariable Long schoolId) throws NotFoundException {
		return ResponseEntity.ok(subjectService.findAllBySchoolId(schoolId));
	}
	
	@GetMapping("/findbysubjectname/{subjectName}")
	public ResponseEntity<SubjectDto> findByUsername(@PathVariable String subjectName) {
		SubjectDto subjectDto = null;
		
		try {
			subjectDto = subjectService.findBySubjectName(subjectName);
			
			if (subjectDto == null) {
				throw new NotFoundException(ResponseConstants.ERROR_SUBJECT_DOES_NOT_EXIST);
			}
		} catch (NotFoundException nfe) {
			return new ResponseEntity<SubjectDto> (HttpStatus.NOT_FOUND);
		}
		
		return ResponseEntity.ok(subjectDto);
	}
	
	@PostMapping("/save")
	public ResponseEntity<UXMessage> save(@RequestBody SubjectDto subject) {
		
		UXMessage msg = new UXMessage();
		
		try {
			subjectService.save(subject);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
	}
}
