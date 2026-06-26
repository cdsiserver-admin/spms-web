package com.cdsi.spms.controller;

import java.util.List;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cdsi.spms.dto.ProjectDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.ProjectService;
import com.cdsi.spms.util.ResponseConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping(value = "/projects")
public class ProjectController {

	@Autowired
	ProjectService projectService;

	
	@GetMapping("/findbyschoolid/{schoolId}/{teacherId}")
	public ResponseEntity<List<ProjectDto>> findBySchoolId(@PathVariable long schoolId, long teacherId) {
		return ResponseEntity.ok(projectService.findBySchoolIdAndTeacherId(schoolId, teacherId));
	}
	
	@PostMapping("/save")
	public String save(@Valid ProjectDto projectDto, HttpSession session) {
		
		Actor actor = (Actor) session.getAttribute("actorObj");
		projectDto.setSchoolId(actor.getSchoolId());
		projectDto.setTeacherId(actor.getActorId());
		
		log.debug(String.format("Project submitted: %s", projectDto));
		UXMessage msg = new UXMessage();
		
		try {
			projectService.save(projectDto);
			msg.setCode(ResponseConstants.SUCCESS_CODE);
			msg.setMessage(ResponseConstants.SUCCESS_SAVED);
		} catch (Exception e) {
			msg.setCode(ResponseConstants.ERROR_GENERIC);
			msg.setMessage(e.getStackTrace().toString());
		}
		return "redirect:/teachers/project";
	}
}
