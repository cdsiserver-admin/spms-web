package com.cdsi.spms.config;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.lang.Nullable;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SpmsAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
	
	private static final String FORM_SCHOOLID_KEY = "schoolId";

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {
		
		if (!request.getMethod().equals("POST")) {
			throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
		}

	    SchoolUsernamePasswordAuthenticationToken authRequest = getAuthRequest(request);
		setDetails(request, authRequest);
		return this.getAuthenticationManager().authenticate(authRequest);
	}
	
	private SchoolUsernamePasswordAuthenticationToken getAuthRequest(HttpServletRequest request) {
        String username = obtainUsername(request);
        String password = obtainPassword(request);
        long schoolId = obtainSchoolId(request);
        String userType = request.getParameter("userType");
        
        if (username == null) {
            username = "";
        }
        if (password == null) {
            password = "";
        }
        if (userType == null) {
            userType = "";
        }

        // String schoolIdUsername = String.format("%s%s%s", username.trim(), String.valueOf(Character.LINE_SEPARATOR), schoolId);
        
        return new SchoolUsernamePasswordAuthenticationToken(userType+username, password, schoolId);        
    }
	
	@Nullable
	private long obtainSchoolId(HttpServletRequest request) {
		String schoolId = request.getParameter(FORM_SCHOOLID_KEY);
		try {
			return Long.parseLong(schoolId);
		} catch (NumberFormatException e) {
			log.debug(String.format("Unable to parse School ID: %s", schoolId));
			return 0;
		}
	}
}
