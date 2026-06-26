package com.cdsi.spms.controller;

import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cdsi.spms.dto.HomeworkDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.HomeworkService;
import com.cdsi.spms.util.ResponseConstants;

import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping(value = "/homeworks")
public class HomeworkController {

	@Autowired
	HomeworkService homeworkService;

	
	@GetMapping("/findbyschoolid/{schoolId}")
	public ResponseEntity<List<HomeworkDto>> findBySchoolId(@PathVariable long schoolId) {
		return ResponseEntity.ok(homeworkService.findBySchoolId(schoolId));
	}
	
	@GetMapping("/findbyhomeworkid/{schoolId}/{homeworkId}")
	public ResponseEntity<HomeworkDto> findByUsername(@PathVariable long schoolId, @PathVariable long homeworkId) {
		HomeworkDto homeworkDto = null;
		
		try {
			homeworkDto = homeworkService.findByHomeworkId(homeworkId);
			
			if (homeworkDto == null) {
				throw new NotFoundException(ResponseConstants.ERROR_SUBJECT_DOES_NOT_EXIST);
			}
		} catch (NotFoundException nfe) {
			return new ResponseEntity<HomeworkDto> (HttpStatus.NOT_FOUND);
		}
		
		return ResponseEntity.ok(homeworkDto);
	}
	
	@PostMapping("/save")
	public String save(@Valid HomeworkDto homeworkDto, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		homeworkDto.setSchoolId(actor.getSchoolId());
		homeworkDto.setTeacherId(actor.getActorId());
		
		log.debug(String.format("Homework submitted: %s", homeworkDto));
		UXMessage msg = new UXMessage();
		
		try {
			//homeworkService.save(homeworkDto);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
			e.printStackTrace();
		}
		//new ResponseEntity<UXMessage> (msg, HttpStatus.OK);
		
		return "redirect:/teachers/homework/";
	}
}
