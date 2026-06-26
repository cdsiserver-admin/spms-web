package com.cdsi.spms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.cdsi.spms.model.School;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.SchoolService;
import com.cdsi.spms.util.ResponseConstants;

@Controller
@RequestMapping(value = "/schools")
public class SchoolController {

	@Autowired
	SchoolService schoolService;
	
	@GetMapping("/findAll")
	public ResponseEntity<List<School>> findAll() {
		return ResponseEntity.ok(schoolService.findAll());
	}
	
	@PostMapping("/save")
	public ResponseEntity<UXMessage> save(@RequestBody School school) {		
		UXMessage msg = new UXMessage();
		try {
			schoolService.save(school);
			msg.setCode("SUCCESS");
			msg.setMessage("Successfully saved.");
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
		}
		return new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
	}
	

}
