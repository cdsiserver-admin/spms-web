package com.cdsi.spms.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.cdsi.spms.ParameterException;
import com.cdsi.spms.dao.SchoolRepository;
import com.cdsi.spms.dto.LoginForm;
import com.cdsi.spms.dto.changepassword.ChangePasswordDto;
import com.cdsi.spms.model.School;
import com.cdsi.spms.model.UXMessage;
import com.cdsi.spms.service.ChangePasswordService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class LoginController {

	@Autowired
	private ChangePasswordService changePasswordService;
	
	@Autowired 
	private SchoolRepository schoolRepository;
	
//	@ExceptionHandler(UsernameNotFoundException.class)
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    public String exceptionUsernameNotFound(final UsernameNotFoundException throwable, final Model model) {
//        log.error("Exception during execution of SpringSecurity application for username login", throwable);
//        String errorMessage = (throwable != null ? throwable.getMessage() : "Unknown error");
//        model.addAttribute("errorMessage", errorMessage);
//        return "error";
//    }
//	
//	@ExceptionHandler(ParameterException.class)
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    public String exceptionPrefixError(final ParameterException throwable, final Model model) {
//        log.error("Exception during execution of SpringSecurity application for school prefix", throwable);
//        String errorMessage = (throwable != null ? throwable.getMessage() : "Unknown error");
//        model.addAttribute("errorMessage", errorMessage);
//        return "error";
//    }
	
	/**
	 * This is the login URL. It needs the schoolId to be able to set the logo of the school and to be used in querying the username
	 * @param schoolId Required schoolId in the path
	 * @param model Where loginForm attribute is stored. Needed by Thymeleaf in login form
	 * @return The login form of the school based on schoolId.
	 */
	@GetMapping(value = {"/school/{schoolPrefix}"})
	public String home(@PathVariable String schoolPrefix, 
	        @RequestParam(value = "login_error", required = false) String error, 
	        Model model) {
		School school = schoolRepository.findBySchoolPrefix(schoolPrefix)
				.orElseGet(() -> new School());
		
		if(school.getSchoolId() == 0) {
			model.addAttribute("uxmessage", new UXMessage("ERROR", "School Not Found. Please check school code."));
			return "index";
		} else {
			model.addAttribute("school", school);
			LoginForm form = new LoginForm();
			form.setSchoolId(school.getSchoolId());
			model.addAttribute("loginForm", form);
			if (error != null) {
			    model.addAttribute("loginError", true);
			} else {
			    model.addAttribute("loginError", false);
			}
			log.debug(String.format("Login form school: %s", schoolPrefix));
			
		    
			return "start";
		}
		
		
	}
	
	@GetMapping(value = {"/school"})
	public String school(@RequestParam String scode, Model model) {
		//model.addAttribute("uxmessage", new UXMessage("", ""));
	    return "redirect:/school/"+scode;
	}

	@GetMapping(value = {"/"})
	public String start(Model model) {
		model.addAttribute("schools", schoolRepository.findAll());
		model.addAttribute("uxmessage", new UXMessage("", ""));
	    return "index";
	}

	// Forgot Password
	@GetMapping("/forgotPassword")
	public String forgotPassword(Model model, HttpSession session) {
		
		// TODO: delete once main obj session is working
		// singletonActor(session);
		
		model.addAttribute("forgotpassObj", new ChangePasswordDto());
		return "forgot_password_form";
	}
	
	@PostMapping("/forgotPassword")
	public String requestForgotPasswordToken( Model model, @ModelAttribute ChangePasswordDto forgotpass, HttpSession session) {
		
		// TODO: delete once main obj session is working
		// singletonActor(session);
		
		try {
			changePasswordService.requestForgotPassword(forgotpass);
			
		} catch(Exception e) {
			model.addAttribute("error", "exception thrown");
		}
		
		return "forgot_password";
	}
	
	@GetMapping("/forgotPassword/tokenProcessing")
	public String processForgotPasswordToken( Model model, @RequestParam String token, HttpSession session) {
		
		// TODO: delete once main obj session is working
		// singletonActor(session);
		
		try {
			ChangePasswordDto forgotPasswordDto = changePasswordService.findRequestByToken(token);
			
			if(forgotPasswordDto != null && forgotPasswordDto.getActorId() != null) {
				model.addAttribute("changepassObj", forgotPasswordDto);
			
			} else {
				throw new Exception();
			}
			
		} catch(Exception e) {
			model.addAttribute("error", "exception thrown");
		}
		
		return "change_password_form";
	}
}
