package com.cdsi.spms.config;

import java.util.Collection;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SchoolUsernamePasswordAuthenticationToken extends UsernamePasswordAuthenticationToken {
	
	private static final long serialVersionUID = 1L;
	
	private @Setter @Getter long schoolId;

	public SchoolUsernamePasswordAuthenticationToken(Object principal, Object credentials, Long schoolId) {
		super(principal, credentials);
		this.schoolId = schoolId;
		log.debug(String.format("School ID: %s", schoolId));
	}

	public SchoolUsernamePasswordAuthenticationToken(Object principal, Object credentials,
			Collection<? extends GrantedAuthority> authorities, Long schoolId) {
		super(principal, credentials, authorities);
		this.schoolId = schoolId;
		// super.setAuthenticated(true); // must use super, as we override
		log.debug(String.format("School ID: %s", schoolId));
	}

}
