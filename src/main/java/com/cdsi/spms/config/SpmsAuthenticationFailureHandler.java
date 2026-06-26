package com.cdsi.spms.config;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.cdsi.spms.dao.SchoolRepository;
import com.cdsi.spms.model.School;

@Component
public class SpmsAuthenticationFailureHandler implements AuthenticationFailureHandler {

	private SchoolRepository schoolRepository;
	@Autowired
    public void setSchoolRepository(SchoolRepository schoolRepository) {
		this.schoolRepository = schoolRepository;
	}

	@Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
    	long schoolId = Long.parseLong(request.getParameter("schoolId"));
    	School school = schoolRepository.findById(schoolId)
    			.orElseGet(() -> new School());
    	new DefaultRedirectStrategy().sendRedirect(request, response, "/school/" + school.getSchoolPrefix() + "?login_error");
    }

}
