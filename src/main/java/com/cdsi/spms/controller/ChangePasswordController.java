package com.cdsi.spms.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdsi.spms.dto.changepassword.ChangePasswordDto;
import com.cdsi.spms.model.Actor;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.ChangePasswordService;
import com.cdsi.spms.util.ResponseConstants;

@Controller
public class ChangePasswordController {
	
	@Autowired
	private ChangePasswordService changePasswordService;

	
	@GetMapping( "/admin/changePassword" )
	public String adminChangePassword( HttpSession session, Model model ) {
		
		model.addAttribute("changepassObj", new ChangePasswordDto());
		return "admin_change_password";
	}
	
	@GetMapping( "/teachers/changePassword" )
	public String teacherChangePassword( HttpSession session, Model model ) {
		
		model.addAttribute("changepassObj", new ChangePasswordDto());
		return "teacher_change_password";
	}
	
	@GetMapping( "/students/changePassword" )
	public String studentChangePassword( HttpSession session, Model model ) {
		
		model.addAttribute("changepassObj", new ChangePasswordDto());
		return "student_change_password";
	}
	
	@GetMapping( "/parents/changePassword" )
	public String parentChangePassword( HttpSession session, Model model ) {
		
		model.addAttribute("changepassObj", new ChangePasswordDto());
		return "parent_change_password";
	}
	
	
	@PostMapping(path = {"/admin/changePassword", "/teachers/changePassword", "/students/changePassword", "/parents/changePassword"}, 
			consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<UXMessage> processChangePassword( HttpSession session, ChangePasswordDto changepassObj ) {
		
		UXMessage msg = new UXMessage();
		
		Actor actorObj = (Actor)session.getAttribute("actorObj");
		changepassObj.setActorId( actorObj.getActorId() );
		changepassObj.setActorRole( actorObj.getActorRole() );
		changepassObj.setSchoolId( actorObj.getSchoolId() );
		
		if(changepassObj.getNewPassword().equals(changepassObj.getConfirmNewPassword())) {
			try {
				if(changePasswordService.oldPasswordChecker(changepassObj)) {
					
					changePasswordService.changePassword(changepassObj);
					msg.setCode(ResponseConstants.SUCCESS_CODE);
					msg.setMessage(ResponseConstants.SUCCESS_PASSWORD_CHANGED);
				
				} else {
					msg.setCode(ResponseConstants.ERROR_INCORRECT_PASSWORD_CODE);
					msg.setMessage(ResponseConstants.ERROR_INCORRECT_OLD_PASSWORD);
				}
				
			} catch(Exception e) {
				e.printStackTrace();
				
				msg.setCode(ResponseConstants.ERROR_GENERIC_CODE);
				msg.setMessage(ResponseConstants.ERROR_GENERIC);
			}
		}
		
		return new ResponseEntity<UXMessage>(msg, HttpStatus.OK);
	}
	
}
